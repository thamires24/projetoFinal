import api from "./index";

// Criar uma receita simples
export const criarReceita = async (dados) => {
  try {
    const response = await api.post("/receitas", dados);
    return response.data;
  } catch (error) {
    console.error("Erro ao criar receita:", error);
    throw error;
  }
};

// Buscar receitas
export const buscarReceitas = async () => {
  try {
    const response = await api.get("/receitas");
    return response.data;
  } catch (error) {
    console.error("Erro ao buscar receitas:", error);
    throw error;
  }
};

// Criar receita complexa (com ingredientes e outras receitas)
export const criarReceitaCompleta = async (dados) => {
  try {
    const response = await api.post("/receitas/completo", dados);
    return response.data;
  } catch (error) {
    console.error("Erro ao criar receita completa:", error);
    throw error;
  }
};

// Deletar receita por id
export const deletarReceita = async (id) => {
  try {
    const response = await api.delete(`/receitas/${id}`);
    return response.data;
  } catch (error) {
    console.error("Erro ao deletar receita:", error);
    throw error;
  }
};
