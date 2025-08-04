import api from "./index";

// Resultados por jogo
export const buscarResultadosPorJogo = async (jogoId) => {
  try {
    const response = await api.get(`/resultados/jogo/${jogoId}`);
    return response.data;
  } catch (error) {
    console.error("Erro ao buscar resultados:", error);
    throw error;
  }
};
