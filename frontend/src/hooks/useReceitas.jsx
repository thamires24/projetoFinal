// src/hooks/useReceitas.js
import { useEffect, useState } from "react";
import {
  buscarReceitas,
  criarReceita,
} from "@/service/receitaService";

export function useReceitas() {
  const [receitas, setReceitas] = useState([]);
  const [loading, setLoading] = useState(true);
  const [erro, setErro] = useState(null);

  const carregarReceitas = async () => {
    try {
      const data = await buscarReceitas();
      setReceitas(data);
    } catch (err) {
      setErro("Erro ao buscar receitas.");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const adicionarReceita = async (receitaPayload) => {
    try {
      const novaReceita = await criarReceita(receitaPayload);
      setReceitas((prev) => [...prev, novaReceita]);
      return novaReceita;
    } catch (err) {
      setErro("Erro ao adicionar receita.");
      throw err;
    }
  };

  useEffect(() => {
    carregarReceitas();
  }, []);

  return { receitas, adicionarReceita, loading, erro };
}
