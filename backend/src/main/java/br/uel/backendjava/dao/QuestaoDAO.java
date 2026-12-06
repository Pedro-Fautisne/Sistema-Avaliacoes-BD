package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.Questao;
import br.uel.backendjava.model.RegraNegocioException;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class QuestaoDAO {

    private final ConnectionFactory connectionFactory;

    public QuestaoDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public List<Questao> listarTodas(String tipoFiltro) throws SQLException {
        boolean temFiltro = tipoFiltro != null && !tipoFiltro.trim().isEmpty() && !"todos".equalsIgnoreCase(tipoFiltro.trim());
        String sql = temFiltro
                ? "SELECT enunciado, tipo FROM questao WHERE tipo = ? ORDER BY tipo ASC, enunciado ASC"
                : "SELECT enunciado, tipo FROM questao ORDER BY tipo ASC, enunciado ASC";

        List<Questao> questoes = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (temFiltro) {
                ps.setString(1, tipoFiltro.trim().toLowerCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    questoes.add(new Questao(rs.getString("enunciado"), rs.getString("tipo")));
                }
            }
        }
        return questoes;
    }

    public Questao inserir(Questao questao) throws SQLException {
        if (questao == null || questao.getEnunciado() == null || questao.getEnunciado().trim().isEmpty()) {
            throw new RegraNegocioException("O enunciado da questão não pode ser vazio.");
        }
        String enunciadoLimpo = questao.getEnunciado().trim();
        if (enunciadoLimpo.length() > 150) {
            throw new RegraNegocioException("O enunciado deve ter no máximo 150 caracteres.");
        }
        if (questao.getTipo() == null || (!"escala".equalsIgnoreCase(questao.getTipo().trim()) && !"livre".equalsIgnoreCase(questao.getTipo().trim()))) {
            throw new RegraNegocioException("O tipo da questão deve ser 'escala' ou 'livre'.");
        }

        String tipoLimpo = questao.getTipo().trim().toLowerCase();
        String sql = "INSERT INTO questao (enunciado, tipo) VALUES (?, ?)";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, enunciadoLimpo);
            ps.setString(2, tipoLimpo);
            ps.executeUpdate();
            return new Questao(enunciadoLimpo, tipoLimpo);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new RegraNegocioException("Já existe uma questão cadastrada com este enunciado.");
            }
            throw e;
        }
    }

    public void excluir(String enunciado) throws SQLException {
        if (enunciado == null || enunciado.trim().isEmpty()) {
            throw new RegraNegocioException("Informe o enunciado da questão para excluir.");
        }

        String sqlVerificaUso = """
                SELECT (
                    EXISTS (SELECT 1 FROM questao_em_avaliacao WHERE enunciado_questao = ?)
                    OR
                    EXISTS (SELECT 1 FROM resposta_escala WHERE questao_enunciada = ?)
                    OR
                    EXISTS (SELECT 1 FROM resposta_livre WHERE questao_enunciada = ?)
                )
                """;
        String sqlDelete = "DELETE FROM questao WHERE enunciado = ?";

        try (Connection conn = connectionFactory.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlVerificaUso)) {
                psCheck.setString(1, enunciado);
                psCheck.setString(2, enunciado);
                psCheck.setString(3, enunciado);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getBoolean(1)) {
                        throw new RegraNegocioException("Não é possível excluir uma questão que já está vinculada a uma avaliação ou possui respostas.");
                    }
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(sqlDelete)) {
                psDel.setString(1, enunciado);
                int afetadas = psDel.executeUpdate();
                if (afetadas == 0) {
                    throw new RegraNegocioException("Questão não encontrada.");
                }
            }
        }
    }
}