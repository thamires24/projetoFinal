import api from "./index";

export const criarProfessor = async ({ nome, email }) => {
  try {
    const response = await api.post("/professores", { nome, email });
    return response.data;
  } catch (error) {
    console.error("Erro ao criar professor:", error);
    throw error;
  }
};
