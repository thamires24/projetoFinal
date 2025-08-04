import api from "./index";

// Criar um ingrediente
export const criarIngrediente = async ({ nome, unidade }) => {
  try {
    const response = await api.post("/ingredientes", { nome, unidade });
    return response.data;
  } catch (error) {
    console.error("Erro ao criar ingrediente:", error);
    throw error;
  }
};

// Buscar ingredientes (GET)
export const buscarIngredientes = async () => {
  try {
    const response = await api.get("/ingredientes");
    console.log("Dados brutos recebidos:", response.data);
    return response.data;
  } catch (error) {
    console.error("Erro ao buscar ingredientes:", error);
    throw error;
  }
};

// Criar vários ingredientes
export const criarVariosIngredientes = async (ingredientes) => {
  try {
    const response = await api.post("/ingredientes/varios", ingredientes);
    return response.data;
  } catch (error) {
    console.error("Erro ao criar vários ingredientes:", error);
    throw error;
  }
};
