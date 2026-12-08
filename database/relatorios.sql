-- ----------------------------------------------------------------------------
-- RELATÓRIO 1: Média das notas por avaliação vs. média dos demais jogos
-- Recursos SQL: JOIN, COUNT, AVG, GROUP BY, HAVING, Subconsulta, RANK(),
--               ORDER BY, WHERE (BETWEEN, ILIKE)
-- ----------------------------------------------------------------------------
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
WHERE a.data_avaliacao BETWEEN '1900-01-01' AND '2100-12-31'
  AND a.jogo_avaliado ILIKE '%%'
GROUP BY a.codigo_avaliacao, a.jogo_avaliado, a.data_avaliacao, a.descricao
HAVING COUNT(re.nota) >= 1
ORDER BY media_avaliacao DESC, total_avaliadores DESC;

-- ----------------------------------------------------------------------------
-- RELATÓRIO 2: Distribuição de gêneros dos usuários
-- Recursos SQL: LEFT JOIN, COUNT, GROUP BY, HAVING, Subconsulta,
--               WHERE (BETWEEN), ORDER BY
-- ----------------------------------------------------------------------------
SELECT
    u.genero,
    COUNT(DISTINCT u.email) AS total_usuarios,
    COUNT(DISTINCT ca.email_avaliador) AS usuarios_convocados,
    ROUND(
        (COUNT(DISTINCT u.email)::numeric * 100.0) /
        NULLIF((SELECT COUNT(*) FROM usuario u2 WHERE u2.idade BETWEEN 12 AND 100), 0),
        2
    ) AS percentual_usuarios
FROM usuario u
LEFT JOIN convocados_a_avaliar ca
  ON LOWER(ca.email_avaliador) = LOWER(u.email)
WHERE u.idade BETWEEN 12 AND 100
GROUP BY u.genero
HAVING COUNT(DISTINCT u.email) >= 1
ORDER BY total_usuarios DESC, u.genero ASC;

-- ----------------------------------------------------------------------------
-- RELATÓRIO 3: Comparativo entre usuários anônimos e identificados
-- Recursos SQL: JOIN, COUNT, SUM(CASE), GROUP BY, HAVING,
--               WHERE (BETWEEN), ORDER BY
-- ----------------------------------------------------------------------------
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
WHERE a.data_avaliacao BETWEEN '1900-01-01' AND '2100-12-31'
GROUP BY a.codigo_avaliacao, a.jogo_avaliado, a.data_avaliacao
HAVING COUNT(ca.email_avaliador) >= 1
ORDER BY a.codigo_avaliacao ASC;

-- ----------------------------------------------------------------------------
-- RELATÓRIO 4: Jogadores elegíveis que ainda não responderam cada avaliação
-- Recursos SQL: JOIN, LEFT JOIN (junção externa com IS NULL),
--               WHERE (comparação de datas >=, ILIKE), ORDER BY, FETCH FIRST
-- ----------------------------------------------------------------------------
SELECT
    a.codigo_avaliacao,
    a.jogo_avaliado,
    a.data_avaliacao,
    u.nome AS nome_usuario,
    u.email AS email_usuario,
    j.data_jogada,
    COALESCE(ca.anonimato, FALSE) AS anonimato
FROM jogatina j
JOIN usuario u
  ON LOWER(u.email) = LOWER(j.email_usuario)
JOIN avaliacao a
  ON LOWER(TRIM(a.jogo_avaliado)) = LOWER(TRIM(j.jogo))
LEFT JOIN convocados_a_avaliar ca
  ON LOWER(ca.email_avaliador) = LOWER(u.email)
 AND ca.codigo_avaliacao = a.codigo_avaliacao
LEFT JOIN resposta_escala re
  ON LOWER(re.email_avaliador) = LOWER(u.email)
 AND re.codigo_avaliacao = a.codigo_avaliacao
LEFT JOIN resposta_livre rl
  ON LOWER(rl.email_avaliador) = LOWER(u.email)
 AND rl.codigo_avaliacao = a.codigo_avaliacao
WHERE j.data_jogada >= a.data_avaliacao
  AND re.email_avaliador IS NULL
  AND rl.email_avaliador IS NULL
  AND (u.nome ILIKE '%%' OR u.email ILIKE '%%')
ORDER BY a.codigo_avaliacao ASC, u.nome ASC
FETCH FIRST 50 ROWS ONLY;