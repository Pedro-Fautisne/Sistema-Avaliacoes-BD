import React, { useEffect, useMemo, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { api } from "./services/api";
import {
  GameCoverIcon,
  JoystickIcon,
  Ps1ControllerIcon,
  RetroPcIcon,
  TrophyIcon,
} from "./components/RetroIcons";

const PIE_COLORS = ["#d97870", "#7aa3a3", "#dfd0b4", "#8fa893", "#c49a76"];

function aplicarMensagemValidacaoPt(e, regras = {}) {
  const el = e.target;
  const v = el.validity;
  if (v.valueMissing) {
    el.setCustomValidity(regras.obrigatorio || "Por favor, preencha este campo.");
  } else if (v.typeMismatch && el.type === "email") {
    el.setCustomValidity("Por favor, informe um endereço de e-mail válido.");
  } else if (v.rangeUnderflow) {
    el.setCustomValidity(
      regras.minimo || `O valor deve ser maior ou igual a ${el.min}.`
    );
  } else if (v.rangeOverflow) {
    el.setCustomValidity(
      regras.maximo || `O valor deve ser menor ou igual a ${el.max}.`
    );
  } else if (v.tooLong) {
    el.setCustomValidity(
      `O texto deve ter no máximo ${el.maxLength} caracteres.`
    );
  } else if (v.badInput) {
    el.setCustomValidity("Por favor, insira um valor válido.");
  } else {
    el.setCustomValidity("");
  }
}

function limparMensagemValidacao(e) {
  e.target.setCustomValidity("");
}

export default function App() {
  const [abaAtiva, setAbaAtiva] = useState("catalogo");
  const [jogoSelecionado, setJogoSelecionado] = useState("TODOS");

  const [usuarios, setUsuarios] = useState([]);
  const [usuarioAtivo, setUsuarioAtivo] = useState("");
  const [jogosConhecidos, setJogosConhecidos] = useState([]);
  const [avaliacoes, setAvaliacoes] = useState([]);
  const [minhasJogatinas, setMinhasJogatinas] = useState([]);

  const [feedback, setFeedback] = useState({ tipo: "", texto: "" });
  const [carregando, setCarregando] = useState(false);

  // Estados de formulário / painéis inline
  const [avaliacaoRespondendo, setAvaliacaoRespondendo] = useState(null);
  const [notasEscala, setNotasEscala] = useState({});
  const [textosLivre, setTextosLivre] = useState({});
  const [anonimatoResp, setAnonimatoResp] = useState(false);

  const [avaliacaoPublica, setAvaliacaoPublica] = useState(null);
  const [respostasPublicas, setRespostasPublicas] = useState([]);

  const [avaliacaoConvocando, setAvaliacaoConvocando] = useState(null);
  const [elegiveisJogo, setElegiveisJogo] = useState([]);

  // Formulário Nova Jogatina
  const [novoJogoJogatina, setNovoJogoJogatina] = useState("");
  const [novaDataJogatina, setNovaDataJogatina] = useState(
    new Date().toISOString().slice(0, 10)
  );

  // Formulário Novo Usuário
  const [formUsuario, setFormUsuario] = useState({
    email: "",
    nome: "",
    idade: 20,
    genero: "Masculino",
  });

  // Estado do Modal de Exclusão de Usuário
  const [usuarioParaExcluir, setUsuarioParaExcluir] = useState(null);
  const [excluindoUsuario, setExcluindoUsuario] = useState(false);

  // Estados dos 4 Relatórios
  const [resumo, setResumo] = useState(null);
  const [relMediaJogos, setRelMediaJogos] = useState([]);
  const [relGeneros, setRelGeneros] = useState([]);
  const [relAnonimato, setRelAnonimato] = useState([]);
  const [relPendentes, setRelPendentes] = useState([]);

  function avisar(texto, tipo = "success") {
    setFeedback({ tipo, texto });
  }

  async function carregarDadosBase(emailAtual = usuarioAtivo) {
    setCarregando(true);
    try {
      const [listaUsers, listaJogos, listaAvals] = await Promise.all([
        api.listarUsuarios(),
        api.listarJogosConhecidos(),
        api.listarAvaliacoes(emailAtual),
      ]);
      const usersSeguros = listaUsers || [];
      setUsuarios(usersSeguros);
      setJogosConhecidos(listaJogos || []);
      setAvaliacoes(listaAvals || []);

      const usuarioAindaExiste = usersSeguros.some((u) => u.email === emailAtual);
      const emailEfetivo = usuarioAindaExiste
        ? emailAtual
        : usersSeguros.length > 0
        ? usersSeguros[0].email
        : "";

      if (emailEfetivo !== emailAtual) {
        setUsuarioAtivo(emailEfetivo);
        if (emailEfetivo) {
          const avalsComUser = await api.listarAvaliacoes(emailEfetivo);
          setAvaliacoes(avalsComUser || []);
        }
      }

      if (emailEfetivo) {
        const jogs = await api.listarJogatinasUsuario(emailEfetivo);
        setMinhasJogatinas(jogs || []);
      } else {
        setMinhasJogatinas([]);
      }
    } catch (err) {
      avisar(err.message, "error");
    } finally {
      setCarregando(false);
    }
  }

  async function carregarRelatorios() {
    try {
      const [res, r1, r2, r3, r4] = await Promise.all([
        api.obterResumo(),
        api.relatorioMediaJogos(),
        api.relatorioGeneros(),
        api.relatorioAnonimato(),
        api.relatorioPendentes(),
      ]);
      setResumo(res);
      setRelMediaJogos(r1 || []);
      setRelGeneros(r2 || []);
      setRelAnonimato(r3 || []);
      setRelPendentes(r4 || []);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  useEffect(() => {
    carregarDadosBase();
  }, []);

  useEffect(() => {
    if (abaAtiva === "relatorios") {
      carregarRelatorios();
    }
  }, [abaAtiva]);

  async function handleTrocarUsuario(novoEmail) {
    setUsuarioAtivo(novoEmail);
    setAvaliacaoRespondendo(null);
    await carregarDadosBase(novoEmail);
  }

  const avaliacoesFiltradas = useMemo(() => {
    if (jogoSelecionado === "TODOS") return avaliacoes;
    return avaliacoes.filter(
      (a) => a.jogoAvaliado.toLowerCase() === jogoSelecionado.toLowerCase()
    );
  }, [avaliacoes, jogoSelecionado]);

  // Injeta a cor diretamente nos dados do gráfico de pizza (substitui o componente Cell depreciado)
  const relGenerosComCor = useMemo(
    () =>
      relGeneros.map((g, idx) => ({
        ...g,
        fill: PIE_COLORS[idx % PIE_COLORS.length],
      })),
    [relGeneros]
  );

  const pendentesPorJogoChart = useMemo(() => {
    const mapa = {};
    relPendentes.forEach((p) => {
      const chave = `#${p.codigoAvaliacao} ${p.jogoAvaliado}`;
      mapa[chave] = (mapa[chave] || 0) + 1;
    });
    return Object.entries(mapa).map(([avaliacao, pendentes]) => ({
      avaliacao,
      pendentes,
    }));
  }, [relPendentes]);

  // Ações de Avaliação e Resposta
  function abrirFormularioResposta(av) {
    setAvaliacaoRespondendo(av);
    setAvaliacaoPublica(null);
    setAvaliacaoConvocando(null);
    const esc = {};
    const liv = {};
    (av.questoes || []).forEach((q) => {
      if (q.tipo === "escala") esc[q.enunciado] = 5;
      else liv[q.enunciado] = "";
    });
    setNotasEscala(esc);
    setTextosLivre(liv);
    setAnonimatoResp(Boolean(av.usuarioAnonimato));
  }

  async function handleEnviarRespostas(e) {
    e.preventDefault();
    if (!avaliacaoRespondendo) return;
    try {
      const respostasEscala = Object.entries(notasEscala).map(
        ([enunciadoQuestao, respostaNumero]) => ({
          enunciadoQuestao,
          respostaNumero: Number(respostaNumero),
        })
      );
      const respostasLivre = Object.entries(textosLivre).map(
        ([enunciadoQuestao, respostaTexto]) => ({
          enunciadoQuestao,
          respostaTexto,
        })
      );

      await api.submeterRespostas(avaliacaoRespondendo.codigo, {
        emailAvaliador: usuarioAtivo,
        anonimato: anonimatoResp,
        respostasEscala,
        respostasLivre,
      });

      avisar("Respostas registradas com sucesso no banco de dados!");
      setAvaliacaoRespondendo(null);
      await carregarDadosBase(usuarioAtivo);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  async function abrirRespostasPublicas(av) {
    setAvaliacaoPublica(av);
    setAvaliacaoRespondendo(null);
    setAvaliacaoConvocando(null);
    try {
      const lista = await api.listarRespostasPublicas(av.codigo);
      setRespostasPublicas(lista || []);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  async function abrirPainelConvocacao(av) {
    setAvaliacaoConvocando(av);
    setAvaliacaoRespondendo(null);
    setAvaliacaoPublica(null);
    try {
      const lista = await api.listarJogadoresDoJogo(av.codigo);
      setElegiveisJogo(lista || []);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  async function handleSincronizarConvocados(codigo) {
    try {
      await api.sincronizarElegiveis(codigo);
      avisar("Jogadores elegíveis convocados com sucesso!");
      const lista = await api.listarJogadoresDoJogo(codigo);
      setElegiveisJogo(lista || []);
      await carregarDadosBase(usuarioAtivo);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  async function handleRegistrarJogatina(e) {
    e.preventDefault();
    try {
      await api.registrarJogatina({
        emailUsuario: usuarioAtivo,
        jogo: novoJogoJogatina,
        dataJogatina: novaDataJogatina,
      });
      avisar(`Jogatina de "${novoJogoJogatina}" registrada com sucesso!`);
      setNovoJogoJogatina("");
      await carregarDadosBase(usuarioAtivo);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  async function handleCadastrarUsuario(e) {
    e.preventDefault();
    try {
      await api.cadastrarUsuario({
        ...formUsuario,
        idade: Number(formUsuario.idade),
      });
      avisar("Novo jogador cadastrado com sucesso!");
      setFormUsuario({ email: "", nome: "", idade: 20, genero: "Masculino" });
      await carregarDadosBase(usuarioAtivo);
    } catch (err) {
      avisar(err.message, "error");
    }
  }

  async function handleConfirmarExclusaoUsuario() {
    if (!usuarioParaExcluir) return;
    setExcluindoUsuario(true);
    try {
      await api.excluirUsuario(usuarioParaExcluir.email);
      avisar(`Jogador "${usuarioParaExcluir.nome}" excluído com sucesso!`);
      const emailExcluido = usuarioParaExcluir.email;
      setUsuarioParaExcluir(null);
      await carregarDadosBase(emailExcluido === usuarioAtivo ? "" : usuarioAtivo);
    } catch (err) {
      avisar(err.message, "error");
    } finally {
      setExcluindoUsuario(false);
    }
  }

  return (
    <div>
      {/* BARRA SUPERIOR LARGA */}
      <header className="top-arcade-banner">
        <div className="banner-title-group">
          <h1 className="banner-title">AVALIAÇÃO DE JOGOS</h1>
          <span className="kanji-3d" title="電子遊戯 (Jogos Eletrônicos)">
            電子遊戯
          </span>
        </div>

        <div className="player-hud-box">
          <span className="player-hud-label">LISTA DE JOGADORES</span>
          <select
            className="select-arcade"
            value={usuarioAtivo}
            onChange={(e) => handleTrocarUsuario(e.target.value)}
          >
            {usuarios.map((u) => (
              <option key={u.email} value={u.email}>
                {u.nome} ({u.email})
              </option>
            ))}
          </select>
        </div>
      </header>

      <div className="arcade-shell">
        {/* BARRA LATERAL VERTICAL */}
        <aside className="vertical-game-rail">
          <button
            className={`rail-icon-btn ${abaAtiva === "catalogo" && jogoSelecionado === "TODOS" ? "active" : ""}`}
            onClick={() => {
              setAbaAtiva("catalogo");
              setJogoSelecionado("TODOS");
            }}
            title="Catálogo Geral de Avaliações"
          >
            <RetroPcIcon size={26} />
            <span className="rail-btn-caption">TODOS</span>
          </button>

          <button
            className={`rail-icon-btn ${abaAtiva === "jogatina" ? "active" : ""}`}
            onClick={() => setAbaAtiva("jogatina")}
            title="Minha Jogatina"
          >
            <Ps1ControllerIcon size={28} />
            <span className="rail-btn-caption">JOGATINA</span>
          </button>

          <button
            className={`rail-icon-btn ${abaAtiva === "relatorios" ? "active" : ""}`}
            onClick={() => setAbaAtiva("relatorios")}
            title="Relatórios e Gráficos"
          >
            <TrophyIcon size={26} />
            <span className="rail-btn-caption">RELATÓRIOS</span>
          </button>

          <button
            className={`rail-icon-btn ${abaAtiva === "usuarios" ? "active" : ""}`}
            onClick={() => setAbaAtiva("usuarios")}
            title="Jogadores Cadastrados"
          >
            <JoystickIcon size={26} />
            <span className="rail-btn-caption">JOGADORES</span>
          </button>

          <div className="rail-divider" />
          <span className="rail-section-tag">JOGOS</span>

          {jogosConhecidos.map((jogo) => (
            <button
              key={jogo}
              className={`rail-icon-btn ${
                abaAtiva === "catalogo" && jogoSelecionado === jogo ? "active" : ""
              }`}
              onClick={() => {
                setAbaAtiva("catalogo");
                setJogoSelecionado(jogo);
              }}
              title={`Catálogo: ${jogo}`}
            >
              <GameCoverIcon jogo={jogo} size={32} />
              <span className="rail-btn-caption">{jogo}</span>
            </button>
          ))}
        </aside>

        {/* CONTEÚDO PRINCIPAL */}
        <main className="arcade-main">
          {feedback.texto && (
            <div className={`alert-arcade ${feedback.tipo === "success" ? "success" : ""}`}>
              <span>{feedback.texto}</span>
              <button
                onClick={() => setFeedback({ tipo: "", texto: "" })}
                style={{
                  float: "right",
                  background: "none",
                  border: "none",
                  color: "inherit",
                  cursor: "pointer",
                  fontWeight: "bold",
                }}
                title="Fechar aviso"
              >
                [X]
              </button>
            </div>
          )}

          {carregando && (
            <p style={{ color: "var(--sand-pastel)", marginBottom: 12 }}>
              Carregando dados do banco...
            </p>
          )}

          {/* ================= ABA 1: CATÁLOGO DE JOGOS & AVALIAÇÕES ================= */}
          {abaAtiva === "catalogo" && (
            <div>
              <div className="hud-panel">
                <div className="hud-panel-header gold">
                  <span>
                    CATÁLOGO DE JOGOS:{" "}
                    {jogoSelecionado === "TODOS"
                      ? "TODOS OS TÍTULOS"
                      : jogoSelecionado.toUpperCase()}
                  </span>
                  <span>{avaliacoesFiltradas.length} AVALIAÇÃO(ÕES)</span>
                </div>
                <div
                  className="hud-panel-body"
                  style={{ display: "flex", alignItems: "center", gap: 16 }}
                >
                  {jogoSelecionado !== "TODOS" && (
                    <GameCoverIcon jogo={jogoSelecionado} size={64} />
                  )}
                  <div>
                    <p style={{ color: "var(--sand-pastel)", marginBottom: 4 }}>
                      Regra da avaliação: somente quem jogou o jogo na data, ou posteriormente, da criação da avaliação pode responder.
                    </p>
                  </div>
                </div>
              </div>

              {/* FORMULÁRIO DE RESPOSTA */}
              {avaliacaoRespondendo && (
                <div className="hud-panel">
                  <div className="hud-panel-header pink">
                    <span>
                      RESPONDENDO #{avaliacaoRespondendo.codigo} —{" "}
                      {avaliacaoRespondendo.jogoAvaliado}
                    </span>
                    <button
                      className="btn-arcade btn-ghost"
                      onClick={() => setAvaliacaoRespondendo(null)}
                    >
                      FECHAR
                    </button>
                  </div>
                  <form className="hud-panel-body" onSubmit={handleEnviarRespostas}>
                    {(avaliacaoRespondendo.questoes || []).map((q, idx) => (
                      <div key={q.enunciado} style={{ marginBottom: 14 }}>
                        <label
                          style={{
                            display: "block",
                            marginBottom: 6,
                            color: "var(--sand-pastel)",
                          }}
                        >
                          {idx + 1}. {q.enunciado} ({q.tipo.toUpperCase()})
                        </label>
                        {q.tipo === "escala" ? (
                          <select
                            className="select-arcade"
                            value={notasEscala[q.enunciado] || 5}
                            onChange={(e) =>
                              setNotasEscala({
                                ...notasEscala,
                                [q.enunciado]: e.target.value,
                              })
                            }
                          >
                            {[1, 2, 3, 4, 5].map((n) => (
                              <option key={n} value={n}>
                                Nota {n}
                              </option>
                            ))}
                          </select>
                        ) : (
                          <textarea
                            className="textarea-arcade"
                            rows={2}
                            maxLength={350}
                            spellCheck={false}
                            required
                            onInvalid={(e) =>
                              aplicarMensagemValidacaoPt(e, {
                                obrigatorio:
                                  "Por favor, escreva sua resposta antes de enviar.",
                              })
                            }
                            onInput={limparMensagemValidacao}
                            placeholder="Digite sua resposta (máx. 350 caracteres)..."
                            value={textosLivre[q.enunciado] || ""}
                            onChange={(e) =>
                              setTextosLivre({
                                ...textosLivre,
                                [q.enunciado]: e.target.value,
                              })
                            }
                          />
                        )}
                      </div>
                    ))}

                    <label
                      style={{
                        display: "flex",
                        alignItems: "center",
                        gap: 8,
                        marginBottom: 14,
                      }}
                    >
                      <input
                        type="checkbox"
                        checked={anonimatoResp}
                        onChange={(e) => setAnonimatoResp(e.target.checked)}
                      />
                      <span>
                        Enviar resposta de forma anônima
                      </span>
                    </label>

                    <button type="submit" className="btn-arcade btn-mint">
                      ENVIAR RESPOSTAS
                    </button>
                  </form>
                </div>
              )}

              {/* PAINEL INLINE DE RESPOSTAS PÚBLICAS */}
              {avaliacaoPublica && (
                <div className="hud-panel">
                  <div className="hud-panel-header">
                    <span>
                      RESPOSTAS PÚBLICAS — {avaliacaoPublica.jogoAvaliado}
                    </span>
                    <button
                      className="btn-arcade btn-ghost"
                      onClick={() => setAvaliacaoPublica(null)}
                    >
                      FECHAR
                    </button>
                  </div>
                  <div className="hud-panel-body">
                    {respostasPublicas.length === 0 ? (
                      <p>Nenhuma resposta enviada ainda.</p>
                    ) : (
                      respostasPublicas.map((resp, idx) => (
                        <div
                          key={idx}
                          style={{
                            border: "1px solid var(--border-soft)",
                            padding: 12,
                            borderRadius: 8,
                            marginBottom: 10,
                          }}
                        >
                          <div
                            style={{
                              display: "flex",
                              justifyContent: "space-between",
                              marginBottom: 8,
                            }}
                          >
                            <strong
                              style={{
                                color: resp.anonimato
                                  ? "var(--coral-pastel)"
                                  : "var(--teal-pastel)",
                              }}
                            >
                              {resp.autorExibicao}
                            </strong>
                            <span style={{ color: "var(--sand-pastel)" }}>
                              Média: {resp.mediaAvaliador ?? "-"}
                            </span>
                          </div>
                          {resp.itens.map((it) => (
                            <p
                              key={it.enunciadoQuestao}
                              style={{ fontSize: "0.82rem", marginBottom: 4 }}
                            >
                              <strong>{it.enunciadoQuestao}:</strong>{" "}
                              {it.tipo === "escala"
                                ? `Nota ${it.respostaNumero}/5`
                                : it.respostaTexto}
                            </p>
                          ))}
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}

              {/* PAINEL INLINE DE CONVOCAÇÃO */}
              {avaliacaoConvocando && (
                <div className="hud-panel">
                  <div className="hud-panel-header gold">
                    <span>
                      JOGADORES ELEGÍVEIS — {avaliacaoConvocando.jogoAvaliado}
                    </span>
                    <div style={{ display: "flex", gap: 8 }}>
                      <button
                        className="btn-arcade btn-mint"
                        onClick={() =>
                          handleSincronizarConvocados(avaliacaoConvocando.codigo)
                        }
                      >
                        CONVOCAR TODOS ELEGÍVEIS
                      </button>
                      <button
                        className="btn-arcade btn-ghost"
                        onClick={() => setAvaliacaoConvocando(null)}
                      >
                        FECHAR
                      </button>
                    </div>
                  </div>
                  <div className="hud-panel-body">
                    <table className="table-arcade">
                      <thead>
                        <tr>
                          <th>Jogador</th>
                          <th>Data Jogada</th>
                          <th>Convocado</th>
                          <th>Respondeu</th>
                        </tr>
                      </thead>
                      <tbody>
                        {elegiveisJogo.map((ej) => (
                          <tr key={ej.emailAvaliador}>
                            <td>
                              {ej.nomeAvaliador} ({ej.emailAvaliador})
                            </td>
                            <td>{ej.dataJogatina}</td>
                            <td>{ej.requisitado ? "Sim" : "Não"}</td>
                            <td>{ej.jaRespondeu ? "Sim" : "Pendente"}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* CARDS DAS AVALIAÇÕES */}
              <div className="grid-cards">
                {avaliacoesFiltradas.map((av) => (
                  <div key={av.codigo} className="hud-panel">
                    <div className="hud-panel-header card-game-header">
                      <span>
                        #{av.codigo} {av.jogoAvaliado}
                      </span>
                      <span>{av.dataAvaliacao}</span>
                    </div>
                    <div className="hud-panel-body">
                      <div style={{ display: "flex", gap: 12, marginBottom: 12 }}>
                        <GameCoverIcon jogo={av.jogoAvaliado} size={52} />
                        <div>
                          <p style={{ fontSize: "0.85rem", marginBottom: 6 }}>
                            {av.descricao}
                          </p>
                          <span
                            style={{
                              color: "var(--sand-pastel)",
                              fontWeight: 700,
                            }}
                          >
                            Média: {av.mediaNotas ?? "Sem notas"} | Convocados:{" "}
                            {av.totalRequisitados} | Respondidos:{" "}
                            {av.totalAvaliadores}
                          </span>
                        </div>
                      </div>

                      <div
                        style={{
                          display: "flex",
                          gap: 8,
                          flexWrap: "wrap",
                          marginBottom: 12,
                        }}
                      >
                        {av.usuarioJogou ? (
                          <span className="badge-hud badge-ok">
                            ELEGÍVEL (JOGOU NA DATA)
                          </span>
                        ) : (
                          <span className="badge-hud badge-no">
                            INELEGÍVEL PARA ESTA DATA
                          </span>
                        )}
                        {av.usuarioJaRespondeu && (
                          <span className="badge-hud badge-warn">
                            JÁ RESPONDIDO
                          </span>
                        )}
                      </div>

                      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
                        <button
                          className="btn-arcade btn-pink"
                          disabled={!av.usuarioJogou}
                          style={{ opacity: av.usuarioJogou ? 1 : 0.45 }}
                          onClick={() => abrirFormularioResposta(av)}
                        >
                          {av.usuarioJaRespondeu
                            ? "EDITAR RESPOSTA"
                            : "RESPONDER"}
                        </button>
                        <button
                          className="btn-arcade btn-ghost"
                          onClick={() => abrirRespostasPublicas(av)}
                        >
                          VER RESPOSTAS
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* ================= ABA 2: MINHA JOGATINA ================= */}
          {abaAtiva === "jogatina" && (
            <div className="hud-panel">
              <div className="hud-panel-header pink">
                <span>MINHA JOGATINA — HISTÓRICO DO JOGADOR ATIVO</span>
                <Ps1ControllerIcon size={22} />
              </div>
              <div className="hud-panel-body">
                <form
                  onSubmit={handleRegistrarJogatina}
                  style={{
                    display: "grid",
                    gridTemplateColumns: "2fr 1fr auto",
                    gap: 12,
                    marginBottom: 20,
                  }}
                >
                  <select
                    className="select-arcade"
                    required
                    onInvalid={(e) =>
                      aplicarMensagemValidacaoPt(e, {
                        obrigatorio: "Por favor, selecione um jogo da lista.",
                      })
                    }
                    onInput={limparMensagemValidacao}
                    value={novoJogoJogatina}
                    onChange={(e) => setNovoJogoJogatina(e.target.value)}
                  >
                    <option value="">Selecione um jogo...</option>
                    {jogosConhecidos.map((jogo) => (
                      <option key={jogo} value={jogo}>
                        {jogo}
                      </option>
                    ))}
                  </select>
                  <input
                    type="date"
                    className="input-arcade"
                    required
                    onInvalid={(e) =>
                      aplicarMensagemValidacaoPt(e, {
                        obrigatorio: "Por favor, selecione a data em que jogou.",
                      })
                    }
                    onInput={limparMensagemValidacao}
                    value={novaDataJogatina}
                    onChange={(e) => setNovaDataJogatina(e.target.value)}
                  />
                  <button type="submit" className="btn-arcade btn-mint">
                    SALVAR JOGATINA
                  </button>
                </form>

                <table className="table-arcade">
                  <thead>
                    <tr>
                      <th>Jogo</th>
                      <th>Data Jogada</th>
                    </tr>
                  </thead>
                  <tbody>
                    {minhasJogatinas.map((j) => (
                      <tr key={`${j.emailUsuario}-${j.jogo}`}>
                        <td>{j.jogo}</td>
                        <td>{j.dataJogatina}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* ================= ABA 3: JOGADORES ================= */}
          {abaAtiva === "usuarios" && (
            <div
              style={{
                display: "grid",
                gridTemplateColumns: "1fr 1.7fr",
                gap: 20,
              }}
            >
              <div className="hud-panel">
                <div className="hud-panel-header">
                  <span>NOVO JOGADOR</span>
                </div>
                <form className="hud-panel-body" onSubmit={handleCadastrarUsuario}>
                  <div style={{ marginBottom: 10 }}>
                    <label>E-mail</label>
                    <input
                      type="email"
                      className="input-arcade"
                      required
                      onInvalid={(e) =>
                        aplicarMensagemValidacaoPt(e, {
                          obrigatorio: "Por favor, informe o e-mail do jogador.",
                        })
                      }
                      onInput={limparMensagemValidacao}
                      value={formUsuario.email}
                      onChange={(e) =>
                        setFormUsuario({ ...formUsuario, email: e.target.value })
                      }
                    />
                  </div>
                  <div style={{ marginBottom: 10 }}>
                    <label>Nome</label>
                    <input
                      className="input-arcade"
                      required
                      onInvalid={(e) =>
                        aplicarMensagemValidacaoPt(e, {
                          obrigatorio: "Por favor, informe o nome do jogador.",
                        })
                      }
                      onInput={limparMensagemValidacao}
                      value={formUsuario.nome}
                      onChange={(e) =>
                        setFormUsuario({ ...formUsuario, nome: e.target.value })
                      }
                    />
                  </div>
                  <div style={{ marginBottom: 10 }}>
                    <label>Idade</label>
                    <input
                      type="number"
                      min={12}
                      max={100}
                      className="input-arcade"
                      required
                      onInvalid={(e) =>
                        aplicarMensagemValidacaoPt(e, {
                          obrigatorio: "Por favor, informe a idade.",
                          minimo: "A idade deve ser maior ou igual a 12.",
                          maximo: "A idade deve ser menor ou igual a 100.",
                        })
                      }
                      onInput={limparMensagemValidacao}
                      value={formUsuario.idade}
                      onChange={(e) =>
                        setFormUsuario({ ...formUsuario, idade: e.target.value })
                      }
                    />
                  </div>
                  <div style={{ marginBottom: 14 }}>
                    <label>Gênero</label>
                    <select
                      className="select-arcade"
                      value={formUsuario.genero}
                      onChange={(e) =>
                        setFormUsuario({ ...formUsuario, genero: e.target.value })
                      }
                    >
                      <option value="Masculino">Masculino</option>
                      <option value="Feminino">Feminino</option>
                      <option value="Não-binário">Não-binário</option>
                      <option value="Outro">Outro</option>
                    </select>
                  </div>
                  <button type="submit" className="btn-arcade btn-mint">
                    CADASTRAR JOGADOR
                  </button>
                </form>
              </div>

              <div className="hud-panel">
                <div className="hud-panel-header gold">
                  <span>JOGADORES CADASTRADOS ({usuarios.length})</span>
                </div>
                <div className="hud-panel-body">
                  <table className="table-arcade">
                    <thead>
                      <tr>
                        <th>Nome</th>
                        <th>E-mail</th>
                        <th>Idade</th>
                        <th>Gênero</th>
                        <th style={{ textAlign: "center" }}>Ações</th>
                      </tr>
                    </thead>
                    <tbody>
                      {usuarios.map((u) => (
                        <tr key={u.email}>
                          <td>{u.nome}</td>
                          <td>{u.email}</td>
                          <td>{u.idade}</td>
                          <td>{u.genero}</td>
                          <td style={{ textAlign: "center" }}>
                            <button
                              type="button"
                              className="btn-arcade btn-danger"
                              onClick={() => setUsuarioParaExcluir(u)}
                              title={`Excluir ${u.nome}`}
                            >
                              EXCLUIR
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {/* ================= ABA 4: OS 4 RELATÓRIOS COM GRÁFICOS E TABELAS ================= */}
          {abaAtiva === "relatorios" && (
            <div>
              {resumo && (
                <div className="hud-panel">
                  <div className="hud-panel-header gold">
                    <span>RESUMO GERAL DO SISTEMA</span>
                  </div>
                  <div
                    className="hud-panel-body"
                    style={{
                      display: "flex",
                      justifyContent: "space-around",
                      flexWrap: "wrap",
                      gap: 12,
                    }}
                  >
                    <div>
                      USUÁRIOS:{" "}
                      <strong style={{ color: "var(--teal-pastel)" }}>
                        {resumo.totalUsuarios}
                      </strong>
                    </div>
                    <div>
                      JOGATINAS:{" "}
                      <strong style={{ color: "var(--coral-pastel)" }}>
                        {resumo.totalJogatinas}
                      </strong>
                    </div>
                    <div>
                      AVALIAÇÕES:{" "}
                      <strong style={{ color: "var(--sand-pastel)" }}>
                        {resumo.totalAvaliacoes}
                      </strong>
                    </div>
                    <div>
                      RESPOSTAS ESCALA:{" "}
                      <strong style={{ color: "var(--teal-pastel)" }}>
                        {resumo.totalRespostasEscala}
                      </strong>
                    </div>
                    <div>
                      RESPOSTAS LIVRES:{" "}
                      <strong style={{ color: "var(--coral-pastel)" }}>
                        {resumo.totalRespostasLivre}
                      </strong>
                    </div>
                  </div>
                </div>
              )}

              {/* RELATÓRIO 1: MÉDIA DE CADA JOGO VS DEMAIS JOGOS */}
              <div className="hud-panel">
                <div className="hud-panel-header">
                  <span>RELATÓRIO 1 — MÉDIA POR AVALIAÇÃO VS. DEMAIS JOGOS</span>
                </div>
                <div className="hud-panel-body">
                  <div style={{ width: "100%", height: 280, marginBottom: 16 }}>
                    <ResponsiveContainer>
                      <BarChart data={relMediaJogos}>
                        <CartesianGrid
                          strokeDasharray="3 3"
                          stroke="rgba(193, 171, 133, 0.16)"
                        />
                        <XAxis dataKey="jogoAvaliado" stroke="#efeae1" />
                        <YAxis domain={[0, 5]} stroke="#efeae1" />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: "rgba(25, 27, 28, 0.92)",
                            borderColor: "#c1ab85",
                            color: "#efeae1",
                          }}
                        />
                        <Legend />
                        <Bar
                          dataKey="mediaAvaliacao"
                          name="Média do Jogo"
                          fill="#d97870"
                        />
                        <Bar
                          dataKey="mediaDemaisJogos"
                          name="Média dos Demais"
                          fill="#7aa3a3"
                        />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                  <table className="table-arcade">
                    <thead>
                      <tr>
                        <th>Posição</th>
                        <th>Jogo</th>
                        <th>Data</th>
                        <th>Média Jogo</th>
                        <th>Média Demais</th>
                        <th>Diferença</th>
                      </tr>
                    </thead>
                    <tbody>
                      {relMediaJogos.map((r) => (
                        <tr key={r.codigoAvaliacao}>
                          <td>#{r.posicaoRanking}</td>
                          <td>{r.jogoAvaliado}</td>
                          <td>{r.dataAvaliacao}</td>
                          <td>{r.mediaAvaliacao}</td>
                          <td>{r.mediaDemaisJogos}</td>
                          <td>{r.diferencaDemais}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* RELATÓRIO 2: DISTRIBUIÇÃO DE GÊNEROS (SEM O COMPONENTE CELL) */}
              <div className="hud-panel">
                <div className="hud-panel-header pink">
                  <span>RELATÓRIO 2 — DISTRIBUIÇÃO DE GÊNEROS DOS USUÁRIOS</span>
                </div>
                <div
                  className="hud-panel-body"
                  style={{
                    display: "grid",
                    gridTemplateColumns: "1fr 1fr",
                    gap: 20,
                  }}
                >
                  <div style={{ width: "100%", height: 260 }}>
                    <ResponsiveContainer>
                      <PieChart>
                        <Pie
                          data={relGenerosComCor}
                          dataKey="totalUsuarios"
                          nameKey="genero"
                          cx="50%"
                          cy="50%"
                          outerRadius={90}
                          label
                        />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: "rgba(25, 27, 28, 0.92)",
                            borderColor: "#c1ab85",
                            color: "#efeae1",
                          }}
                        />
                        <Legend />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                  <table className="table-arcade">
                    <thead>
                      <tr>
                        <th>Gênero</th>
                        <th>Usuários</th>
                        <th>Convocados</th>
                        <th>%</th>
                      </tr>
                    </thead>
                    <tbody>
                      {relGeneros.map((g) => (
                        <tr key={g.genero}>
                          <td>{g.genero}</td>
                          <td>{g.totalUsuarios}</td>
                          <td>{g.usuariosConvocados}</td>
                          <td>{g.percentualUsuarios}%</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* RELATÓRIO 3: ANONIMATO VS IDENTIFICADOS */}
              <div className="hud-panel">
                <div className="hud-panel-header gold">
                  <span>
                    RELATÓRIO 3 — ANÔNIMOS VS. IDENTIFICADOS POR AVALIAÇÃO
                  </span>
                </div>
                <div className="hud-panel-body">
                  <div style={{ width: "100%", height: 260, marginBottom: 16 }}>
                    <ResponsiveContainer>
                      <BarChart data={relAnonimato}>
                        <CartesianGrid
                          strokeDasharray="3 3"
                          stroke="rgba(193, 171, 133, 0.16)"
                        />
                        <XAxis dataKey="jogoAvaliado" stroke="#efeae1" />
                        <YAxis stroke="#efeae1" />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: "rgba(25, 27, 28, 0.92)",
                            borderColor: "#c1ab85",
                            color: "#efeae1",
                          }}
                        />
                        <Legend />
                        <Bar
                          dataKey="qtdAnonimos"
                          name="Anônimos"
                          fill="#d97870"
                        />
                        <Bar
                          dataKey="qtdIdentificados"
                          name="Identificados"
                          fill="#dfd0b4"
                        />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                  <table className="table-arcade">
                    <thead>
                      <tr>
                        <th>Avaliação</th>
                        <th>Total</th>
                        <th>Anônimos</th>
                        <th>Identificados</th>
                        <th>% Anonimato</th>
                      </tr>
                    </thead>
                    <tbody>
                      {relAnonimato.map((a) => (
                        <tr key={a.codigoAvaliacao}>
                          <td>
                            #{a.codigoAvaliacao} {a.jogoAvaliado}
                          </td>
                          <td>{a.totalParticipantes}</td>
                          <td>{a.qtdAnonimos}</td>
                          <td>{a.qtdIdentificados}</td>
                          <td>{a.percentualAnonimato}%</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* RELATÓRIO 4: QUEM AINDA NÃO RESPONDEU */}
              <div className="hud-panel">
                <div className="hud-panel-header">
                  <span>
                    RELATÓRIO 4 — CONVOCADOS PENDENTES POR AVALIAÇÃO
                  </span>
                </div>
                <div className="hud-panel-body">
                  <div style={{ width: "100%", height: 240, marginBottom: 16 }}>
                    <ResponsiveContainer>
                      <BarChart data={pendentesPorJogoChart}>
                        <CartesianGrid
                          strokeDasharray="3 3"
                          stroke="rgba(193, 171, 133, 0.16)"
                        />
                        <XAxis dataKey="avaliacao" stroke="#efeae1" />
                        <YAxis allowDecimals={false} stroke="#efeae1" />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: "rgba(25, 27, 28, 0.92)",
                            borderColor: "#c1ab85",
                            color: "#efeae1",
                          }}
                        />
                        <Bar
                          dataKey="pendentes"
                          name="Pendentes"
                          fill="#7aa3a3"
                        />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                  <table className="table-arcade">
                    <thead>
                      <tr>
                        <th>Avaliação</th>
                        <th>Jogador Pendente</th>
                        <th>E-mail</th>
                        <th>Data Jogada</th>
                      </tr>
                    </thead>
                    <tbody>
                      {relPendentes.map((p) => (
                        <tr key={`${p.codigoAvaliacao}-${p.emailUsuario}`}>
                          <td>
                            #{p.codigoAvaliacao} {p.jogoAvaliado}
                          </td>
                          <td>{p.nomeUsuario}</td>
                          <td>{p.emailUsuario}</td>
                          <td>{p.dataJogada ?? "Sem registro"}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* ================= MODAL DE CONFIRMAÇÃO DE EXCLUSÃO ================= */}
      {usuarioParaExcluir && (
        <div
          className="modal-backdrop"
          onClick={() => !excluindoUsuario && setUsuarioParaExcluir(null)}
        >
          <div
            className="modal-card"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="hud-panel-header pink">
              <span>CONFIRMAR EXCLUSÃO DE JOGADOR</span>
            </div>
            <div className="hud-panel-body">
              <p style={{ marginBottom: 10, lineHeight: 1.5 }}>
                Tem certeza que deseja excluir o jogador{" "}
                <strong style={{ color: "var(--sand-pastel)" }}>
                  {usuarioParaExcluir.nome}
                </strong>{" "}
                (<code>{usuarioParaExcluir.email}</code>)?
              </p>
              <p
                style={{
                  fontSize: "0.8rem",
                  color: "var(--coral-pastel)",
                  marginBottom: 18,
                  lineHeight: 1.45,
                }}
              >
                Esta ação não pode ser desfeita e removerá também todas as jogatinas, convocações e respostas vinculadas a este jogador.
              </p>
              <div style={{ display: "flex", justifyContent: "flex-end", gap: 10 }}>
                <button
                  type="button"
                  className="btn-arcade btn-ghost"
                  disabled={excluindoUsuario}
                  onClick={() => setUsuarioParaExcluir(null)}
                >
                  CANCELAR
                </button>
                <button
                  type="button"
                  className="btn-arcade btn-danger"
                  style={{ padding: "9px 14px", fontSize: "0.76rem" }}
                  disabled={excluindoUsuario}
                  onClick={handleConfirmarExclusaoUsuario}
                >
                  {excluindoUsuario ? "EXCLUINDO..." : "CONFIRMAR EXCLUSÃO"}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}