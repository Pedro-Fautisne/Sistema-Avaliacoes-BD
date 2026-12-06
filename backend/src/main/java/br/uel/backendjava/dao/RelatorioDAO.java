package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.dto.RelatorioAnonimatoDTO;
import br.uel.backendjava.model.dto.RelatorioGeneroDTO;
import br.uel.backendjava.model.dto.RelatorioMediaJogoDTO;
import br.uel.backendjava.model.dto.RelatorioPendenteDTO;
import br.uel.backendjava.model.dto.ResumoGeralDTO;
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
public class RelatorioDAO {

    private final ConnectionFactory connectionFactory;

    public RelatorioDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public ResumoGeralDTO obterResumoGeral() throws SQLException {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM usuario) AS total_usuarios,
                    (SELECT COUNT(*) FROM jogatina) AS total_jogatinas,
                    (SELECT COUNT(*) FROM avaliacao) AS total_avaliacoes,
                    (SELECT COUNT(*) FROM questao) AS total_questoes,
                    (SELECT COUNT(*) FROM resposta_escala) AS total_respostas_escala,
                    (SELECT COUNT(*) FROM resposta_livre) AS total_respostas_livre
                """;
        ResumoGeralDTO dto = new ResumoGeralDTO();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                dto.setTotalUsuarios(rs.getInt("total_usuarios"));
                dto.setTotalJogatinas(rs.getInt("total_jogatinas"));
                dto.setTotalAvaliacoes(rs.getInt("total_avaliacoes"));
                dto.setTotalQuestoes(rs.getInt("total_questoes"));
                dto.setTotalRespostasEscala(rs.getInt("total_respostas_escala"));
                dto.setTotalRespostasLivre(rs.getInt("total_respostas_livre"));
            }
        }
        return dto;
    }

    /**
     * Relatório 1: Média da nota, pelas avaliações, de cada jogo comparando com a média dos demais jogos (Gráfico de Barras).
     * Recursos SQL: JOIN, COUNT, AVG, GROUP BY, HAVING, Subconsulta, RANK(), ORDER BY, WHERE (BETWEEN, ILIKE).
     */
    public List<RelatorioMediaJogoDTO> relatorioMediaPorAvaliacao(
            LocalDate dataInicio,
            LocalDate dataFim,
            String filtroJogo) throws SQLException {
        LocalDate inicio = dataInicio != null ? dataInicio : LocalDate.of(1900, 1, 1);
        LocalDate fim = dataFim != null ? dataFim : LocalDate.of(2100, 12, 31);
        String likeJogo = "%" + (filtroJogo != null ? filtroJogo.trim() : "") + "%";

        String sql = """
                SELECT
                    RANK() OVER (ORDER BY AVG(re.nota) DESC) AS posicao_ranking,
                    a.codigo_avaliacao,
                    a.jogo_avaliado,
                    a.data_avaliacao,
                    a.descricao,
                    COUNT(DISTINCT re.email_avaliador) AS total_avaliadores,
                    COUNT(re.nota) AS total_respostas,
                    ROUND(AVG(re.nota)::numeric, 2) AS media_avaliacao,
                    ROUND(
                        COALESCE(
                            (
                                SELECT AVG(re_outros.nota)::numeric
                                  FROM resposta_escala re_outros
                                  JOIN avaliacao a_outros
                                    ON a_outros.codigo_avaliacao = re_outros.codigo_avaliacao
                                 WHERE a_outros.codigo_avaliacao <> a.codigo_avaliacao
                            ),
                            AVG(re.nota)::numeric
                        ),
                        2
                    ) AS media_demais_jogos,
                    ROUND(
                        (
                            AVG(re.nota) - COALESCE(
                                (
                                    SELECT AVG(re_outros.nota)
                                      FROM resposta_escala re_outros
                                      JOIN avaliacao a_outros
                                        ON a_outros.codigo_avaliacao = re_outros.codigo_avaliacao
                                     WHERE a_outros.codigo_avaliacao <> a.codigo_avaliacao
                                ),
                                AVG(re.nota)
                            )
                        )::numeric,
                        2
                    ) AS diferenca_demais
                FROM avaliacao a
                JOIN resposta_escala re
                  ON re.codigo_avaliacao = a.codigo_avaliacao
                WHERE a.data_avaliacao BETWEEN ? AND ?
                  AND a.jogo_avaliado ILIKE ?
                GROUP BY a.codigo_avaliacao, a.jogo_avaliado, a.data_avaliacao, a.descricao
                HAVING COUNT(re.nota) >= 1
                ORDER BY media_avaliacao DESC, total_avaliadores DESC
                """;

        List<RelatorioMediaJogoDTO> lista = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fim));
            ps.setString(3, likeJogo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioMediaJogoDTO dto = new RelatorioMediaJogoDTO();
                    dto.setPosicaoRanking(rs.getInt("posicao_ranking"));
                    dto.setCodigoAvaliacao(rs.getInt("codigo_avaliacao"));
                    dto.setJogoAvaliado(rs.getString("jogo_avaliado"));
                    dto.setDataAvaliacao(rs.getDate("data_avaliacao").toLocalDate());
                    dto.setDescricao(rs.getString("descricao"));
                    dto.setTotalAvaliadores(rs.getInt("total_avaliadores"));
                    dto.setTotalRespostas(rs.getInt("total_respostas"));
                    dto.setMediaAvaliacao(rs.getDouble("media_avaliacao"));
                    dto.setMediaDemaisJogos(rs.getDouble("media_demais_jogos"));
                    dto.setDiferencaDemais(rs.getDouble("diferenca_demais"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Relatório 2: Distribuição de gêneros dos usuários (Gráfico de Pizza).
     * Recursos SQL: LEFT JOIN, COUNT, GROUP BY, HAVING, Subconsulta, WHERE BETWEEN (faixa etária), ORDER BY.
     */
    public List<RelatorioGeneroDTO> relatorioDistribuicaoGeneros(
            Integer idadeMin,
            Integer idadeMax) throws SQLException {
        int min = idadeMin != null ? idadeMin : 12;
        int max = idadeMax != null ? idadeMax : 100;

        String sql = """
                SELECT
                    u.genero,
                    COUNT(DISTINCT u.email) AS total_usuarios,
                    COUNT(DISTINCT ca.email_avaliador) AS usuarios_convocados,
                    ROUND(
                        (COUNT(DISTINCT u.email)::numeric * 100.0) /
                        NULLIF((SELECT COUNT(*) FROM usuario u2 WHERE u2.idade BETWEEN ? AND ?), 0),
                        2
                    ) AS percentual_usuarios
                FROM usuario u
                LEFT JOIN convocados_a_avaliar ca
                  ON LOWER(ca.email_avaliador) = LOWER(u.email)
                WHERE u.idade BETWEEN ? AND ?
                GROUP BY u.genero
                HAVING COUNT(DISTINCT u.email) >= 1
                ORDER BY total_usuarios DESC, u.genero ASC
                """;

        List<RelatorioGeneroDTO> lista = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, min);
            ps.setInt(2, max);
            ps.setInt(3, min);
            ps.setInt(4, max);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioGeneroDTO dto = new RelatorioGeneroDTO();
                    dto.setGenero(rs.getString("genero"));
                    dto.setTotalUsuarios(rs.getInt("total_usuarios"));
                    dto.setUsuariosConvocados(rs.getInt("usuarios_convocados"));
                    dto.setPercentualUsuarios(rs.getDouble("percentual_usuarios"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Relatório 3: Comparação entre usuários que escolheram anonimato e os que não escolheram.
     * Recursos SQL: JOIN, COUNT, SUM(CASE), GROUP BY, HAVING, WHERE (BETWEEN, IN), ORDER BY.
     */
    public List<RelatorioAnonimatoDTO> relatorioComparativoAnonimato(
            List<String> jogos,
            LocalDate dataInicio,
            LocalDate dataFim) throws SQLException {
        LocalDate inicio = dataInicio != null ? dataInicio : LocalDate.of(1900, 1, 1);
        LocalDate fim = dataFim != null ? dataFim : LocalDate.of(2100, 12, 31);

        List<String> jogosValidos = new ArrayList<>();
        if (jogos != null) {
            for (String j : jogos) {
                if (j != null && !j.trim().isEmpty()) {
                    jogosValidos.add(j.trim());
                }
            }
        }

        StringBuilder filtroJogosSql = new StringBuilder();
        if (!jogosValidos.isEmpty()) {
            filtroJogosSql.append(" AND a.jogo_avaliado IN (");
            for (int i = 0; i < jogosValidos.size(); i++) {
                if (i > 0) filtroJogosSql.append(", ");
                filtroJogosSql.append("?");
            }
            filtroJogosSql.append(")");
        }

        String sql = """
                SELECT
                    a.codigo_avaliacao,
                    a.jogo_avaliado,
                    a.data_avaliacao,
                    COUNT(ca.email_avaliador) AS total_participantes,
                    SUM(CASE WHEN ca.anonimato IS TRUE THEN 1 ELSE 0 END) AS qtd_anonimos,
                    SUM(CASE WHEN ca.anonimato IS FALSE OR ca.anonimato IS NULL THEN 1 ELSE 0 END) AS qtd_identificados,
                    ROUND(
                        CASE
                            WHEN COUNT(ca.email_avaliador) = 0 THEN 0
                            ELSE (SUM(CASE WHEN ca.anonimato IS TRUE THEN 1 ELSE 0 END)::numeric * 100.0) / COUNT(ca.email_avaliador)
                        END,
                        2
                    ) AS percentual_anonimato
                FROM avaliacao a
                JOIN convocados_a_avaliar ca
                  ON ca.codigo_avaliacao = a.codigo_avaliacao
                WHERE a.data_avaliacao BETWEEN ? AND ?
                  %s
                GROUP BY a.codigo_avaliacao, a.jogo_avaliado, a.data_avaliacao
                HAVING COUNT(ca.email_avaliador) >= 1
                ORDER BY a.codigo_avaliacao ASC
                """.formatted(filtroJogosSql);

        List<RelatorioAnonimatoDTO> lista = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setDate(idx++, Date.valueOf(inicio));
            ps.setDate(idx++, Date.valueOf(fim));
            for (String jogo : jogosValidos) {
                ps.setString(idx++, jogo);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioAnonimatoDTO dto = new RelatorioAnonimatoDTO();
                    dto.setCodigoAvaliacao(rs.getInt("codigo_avaliacao"));
                    dto.setJogoAvaliado(rs.getString("jogo_avaliado"));
                    dto.setDataAvaliacao(rs.getDate("data_avaliacao").toLocalDate());
                    dto.setTotalParticipantes(rs.getInt("total_participantes"));
                    dto.setQtdAnonimos(rs.getInt("qtd_anonimos"));
                    dto.setQtdIdentificados(rs.getInt("qtd_identificados"));
                    dto.setPercentualAnonimato(rs.getDouble("percentual_anonimato"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    /**
     * Relatório 4: Quem ainda não respondeu cada avaliação.
     * Recursos SQL: JOIN, LEFT JOIN (junção externa com IS NULL), WHERE (IN, ILIKE), ORDER BY, FETCH FIRST.
     */
    public List<RelatorioPendenteDTO> relatorioPendentesPorAvaliacao(
            List<String> jogos,
            String buscaUsuario,
            int limite) throws SQLException {
        String termoUsuario = "%" + (buscaUsuario != null ? buscaUsuario.trim() : "") + "%";
        int limitSeguro = Math.max(1, Math.min(limite <= 0 ? 50 : limite, 200));

        List<String> jogosValidos = new ArrayList<>();
        if (jogos != null) {
            for (String j : jogos) {
                if (j != null && !j.trim().isEmpty()) {
                    jogosValidos.add(j.trim());
                }
            }
        }

        StringBuilder filtroJogosSql = new StringBuilder();
        if (!jogosValidos.isEmpty()) {
            filtroJogosSql.append(" AND a.jogo_avaliado IN (");
            for (int i = 0; i < jogosValidos.size(); i++) {
                if (i > 0) filtroJogosSql.append(", ");
                filtroJogosSql.append("?");
            }
            filtroJogosSql.append(")");
        }

        String sql = """
                SELECT
                    a.codigo_avaliacao,
                    a.jogo_avaliado,
                    a.data_avaliacao,
                    u.nome AS nome_usuario,
                    u.email AS email_usuario,
                    j.data_jogada,
                    ca.anonimato
                FROM convocados_a_avaliar ca
                JOIN usuario u
                  ON LOWER(u.email) = LOWER(ca.email_avaliador)
                JOIN avaliacao a
                  ON a.codigo_avaliacao = ca.codigo_avaliacao
                LEFT JOIN jogatina j
                  ON LOWER(j.email_usuario) = LOWER(u.email)
                 AND LOWER(TRIM(j.jogo)) = LOWER(TRIM(a.jogo_avaliado))
                LEFT JOIN resposta_escala re
                  ON LOWER(re.email_avaliador) = LOWER(ca.email_avaliador)
                 AND re.codigo_avaliacao = ca.codigo_avaliacao
                LEFT JOIN resposta_livre rl
                  ON LOWER(rl.email_avaliador) = LOWER(ca.email_avaliador)
                 AND rl.codigo_avaliacao = ca.codigo_avaliacao
                WHERE re.email_avaliador IS NULL
                  AND rl.email_avaliador IS NULL
                  AND (u.nome ILIKE ? OR u.email ILIKE ?)
                  %s
                ORDER BY a.codigo_avaliacao ASC, u.nome ASC
                FETCH FIRST ? ROWS ONLY
                """.formatted(filtroJogosSql);

        List<RelatorioPendenteDTO> lista = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, termoUsuario);
            ps.setString(idx++, termoUsuario);
            for (String jogo : jogosValidos) {
                ps.setString(idx++, jogo);
            }
            ps.setInt(idx, limitSeguro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RelatorioPendenteDTO dto = new RelatorioPendenteDTO();
                    dto.setCodigoAvaliacao(rs.getInt("codigo_avaliacao"));
                    dto.setJogoAvaliado(rs.getString("jogo_avaliado"));
                    dto.setDataAvaliacao(rs.getDate("data_avaliacao").toLocalDate());
                    dto.setNomeUsuario(rs.getString("nome_usuario"));
                    dto.setEmailUsuario(rs.getString("email_usuario"));
                    Date dtJogada = rs.getDate("data_jogada");
                    dto.setDataJogada(dtJogada != null ? dtJogada.toLocalDate() : null);
                    dto.setAnonimato(rs.getBoolean("anonimato"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }
}