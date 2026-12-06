package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.Jogatina;
import br.uel.backendjava.model.RegraNegocioException;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JogatinaDAO {

    private final ConnectionFactory connectionFactory;

    public JogatinaDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public List<Jogatina> listarPorUsuario(String emailUsuario) throws SQLException {
        String sql = """
                SELECT email_usuario, jogo, data_jogada
                  FROM jogatina
                 WHERE LOWER(email_usuario) = LOWER(?)
                 ORDER BY data_jogada DESC, jogo ASC
                """;
        List<Jogatina> lista = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailUsuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Jogatina(
                            rs.getString("email_usuario"),
                            rs.getString("jogo"),
                            rs.getDate("data_jogada").toLocalDate()
                    ));
                }
            }
        }
        return lista;
    }

    public List<String> listarJogosConhecidos() throws SQLException {
        String sql = """
                SELECT DISTINCT nome_jogo
                  FROM (
                        SELECT jogo_avaliado AS nome_jogo FROM avaliacao
                        UNION
                        SELECT jogo AS nome_jogo FROM jogatina
                  ) jogos
                 ORDER BY nome_jogo ASC
                """;
        List<String> jogos = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jogos.add(rs.getString("nome_jogo"));
            }
        }
        return jogos;
    }

    public Jogatina registrarOuAtualizar(Jogatina jogatina) throws SQLException {
        if (jogatina == null || jogatina.getEmailUsuario() == null || jogatina.getEmailUsuario().trim().isEmpty()) {
            throw new RegraNegocioException("E-mail do usuário é obrigatório para registrar jogatina.");
        }
        if (jogatina.getJogo() == null || jogatina.getJogo().trim().isEmpty()) {
            throw new RegraNegocioException("Informe o nome do jogo.");
        }
        LocalDate data = jogatina.getDataJogatina() != null ? jogatina.getDataJogatina() : LocalDate.now();

        String sql = """
                INSERT INTO jogatina (jogo, email_usuario, data_jogada)
                VALUES (?, ?, ?)
                ON CONFLICT (jogo, email_usuario)
                DO UPDATE SET data_jogada = EXCLUDED.data_jogada
                """;

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jogatina.getJogo().trim());
            ps.setString(2, jogatina.getEmailUsuario().trim().toLowerCase());
            ps.setDate(3, Date.valueOf(data));
            ps.executeUpdate();
            jogatina.setEmailUsuario(jogatina.getEmailUsuario().trim().toLowerCase());
            jogatina.setJogo(jogatina.getJogo().trim());
            jogatina.setDataJogatina(data);
            return jogatina;
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new RegraNegocioException("Usuário não encontrado para registrar a jogatina.");
            }
            throw e;
        }
    }

    public boolean usuarioJogouJogo(String emailUsuario, String jogo) throws SQLException {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                      FROM jogatina
                     WHERE LOWER(email_usuario) = LOWER(?)
                       AND LOWER(TRIM(jogo)) = LOWER(TRIM(?))
                )
                """;

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailUsuario.trim());
            ps.setString(2, jogo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }
}