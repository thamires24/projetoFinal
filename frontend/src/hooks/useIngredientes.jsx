import { useEffect, useState } from "react";
import { buscarIngredientes, criarIngrediente } from "../service/ingredientesService.jsx";

export function useIngredientes() {
  const [ingredientes, setIngredientes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [erro, setErro] = useState(null);

  const carregarIngredientes = async () => {
    setLoading(true);
    try {
      const data = await buscarIngredientes();
      setIngredientes(data);
    } catch (err) {
      setErro("Erro ao buscar ingredientes.");
    } finally {
      setLoading(false);
    }
  };

  const adicionarIngrediente = async (novo) => {
    setLoading(true);
    try {
      const criado = await criarIngrediente(novo);
      setIngredientes((prev) => [...prev, criado]);
      return criado;
    } catch (err) {
      setErro("Erro ao adicionar ingrediente.");
      throw err;
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    carregarIngredientes();
  }, []);

  return { ingredientes, adicionarIngrediente, loading, erro, recarregar: carregarIngredientes };
}
