const API_BASE_URL =
  import.meta.env.VITE_API_URL || "http://localhost:8080/api";

async function request(endpoint, options = {}) {
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
    ...options,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let data = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }

  if (!response.ok) {
    const mensagemErro =
      data?.erro ||
      data?.message ||
      data?.error ||
      `Erro na requisição (${response.status})`;
    throw new Error(mensagemErro);
  }

  return data;
}

export const api = {
  // ================= USUÁRIOS (UsuarioController) =================
  listarUsuarios: () => request("/usuarios"),

  loginSimples: (email) =>
    request(`/usuarios/login?email=${encodeURIComponent(email)}`),

  cadastrarUsuario: (usuario) =>
    request("/usuarios", {
      method: "POST",
      body: JSON.stringify(usuario),
    }),

  excluirUsuario: (email) =>
    request(`/usuarios/${encodeURIComponent(email)}`, {
      method: "DELETE",
    }),

    
  // ================= JOGATINAS (JogatinaController) =================
  listarJogosConhecidos: () => request("/jogatinas/jogos"),

  listarJogatinasUsuario: (emailUsuario) =>
    request(`/jogatinas?emailUsuario=${encodeURIComponent(emailUsuario)}`),

  registrarJogatina: (jogatina) =>
    request("/jogatinas", {
      method: "POST",
      body: JSON.stringify(jogatina),
    }),


  // ================= AVALIAÇÕES & CONVOCAÇÕES (AvaliacaoController) =================
  listarAvaliacoes: (emailUsuario) => {
    const query = emailUsuario
      ? `?emailUsuario=${encodeURIComponent(emailUsuario)}`
      : "";
    return request(`/avaliacoes${query}`);
  },

  buscarAvaliacao: (codigoAvaliacao, emailUsuario) => {
    const query = emailUsuario
      ? `?emailUsuario=${encodeURIComponent(emailUsuario)}`
      : "";
    return request(`/avaliacoes/${codigoAvaliacao}${query}`);
  },

  listarJogadoresDoJogo: (codigoAvaliacao) =>
    request(`/avaliacoes/${codigoAvaliacao}/jogadores`),

  requisitarAvaliador: (codigoAvaliacao, emailAvaliador, anonimato = false) =>
    request(`/avaliacoes/${codigoAvaliacao}/requisitar`, {
      method: "POST",
      body: JSON.stringify({ emailAvaliador, anonimato }),
    }),

  sincronizarElegiveis: (codigoAvaliacao) =>
    request(`/avaliacoes/${codigoAvaliacao}/sincronizar`, {
      method: "POST",
    }),


  // ================= RESPOSTAS (RespostaController) =================
  submeterRespostas: (codigoAvaliacao, payload) =>
    request(`/avaliacoes/${codigoAvaliacao}/respostas`, {
      method: "POST",
      body: JSON.stringify(payload),
    }),

  buscarMinhasRespostas: (codigoAvaliacao, emailUsuario) =>
    request(
      `/avaliacoes/${codigoAvaliacao}/respostas?emailUsuario=${encodeURIComponent(emailUsuario)}`
    ),

  listarRespostasPublicas: (codigoAvaliacao) =>
    request(`/avaliacoes/${codigoAvaliacao}/respostas/publicas`),


  // ================= RELATÓRIOS (RelatorioController) =================
  obterResumo: () => request("/relatorios/resumo"),

  relatorioMediaJogos: () => request("/relatorios/media-jogos"),

  relatorioGeneros: () => request("/relatorios/generos"),

  relatorioAnonimato: () => request("/relatorios/anonimato"),

  relatorioPendentes: () => request("/relatorios/pendentes"),
};