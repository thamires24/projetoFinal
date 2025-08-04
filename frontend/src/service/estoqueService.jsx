import api from "./index";

// Criar estoque
export const criarEstoque = async ({
  jogoId,
  ingredienteId,
  estoqueAtual,
  estoqueMinimo,
  estoqueMax,
  leadTime,
  pontoPedido,
}) => {
  try {
    const response = await api.post("/estoques", {
      jogoId,
      ingredienteId,
      estoqueAtual,
      estoqueMinimo,
      estoqueMax,
      leadTime,
      pontoPedido,
    });
    return response.data;
  } catch (error) {
    console.error("Erro ao criar estoque:", error);
    throw error;
  }
};

// Buscar estoques por jogo
export const buscarEstoquesPorJogo = async (jogoId) => {
  try {
    const response = await api.get(`/estoques/${jogoId}`);
    return response.data;
  } catch (error) {
    console.error("Erro ao buscar estoque do jogo:", error);
    throw error;
  }
};

// Adicionar estoques baseado na receita
export const adicionarEstoquePorReceita = async (jogoId, receitaId) => {
  try {
    const response = await api.post(`/estoques/jogo/${jogoId}/receita/${receitaId}`);
    return response.data;
  } catch (error) {
    console.error("Erro ao adicionar estoque baseado em receita:", error);
    throw error;
  }
};

// Atualizar ingrediente unicamente (campo específico)
export const atualizarCampoIngrediente = async (jogoId, ingredienteId, campoId, valor) => {
  try {
    const response = await api.patch(`/estoques/jogo/${jogoId}/ingrediente/${ingredienteId}/campo/${campoId}`, {
      valor,
    });
    return response.data;
  } catch (error) {
    console.error("Erro ao atualizar campo do ingrediente:", error);
    throw error;
  }
};
