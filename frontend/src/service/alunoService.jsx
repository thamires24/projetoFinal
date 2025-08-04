import api from "./index";

// Inserir aluno simples
export const inserirAluno = async (nome) => {
  try {
    const response = await api.post("/alunos", { nome });
    return response.data;
  } catch (error) {
    console.error("Erro ao inserir aluno:", error);
    throw error;
  }
};

// Inserir aluno autenticado
export const inserirAlunoCompleto = async ({ nome, codMatricula, email }) => {
  try {
    const response = await api.post("/alunos", { nome, codMatricula, email });
    return response.data;
  } catch (error) {
    console.error("Erro ao inserir aluno autenticado:", error);
    throw error;
  }
};

// Buscar alunos
export const buscarAlunos = async () => {
  try {
    const response = await api.get("/alunos");
    return response.data;
  } catch (error) {
    console.error("Erro ao buscar alunos:", error);
    throw error;
  }
};
