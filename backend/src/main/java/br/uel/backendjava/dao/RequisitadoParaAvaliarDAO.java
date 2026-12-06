package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.RegraNegocioException;
import br.uel.backendjava.model.dto.RequisicaoAvaliadorDTO;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RequisitadoParaAvaliarDAO {

    private final ConnectionFactory connectionFactory;

    public RequisitadoParaAvaliarDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    /**
     * Lista apenas os jogadores elegíveis (que jogaram na data da avaliação ou depois),
     * indicando quem já foi convocado e quem já respondeu.
     */
    public List<RequisicaoAvaliadorDTO> listarJogadoresDoJogo(int codigoAvaliacao) throws SQLException {
        String sql = """
                SELECT
                    u.email AS email_avaliador,
                    u.nome AS nome_avaliador,
                    j.data_jogada AS data_jogatina,
                    COALESCE(ca.anonimato, FALSE) AS anonimato,
                    (ca.email_avaliador IS NOT NULL) AS requisitado,
                    (
                        EXISTS (
                            SELECT 1 FROM resposta_escala re
                             WHERE LOWER(re.email_avaliador) = LOWER(u.email)
                               AND re.codigo_avaliacao = a.codigo_avaliacao
                        )
                        OR EXISTS (
                            SELECT 1 FROM resposta_livre rl
                             WHERE LOWER(rl.email_avaliador) = LOWER(u.email)
                               AND rl.codigo_avaliacao = a.codigo_avaliacao
                        )
                    ) AS ja_respondeu
                FROM avaliacao a
                JOIN jogatina j
                  ON LOWER(TRIM(j.jogo)) = LOWER(TRIM(a.jogo_avaliado))
                 AND j.data_jogada >= a.data_avaliacao
                JOIN usuario u
                  ON LOWER(u.email) = LOWER(j.email_usuario)
                LEFT JOIN convocados_a_avaliar ca
                  ON LOWER(ca.email_avaliador) = LOWER(u.email)
                 AND ca.codigo_avaliacao = a.codigo_avaliacao
                WHERE a.codigo_avaliacao = ?
                ORDER BY requisitado DESC, ja_respondeu DESC, u.nome ASC
                """;

        List<RequisicaoAvaliadorDTO> lista = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoAvaliacao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RequisicaoAvaliadorDTO dto = new RequisicaoAvaliadorDTO();
                    dto.setEmailAvaliador(rs.getString("email_avaliador"));
                    dto.setNomeAvaliador(rs.getString("nome_avaliador"));
                    dto.setDataJogatina(rs.getDate("data_jogatina").toLocalDate());
                    dto.setAnonimato(rs.getBoolean("anonimato"));
                    dto.setRequisitado(rs.getBoolean("requisitado"));
                    dto.setJaRespondeu(rs.getBoolean("ja_respondeu"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Convoca um usuário para a avaliação, exigindo que ele tenha jogado o título
     * na data da avaliação ou em datas posteriores.
     */
    public void requisitarAvaliador(String emailAvaliador, int codigoAvaliacao, boolean anonimato) throws SQLException {
        if (emailAvaliador == null || emailAvaliador.trim().isEmpty()) {
            throw new RegraNegocioException("Informe o e-mail do avaliador.");
        }

        String sqlVerifica = """
                SELECT a.jogo_avaliado,
                       a.data_avaliacao,
                       EXISTS (
                           SELECT 1
                             FROM jogatina j
                            WHERE LOWER(j.email_usuario) = LOWER(?)
                              AND LOWER(TRIM(j.jogo)) = LOWER(TRIM(a.jogo_avaliado))
                              AND j.data_jogada >= a.data_avaliacao
                       ) AS elegivel
                  FROM avaliacao a
                 WHERE a.codigo_avaliacao = ?
                """;
        String sqlInsert = """
                INSERT INTO convocados_a_avaliar (email_avaliador, codigo_avaliacao, anonimato)
                VALUES (?, ?, ?)
                ON CONFLICT (email_avaliador, codigo_avaliacao)
                DO UPDATE SET anonimato = EXCLUDED.anonimato
                """;

        try (Connection conn = connectionFactory.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlVerifica)) {
                psCheck.setString(1, emailAvaliador.trim());
                psCheck.setInt(2, codigoAvaliacao);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        throw new RegraNegocioException("Avaliação não encontrada.");
                    }
                    if (!rs.getBoolean("elegivel")) {
                        String jogo = rs.getString("jogo_avaliado");
                        LocalDate dataAvaliacao = rs.getDate("data_avaliacao").toLocalDate();
                        throw new RegraNegocioException(
                                "Somente quem jogou \"" + jogo + "\" a partir de " + dataAvaliacao
                                        + " pode ser convocado para avaliá-lo.");
                    }
                }
            }

            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert)) {
                psIns.setString(1, emailAvaliador.trim().toLowerCase());
                psIns.setInt(2, codigoAvaliacao);
                psIns.setBoolean(3, anonimato);
                psIns.executeUpdate();
            } catch (SQLException e) {
                if ("P0001".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                    throw new RegraNegocioException(e.getMessage());
                }
                throw e;
            }
        }
    }

    /**
     * Convoca automaticamente todos os usuários elegíveis (data_jogada >= data_avaliacao).
     */
    public int sincronizarElegiveisPorJogatina(int codigoAvaliacao) throws SQLException {
        String sql = """
                INSERT INTO convocados_a_avaliar (email_avaliador, codigo_avaliacao, anonimato)
                SELECT j.email_usuario, a.codigo_avaliacao, FALSE
                  FROM avaliacao a
                  JOIN jogatina j
                    ON LOWER(TRIM(j.jogo)) = LOWER(TRIM(a.jogo_avaliado))
                   AND j.data_jogada >= a.data_avaliacao
                 WHERE a.codigo_avaliacao = ?
                ON CONFLICT (email_avaliador, codigo_avaliacao) DO NOTHING
                """;

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoAvaliacao);
            return ps.executeUpdate();
        }
    }
}