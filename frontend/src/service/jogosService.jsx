import api from "./index";

// Criar novo jogo
export const criarJogo = async ({ tempoTotal, numeroCiclos, maximoPizzas }) => {
  try {
    const response = await api.post("/jogos", {
      tempoTotal,
      numeroCiclos,
      maximoPizzas,
    });
    return response.data;
  } catch (error) {
    console.error("Erro ao criar jogo:", error);
    throw error;
  }
};

// Buscar jogo por id
export const buscarJogoPorId = async (id) => {
  try {
    const response = await api.get(`/jogos/${id}`);
    return response.data;
  } catch (error) {
    console.error("Erro ao buscar jogo:", error);
    throw error;
  }
};

// Iniciar jogo
export const iniciarJogo = async (jogoId, dados) => {
  try {
    const response = await api.post(`/jogos/${jogoId}/iniciar`, dados);
    return response.data;
  } catch (error) {
    console.error("Erro ao iniciar jogo:", error);
    throw error;
  }
};

// Pausar jogo
export const pausarJogo = async (jogoId) => {
  try {
    const response = await api.post(`/jogos/${jogoId}/pausar`);
    return response.data;
  } catch (error) {
    console.error("Erro ao pausar jogo:", error);
    throw error;
  }
};

// Alterar campo específico
export const alterarCampo = async (jogoId, campoId, valor) => {
  try {
    const response = await api.patch(`/jogos/${jogoId}/campo/${campoId}`, {
      valor,
    });
    return response.data;
  } catch (error) {
    console.error("Erro ao alterar campo:", error);
    throw error;
  }
};
