# Sistema de Avaliação de Jogos

Projeto Final de Banco de Dados, desenvolvido com PostgreSQL,
backend em Java (Spring Boot + JDBC puro) e frontend em React + Vite.

## Integrantes

* Pedro Henrique Batista Leite
* João Pedro Martins Valadão

## Natureza do Sistema e Particularidade

* **Natureza escolhida:** Pesquisa de satisfação ou opinião de jogos eletrônicos.
* **Particularidade implementada:**
  1. **Elegibilidade por histórico:** o sistema registra na tabela `Jogatina` quais jogos cada usuário jogou e em qual data (`data_jogada`). Um jogador só pode responder a uma avaliação caso tenha jogado aquele título na data da criação da avaliação ou posteriormente (`data_jogada >= data_avaliacao`).
  2. **Questões em escala e anonimato opcional:** cada avaliação reúne questões objetivas em escala (1 a 5) e questões de texto livre; ao responder, o avaliador pode optar por ocultar seu nome e e-mail na exibição pública (`anonimato = TRUE`).

## Como Rodar o Sistema

1. **Banco de dados (PostgreSQL):**
   * Crie um banco vazio no PostgreSQL (ex.: `avaliacao_jogos`).
   * Execute o script `database/schema.sql` para criar as tabelas e restrições de integridade.
   * Execute o script `database/carga.sql` para inserir os dados iniciais.

2. **Back-end (Java / Spring Boot + JDBC):**
   * Ajuste a URL, usuário e senha do PostgreSQL em `backend/src/main/resources/application.properties`.
   * Na pasta `backend/`, inicie a API:
     ```bash
     ./mvnw spring-boot:run
     ```

3. **Front-end (React / Vite):**
   * Na pasta `frontend/`, instale as dependências e execute o servidor:
     ```bash
     npm install
     npm run dev
     ```
   * Acesse `http://localhost:5173`.

## Relatórios

Cada relatório abaixo é apresentado na interface com gráfico (Recharts) e tabela, utilizando todos os recursos SQL solicitados.

---

### Relatório 1 — Média das Notas por Avaliação vs. Demais Jogos

* **Objetivo:** Calcular a média das notas em escala de cada avaliação e compará-la com a média geral obtida pelas demais avaliações, gerando um ranking de desempenho dos jogos.
* **Recursos SQL utilizados:**
  * **Junção interna (`JOIN`):** entre `avaliacao` e `resposta_escala`.
  * **Agregação e agrupamento:** `COUNT`, `AVG`, `GROUP BY` e `HAVING`.
  * **Subconsulta:** cálculo da média das notas das outras avaliações (`WHERE a_outros.codigo_avaliacao <> a.codigo_avaliacao`).
  * **Ordenação e ranking:** `RANK() OVER (ORDER BY AVG(re.nota) DESC)` e `ORDER BY`.
  * **Filtros diversos:** `WHERE` com intervalo de datas (`BETWEEN`) e filtro textual (`ILIKE`).
* **Imagem da tabela:**

  ![Relatório 1](docs/relatorio1.jpg)

* **Gráfico do Relatório 1**

  ![Relatório 1](docs/grafico1.jpg)

* **SQL utilizado:**
  ```sql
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
  ```

---

### Relatório 2 — Distribuição de Gêneros dos Usuários

* **Objetivo:** Exibir a quantidade e o percentual de usuários cadastrados por gênero, além do total de usuários de cada grupo que foram convocados para avaliar jogos.
* **Recursos SQL utilizados:**
  * **Junção externa (`LEFT JOIN`):** entre `usuario` e `convocados_a_avaliar`, mantendo no resultado gêneros mesmo sem convocações.
  * **Agregação e agrupamento:** `COUNT(DISTINCT ...)`, `GROUP BY` e `HAVING`.
  * **Subconsulta:** contagem total de usuários na faixa etária para cálculo do percentual.
  * **Ordenação:** `ORDER BY total_usuarios DESC, u.genero ASC`.
  * **Filtros diversos:** `WHERE` com faixa etária (`BETWEEN 12 AND 100`).
* **Imagem da tabela:**

  ![Relatório 2](docs/relatorio2.jpg)

* **Gráfico do Relatório 2**

  ![Relatório 2](docs/grafico2.jpg)

* **SQL utilizado:**
  ```sql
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
  ```

---

### Relatório 3 — Comparativo entre Usuários Anônimos e Identificados

* **Objetivo:** Comparar, em cada avaliação, quantos participantes escolheram responder de forma anônima versus quantos mantiveram a identificação pública.
* **Recursos SQL utilizados:**
  * **Junção interna (`JOIN`):** entre `avaliacao` e `convocados_a_avaliar`.
  * **Agregação e agrupamento:** `COUNT`, `SUM(CASE WHEN ...)`, `GROUP BY` e `HAVING`.
  * **Ordenação:** `ORDER BY a.codigo_avaliacao ASC`.
  * **Filtros diversos:** `WHERE` com intervalo de datas (`BETWEEN`) e filtro por jogos (`IN`).
* **Imagem da tabela:**

  ![Relatório 3](docs/relatorio3.jpg)

* **Gráfico do Relatório 3**

  ![Relatório 3](docs/grafico3.jpg)

* **SQL utilizado:**
  ```sql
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
  ```

---

### Relatório 4 — Jogadores elegíveis que ainda não responderam cada avaliação

* **Objetivo:** Identificar os jogadores que jogaram cada título na data da avaliação ou posteriormente, mas ainda não enviaram suas respostas.
* **Recursos SQL utilizados:** Junção interna (`JOIN`), junção externa (`LEFT JOIN` com `IS NULL`), filtros diversos (`WHERE` com comparação de datas `>=` e `ILIKE`) e ordenação/paginação (`ORDER BY` e `FETCH FIRST`).

* **Imagem da tabela:**

  ![Relatório 4](docs/relatorio4.jpg)

* **Gráfico do Relatório 4:**
  ![Relatório 4](docs/grafico4.jpg)

```sql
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
```