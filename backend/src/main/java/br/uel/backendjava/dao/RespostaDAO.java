package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.RegraNegocioException;
import br.uel.backendjava.model.dto.RespostaPublicaDTO;
import br.uel.backendjava.model.dto.SubmissaoRespostaDTO;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RespostaDAO {

    private final ConnectionFactory connectionFactory;

    public RespostaDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    /**
     * Salva anonimato em convocados_a_avaliar e respostas em resposta_escala e resposta_livre
     * em uma única transação JDBC, garantindo que o usuário jogou o jogo na data da avaliação ou depois.
     */
    public void salvarAvaliacaoCompleta(int codigoAvaliacao, SubmissaoRespostaDTO submissao) throws SQLException {
        if (submissao == null || submissao.getEmailAvaliador() == null || submissao.getEmailAvaliador().trim().isEmpty()) {
            throw new RegraNegocioException("Identifique o usuário avaliador antes de enviar.");
        }

        String email = submissao.getEmailAvaliador().trim().toLowerCase();
        boolean anonimato = Boolean.TRUE.equals(submissao.getAnonimato());

        String sqlElegibilidade = """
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
        String sqlQuestoesDaAvaliacao = """
                SELECT q.enunciado, q.tipo
                  FROM questao_em_avaliacao qea
                  JOIN questao q ON q.enunciado = qea.enunciado_questao
                 WHERE qea.codigo_avaliacao = ?
                """;
        String sqlUpsertConvocado = """
                INSERT INTO convocados_a_avaliar (email_avaliador, codigo_avaliacao, anonimato)
                VALUES (?, ?, ?)
                ON CONFLICT (email_avaliador, codigo_avaliacao)
                DO UPDATE SET anonimato = EXCLUDED.anonimato
                """;
        String sqlUpsertEscala = """
                INSERT INTO resposta_escala (email_avaliador, codigo_avaliacao, questao_enunciada, nota)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (email_avaliador, codigo_avaliacao, questao_enunciada)
                DO UPDATE SET nota = EXCLUDED.nota
                """;
        String sqlUpsertLivre = """
                INSERT INTO resposta_livre (email_avaliador, codigo_avaliacao, questao_enunciada, texto)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (email_avaliador, codigo_avaliacao, questao_enunciada)
                DO UPDATE SET texto = EXCLUDED.texto
                """;

        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlElegibilidade)) {
                    ps.setString(1, email);
                    ps.setInt(2, codigoAvaliacao);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RegraNegocioException("Avaliação não encontrada.");
                        }
                        String jogoAvaliado = rs.getString("jogo_avaliado");
                        LocalDate dataAvaliacao = rs.getDate("data_avaliacao").toLocalDate();
                        boolean elegivel = rs.getBoolean("elegivel");

                        if (!elegivel) {
                            throw new RegraNegocioException(
                                    "Acesso negado: somente usuários que jogaram \"" + jogoAvaliado
                                            + "\" a partir de " + dataAvaliacao + " podem realizar esta avaliação.");
                        }
                    }
                }

                Map<String, String> tiposPorQuestao = new HashMap<>();
                try (PreparedStatement psQ = conn.prepareStatement(sqlQuestoesDaAvaliacao)) {
                    psQ.setInt(1, codigoAvaliacao);
                    try (ResultSet rs = psQ.executeQuery()) {
                        while (rs.next()) {
                            tiposPorQuestao.put(rs.getString("enunciado"), rs.getString("tipo"));
                        }
                    }
                }

                if (tiposPorQuestao.isEmpty()) {
                    throw new RegraNegocioException("Esta avaliação ainda não possui questões vinculadas.");
                }

                List<SubmissaoRespostaDTO.ItemRespostaEscala> escalas =
                        submissao.getRespostasEscala() != null ? submissao.getRespostasEscala() : List.of();
                List<SubmissaoRespostaDTO.ItemRespostaLivre> livres =
                        submissao.getRespostasLivre() != null ? submissao.getRespostasLivre() : List.of();

                if (escalas.isEmpty() && livres.isEmpty()) {
                    throw new RegraNegocioException("Responda às questões da avaliação antes de enviar.");
                }

                try (PreparedStatement psConv = conn.prepareStatement(sqlUpsertConvocado)) {
                    psConv.setString(1, email);
                    psConv.setInt(2, codigoAvaliacao);
                    psConv.setBoolean(3, anonimato);
                    psConv.executeUpdate();
                }

                try (PreparedStatement psEsc = conn.prepareStatement(sqlUpsertEscala)) {
                    for (SubmissaoRespostaDTO.ItemRespostaEscala item : escalas) {
                        String tipoEsperado = tiposPorQuestao.get(item.getEnunciadoQuestao());
                        if (!"escala".equals(tipoEsperado)) {
                            throw new RegraNegocioException("Questão inválida para resposta em escala: " + item.getEnunciadoQuestao());
                        }
                        if (item.getRespostaNumero() == null || item.getRespostaNumero() < 1 || item.getRespostaNumero() > 5) {
                            throw new RegraNegocioException("Todas as notas de escala devem estar entre 1 e 5.");
                        }
                        psEsc.setString(1, email);
                        psEsc.setInt(2, codigoAvaliacao);
                        psEsc.setString(3, item.getEnunciadoQuestao());
                        psEsc.setInt(4, item.getRespostaNumero());
                        psEsc.addBatch();
                    }
                    psEsc.executeBatch();
                }

                try (PreparedStatement psLiv = conn.prepareStatement(sqlUpsertLivre)) {
                    for (SubmissaoRespostaDTO.ItemRespostaLivre item : livres) {
                        String tipoEsperado = tiposPorQuestao.get(item.getEnunciadoQuestao());
                        if (!"livre".equals(tipoEsperado)) {
                            throw new RegraNegocioException("Questão inválida para resposta livre: " + item.getEnunciadoQuestao());
                        }
                        if (item.getRespostaTexto() == null || item.getRespostaTexto().trim().isEmpty()) {
                            throw new RegraNegocioException("Preencha todas as questões de texto livre.");
                        }
                        String textoLimpo = item.getRespostaTexto().trim();
                        if (textoLimpo.length() > 350) {
                            throw new RegraNegocioException("As respostas de texto livre devem ter no máximo 350 caracteres.");
                        }
                        psLiv.setString(1, email);
                        psLiv.setInt(2, codigoAvaliacao);
                        psLiv.setString(3, item.getEnunciadoQuestao());
                        psLiv.setString(4, textoLimpo);
                        psLiv.addBatch();
                    }
                    psLiv.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                if ("P0001".equals(e.getSQLState()) || "23514".equals(e.getSQLState()) || "23503".equals(e.getSQLState())) {
                    throw new RegraNegocioException(e.getMessage());
                }
                throw e;
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Lista as respostas submetidas em uma avaliação respeitando o anonimato de cada avaliador.
     */
    public List<RespostaPublicaDTO> listarRespostasPublicas(int codigoAvaliacao) throws SQLException {
        String sql = """
                SELECT
                    ca.email_avaliador,
                    CASE WHEN ca.anonimato THEN 'Avaliador Anônimo' ELSE u.nome END AS autor_exibicao,
                    CASE WHEN ca.anonimato THEN NULL ELSE u.email END AS email_exibicao,
                    ca.anonimato,
                    q.enunciado,
                    q.tipo,
                    re.nota,
                    rl.texto
                FROM convocados_a_avaliar ca
                JOIN usuario u
                  ON u.email = ca.email_avaliador
                JOIN questao_em_avaliacao qea
                  ON qea.codigo_avaliacao = ca.codigo_avaliacao
                JOIN questao q
                  ON q.enunciado = qea.enunciado_questao
                LEFT JOIN resposta_escala re
                  ON re.email_avaliador = ca.email_avaliador
                 AND re.codigo_avaliacao = ca.codigo_avaliacao
                 AND re.questao_enunciada = qea.enunciado_questao
                LEFT JOIN resposta_livre rl
                  ON rl.email_avaliador = ca.email_avaliador
                 AND rl.codigo_avaliacao = ca.codigo_avaliacao
                 AND rl.questao_enunciada = qea.enunciado_questao
                WHERE ca.codigo_avaliacao = ?
                  AND (re.nota IS NOT NULL OR rl.texto IS NOT NULL)
                ORDER BY ca.anonimato ASC, autor_exibicao ASC, ca.email_avaliador ASC, q.tipo DESC, q.enunciado ASC
                """;

        Map<String, RespostaPublicaDTO> agrupado = new LinkedHashMap<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, codigoAvaliacao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String chaveInterna = rs.getString("email_avaliador");
                    RespostaPublicaDTO dto = agrupado.computeIfAbsent(chaveInterna, k -> {
                        RespostaPublicaDTO novo = new RespostaPublicaDTO();
                        try {
                            novo.setAutorExibicao(rs.getString("autor_exibicao"));
                            novo.setEmailExibicao(rs.getString("email_exibicao"));
                            novo.setAnonimato(rs.getBoolean("anonimato"));
                        } catch (SQLException ignored) {
                        }
                        return novo;
                    });

                    RespostaPublicaDTO.ItemRespostaPublica item = new RespostaPublicaDTO.ItemRespostaPublica();
                    item.setEnunciadoQuestao(rs.getString("enunciado"));
                    item.setTipo(rs.getString("tipo"));
                    Object notaObj = rs.getObject("nota");
                    item.setRespostaNumero(notaObj != null ? ((Number) notaObj).intValue() : null);
                    item.setRespostaTexto(rs.getString("texto"));
                    dto.getItens().add(item);
                }
            }
        }

        for (RespostaPublicaDTO dto : agrupado.values()) {
            double soma = 0;
            int count = 0;
            for (RespostaPublicaDTO.ItemRespostaPublica item : dto.getItens()) {
                if (item.getRespostaNumero() != null) {
                    soma += item.getRespostaNumero();
                    count++;
                }
            }
            dto.setMediaAvaliador(count > 0 ? Math.round((soma / count) * 100.0) / 100.0 : null);
        }

        return new ArrayList<>(agrupado.values());
    }

    /**
     * Retorna as respostas do próprio usuário logado para permitir visualização/edição.
     */
    public SubmissaoRespostaDTO buscarRespostasDoUsuario(int codigoAvaliacao, String emailUsuario) throws SQLException {
        String sqlAnon = """
                SELECT anonimato
                  FROM convocados_a_avaliar
                 WHERE codigo_avaliacao = ? AND LOWER(email_avaliador) = LOWER(?)
                """;
        String sqlEscala = """
                SELECT questao_enunciada, nota
                  FROM resposta_escala
                 WHERE codigo_avaliacao = ? AND LOWER(email_avaliador) = LOWER(?)
                """;
        String sqlLivre = """
                SELECT questao_enunciada, texto
                  FROM resposta_livre
                 WHERE codigo_avaliacao = ? AND LOWER(email_avaliador) = LOWER(?)
                """;

        SubmissaoRespostaDTO dto = new SubmissaoRespostaDTO();
        dto.setEmailAvaliador(emailUsuario);
        dto.setAnonimato(false);
        List<SubmissaoRespostaDTO.ItemRespostaEscala> escalas = new ArrayList<>();
        List<SubmissaoRespostaDTO.ItemRespostaLivre> livres = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlAnon)) {
                ps.setInt(1, codigoAvaliacao);
                ps.setString(2, emailUsuario.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        dto.setAnonimato(rs.getBoolean("anonimato"));
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlEscala)) {
                ps.setInt(1, codigoAvaliacao);
                ps.setString(2, emailUsuario.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        SubmissaoRespostaDTO.ItemRespostaEscala item = new SubmissaoRespostaDTO.ItemRespostaEscala();
                        item.setEnunciadoQuestao(rs.getString("questao_enunciada"));
                        item.setRespostaNumero(rs.getInt("nota"));
                        escalas.add(item);
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlLivre)) {
                ps.setInt(1, codigoAvaliacao);
                ps.setString(2, emailUsuario.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        SubmissaoRespostaDTO.ItemRespostaLivre item = new SubmissaoRespostaDTO.ItemRespostaLivre();
                        item.setEnunciadoQuestao(rs.getString("questao_enunciada"));
                        item.setRespostaTexto(rs.getString("texto"));
                        livres.add(item);
                    }
                }
            }
        }

        dto.setRespostasEscala(escalas);
        dto.setRespostasLivre(livres);
        return dto;
    }
}