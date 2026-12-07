const BASE_URL = "http://localhost:8080/api";

async function request(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
    ...options,
  });

  if (!response.ok) {
    let mensagem = `Erro HTTP ${response.status}`;
    try {
      const data = await response.json();
      mensagem = data.mensagem || data.message || data.error || mensagem;
    } catch {
      // ignora corpo vazio
    }
    throw new Error(mensagem);
  }

  if (response.status === 204) return null;
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

export const api = {
  // Usuários
  listarUsuarios: () => request("/usuarios"),
  cadastrarUsuario: (usuario) =>
    request("/usuarios", { method: "POST", body: JSON.stringify(usuario) }),

  // Jogatinas
  listarJogatinasUsuario: (emailUsuario) =>
    request(`/jogatinas?emailUsuario=${encodeURIComponent(emailUsuario)}`),
  listarJogosConhecidos: () => request("/jogatinas/jogos"),
  registrarJogatina: (jogatina) =>
    request("/jogatinas", { method: "POST", body: JSON.stringify(jogatina) }),

  // Questões
  listarQuestoes: (tipo = "") =>
    request(`/questoes${tipo ? `?tipo=${encodeURIComponent(tipo)}` : ""}`),
  cadastrarQuestao: (questao) =>
    request("/questoes", { method: "POST", body: JSON.stringify(questao) }),

  // Avaliações & Convocações
  listarAvaliacoes: (email = "") =>
    request(`/avaliacoes${email ? `?email=${encodeURIComponent(email)}` : ""}`),
  criarAvaliacao: (payload) =>
    request("/avaliacoes", { method: "POST", body: JSON.stringify(payload) }),
  listarJogadoresDoJogo: (codigo) =>
    request(`/avaliacoes/${codigo}/requisitados`),
  convocarAvaliador: (codigo, payload) =>
    request(`/avaliacoes/${codigo}/requisitados`, {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  sincronizarElegiveis: (codigo) =>
    request(`/avaliacoes/${codigo}/requisitados/sincronizar`, {
      method: "POST",
    }),

  // Respostas
  submeterRespostas: (codigo, submissao) =>
    request(`/avaliacoes/${codigo}/respostas`, {
      method: "POST",
      body: JSON.stringify(submissao),
    }),
  listarRespostasPublicas: (codigo) =>
    request(`/avaliacoes/${codigo}/respostas/publicas`),

  // Os 4 Relatórios
  obterResumo: () => request("/relatorios/resumo"),
  relatorioMediaJogos: (params = "") =>
    request(`/relatorios/media-jogos${params}`),
  relatorioGeneros: (params = "") => request(`/relatorios/generos${params}`),
  relatorioAnonimato: (params = "") =>
    request(`/relatorios/anonimato${params}`),
  relatorioPendentes: (params = "") =>
    request(`/relatorios/pendentes${params}`),
};