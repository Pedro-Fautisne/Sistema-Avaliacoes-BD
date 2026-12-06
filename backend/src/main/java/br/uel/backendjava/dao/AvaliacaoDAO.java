package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.Avaliacao;
import br.uel.backendjava.model.Questao;
import br.uel.backendjava.model.RegraNegocioException;
import br.uel.backendjava.model.dto.AvaliacaoDetalheDTO;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Repository
public class AvaliacaoDAO {

    private final ConnectionFactory connectionFactory;

    public AvaliacaoDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public List<AvaliacaoDetalheDTO> listarTodas(String email) throws SQLException {
        String emailLimpo = (email == null || email.trim().isEmpty()) ? null : email.trim().toLowerCase();

        String sql = """
                SELECT
                    a.codigo_avaliacao,
                    a.jogo_avaliado,
                    a.data_avaliacao,
                    a.descricao,
                    COUNT(DISTINCT ca_all.email_avaliador) AS total_requisitados,
                    COUNT(DISTINCT COALESCE(re.email_avaliador, rl.email_avaliador)) AS total_avaliadores,
                    ROUND(AVG(re.nota)::numeric, 2) AS media_notas,
                    CASE
                        WHEN ? IS NULL THEN FALSE
                        ELSE EXISTS (
                            SELECT 1
                              FROM jogatina j
                             WHERE LOWER(j.email_usuario) = LOWER(?)
                               AND LOWER(TRIM(j.jogo)) = LOWER(TRIM(a.jogo_avaliado))
                               AND j.data_jogada >= a.data_avaliacao
                        )
                    END AS usuario_jogou,
                    CASE
                        WHEN ? IS NULL THEN FALSE
                        ELSE EXISTS (
                            SELECT 1
                              FROM convocados_a_avaliar ca_u
                             WHERE ca_u.codigo_avaliacao = a.codigo_avaliacao
                               AND LOWER(ca_u.email_avaliador) = LOWER(?)
                        )
                    END AS usuario_requisitado,
                    CASE
                        WHEN ? IS NULL THEN FALSE
                        ELSE (
                            EXISTS (
                                SELECT 1
                                  FROM resposta_escala re_u
                                 WHERE re_u.codigo_avaliacao = a.codigo_avaliacao
                                   AND LOWER(re_u.email_avaliador) = LOWER(?)
                            )
                            OR EXISTS (
                                SELECT 1
                                  FROM resposta_livre rl_u
                                 WHERE rl_u.codigo_avaliacao = a.codigo_avaliacao
                                   AND LOWER(rl_u.email_avaliador) = LOWER(?)
                            )
                        )
                    END AS usuario_ja_respondeu,
                    (
                        SELECT ca_u.anonimato
                          FROM convocados_a_avaliar ca_u
                         WHERE ca_u.codigo_avaliacao = a.codigo_avaliacao
                           AND LOWER(ca_u.email_avaliador) = LOWER(?)
                         LIMIT 1
                    ) AS usuario_anonimato
                FROM avaliacao a
                LEFT JOIN convocados_a_avaliar ca_all
                  ON ca_all.codigo_avaliacao = a.codigo_avaliacao
                LEFT JOIN resposta_escala re
                  ON re.codigo_avaliacao = a.codigo_avaliacao
                LEFT JOIN resposta_livre rl
                  ON rl.codigo_avaliacao = a.codigo_avaliacao
                GROUP BY a.codigo_avaliacao, a.jogo_avaliado, a.data_avaliacao, a.descricao
                ORDER BY a.codigo_avaliacao ASC
                """;

        Map<Integer, AvaliacaoDetalheDTO> mapa = new LinkedHashMap<>();

        try (Connection conn = connectionFactory.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 1; i <= 8; i++) {
                    if (emailLimpo == null) {
                        ps.setNull(i, java.sql.Types.VARCHAR);
                    } else {
                        ps.setString(i, emailLimpo);
                    }
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        AvaliacaoDetalheDTO dto = new AvaliacaoDetalheDTO();
                        dto.setCodigo(rs.getInt("codigo_avaliacao"));
                        dto.setJogoAvaliado(rs.getString("jogo_avaliado"));
                        dto.setDataAvaliacao(rs.getDate("data_avaliacao").toLocalDate());
                        dto.setDescricao(rs.getString("descricao"));
                        dto.setTotalRequisitados(rs.getInt("total_requisitados"));
                        dto.setTotalAvaliadores(rs.getInt("total_avaliadores"));
                        Object mediaObj = rs.getObject("media_notas");
                        dto.setMediaNotas(mediaObj != null ? ((Number) mediaObj).doubleValue() : null);
                        dto.setUsuarioJogou(rs.getBoolean("usuario_jogou"));
                        dto.setUsuarioRequisitado(rs.getBoolean("usuario_requisitado"));
                        dto.setUsuarioJaRespondeu(rs.getBoolean("usuario_ja_respondeu"));
                        Object anonObj = rs.getObject("usuario_anonimato");
                        dto.setUsuarioAnonimato(anonObj != null ? (Boolean) anonObj : Boolean.FALSE);
                        dto.setQuestoes(new ArrayList<>());
                        mapa.put(dto.getCodigo(), dto);
                    }
                }
            }

            carregarQuestoesDasAvaliacoes(conn, mapa);
        }

        return new ArrayList<>(mapa.values());
    }

    public Optional<AvaliacaoDetalheDTO> buscarPorCodigo(int codigo, String emailUsuario) throws SQLException {
        return listarTodas(emailUsuario).stream()
                .filter(a -> a.getCodigo().equals(codigo))
                .findFirst();
    }

    /**
     * Verifica se o usuário jogou o jogo na data da avaliação ou em datas posteriores.
     */
    public boolean usuarioElegivel(String emailUsuario, int codigoAvaliacao) throws SQLException {
        if (emailUsuario == null || emailUsuario.trim().isEmpty()) {
            return false;
        }
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                      FROM avaliacao a
                      JOIN jogatina j
                        ON LOWER(TRIM(j.jogo)) = LOWER(TRIM(a.jogo_avaliado))
                     WHERE a.codigo_avaliacao = ?
                       AND LOWER(j.email_usuario) = LOWER(?)
                       AND j.data_jogada >= a.data_avaliacao
                )
                """;
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoAvaliacao);
            ps.setString(2, emailUsuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    /**
     * Cria a avaliação com exatamente 6 questões iniciais fixas em uma única transação JDBC.
     */
    public AvaliacaoDetalheDTO criarComQuestoes(Avaliacao avaliacao, List<String> enunciadosQuestoes) throws SQLException {
        if (avaliacao == null || avaliacao.getJogoAvaliado() == null || avaliacao.getJogoAvaliado().trim().isEmpty()) {
            throw new RegraNegocioException("Informe o nome do jogo avaliado.");
        }
        if (avaliacao.getDescricao() == null || avaliacao.getDescricao().trim().isEmpty()) {
            throw new RegraNegocioException("Informe a descrição da avaliação.");
        }

        Set<String> questoesUnicas = new LinkedHashSet<>();
        if (enunciadosQuestoes != null) {
            for (String en : enunciadosQuestoes) {
                if (en != null && !en.trim().isEmpty()) {
                    questoesUnicas.add(en.trim());
                }
            }
        }

        if (questoesUnicas.size() != 6) {
            throw new RegraNegocioException("Cada avaliação deve conter exatamente 6 questões distintas.");
        }

        LocalDate data = avaliacao.getDataAvaliacao() != null ? avaliacao.getDataAvaliacao() : LocalDate.now();
        String sqlInsertAvaliacao = """
                INSERT INTO avaliacao (jogo_avaliado, data_avaliacao, descricao)
                VALUES (?, ?, ?)
                RETURNING codigo_avaliacao
                """;
        String sqlInsertQuestao = """
                INSERT INTO questao_em_avaliacao (enunciado_questao, codigo_avaliacao)
                VALUES (?, ?)
                """;

        Integer novoCodigo;
        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertAvaliacao)) {
                    ps.setString(1, avaliacao.getJogoAvaliado().trim());
                    ps.setDate(2, Date.valueOf(data));
                    ps.setString(3, avaliacao.getDescricao().trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        novoCodigo = rs.getInt("codigo_avaliacao");
                    }
                }

                try (PreparedStatement psQ = conn.prepareStatement(sqlInsertQuestao)) {
                    for (String enunciado : questoesUnicas) {
                        psQ.setString(1, enunciado);
                        psQ.setInt(2, novoCodigo);
                        psQ.addBatch();
                    }
                    psQ.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                if ("23503".equals(e.getSQLState())) {
                    throw new RegraNegocioException("Uma ou mais questões informadas não estão cadastradas.");
                }
                if ("23505".equals(e.getSQLState())) {
                    throw new RegraNegocioException("Já existe uma avaliação cadastrada para este jogo nesta data.");
                }
                throw e;
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }

        return buscarPorCodigo(novoCodigo, null)
                .orElseThrow(() -> new SQLException("Falha ao recuperar a avaliação recém-criada."));
    }

    private void carregarQuestoesDasAvaliacoes(Connection conn, Map<Integer, AvaliacaoDetalheDTO> mapa) throws SQLException {
        if (mapa.isEmpty()) {
            return;
        }
        String sql = """
                SELECT qea.codigo_avaliacao, q.enunciado, q.tipo
                  FROM questao_em_avaliacao qea
                  JOIN questao q ON q.enunciado = qea.enunciado_questao
                 ORDER BY qea.codigo_avaliacao ASC, q.tipo ASC, q.enunciado ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int codigo = rs.getInt("codigo_avaliacao");
                AvaliacaoDetalheDTO dto = mapa.get(codigo);
                if (dto != null) {
                    dto.getQuestoes().add(new Questao(rs.getString("enunciado"), rs.getString("tipo")));
                }
            }
        }
    }
}