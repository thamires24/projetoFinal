import api from "./index";

// Fazer entrega
export const fazerEntrega = async (dados) => {
  try {
    const response = await api.post("/entregas", dados);
    return response.data;
  } catch (error) {
    console.error("Erro ao fazer entrega:", error);
    throw error;
  }
};

// Receber entrega
export const receberEntrega = async (entregaId) => {
  try {
    const response = await api.post(`/entregas/${entregaId}/receber`);
    return response.data;
  } catch (error) {
    console.error("Erro ao receber entrega:", error);
    throw error;
  }
};
