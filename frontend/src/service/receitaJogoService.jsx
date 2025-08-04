import api from "./index";

// Associar receita a jogo
export const associarReceitaAoJogo = async (jogoId, receitaId, dados) => {
  try {
    const response = await api.post(`/jogos-receitas/jogo/${jogoId}/receita/${receitaId}`, dados);
    return response.data;
  } catch (error) {
    console.error("Erro ao associar receita ao jogo:", error);
    throw error;
  }
};
