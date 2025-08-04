import { useState, useEffect } from "react";
import {
  buscarAlunos,
  inserirAlunoCompleto
} from "../service/alunoService.jsx";

export function useAlunos() {
  const [alunos, setAlunos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [erro, setErro] = useState(null);

  const carregarAlunos = async () => {
    setLoading(true);
    try {
      const data = await buscarAlunos();
      setAlunos(data);
    } catch (err) {
      setErro("Erro ao buscar alunos.");
    } finally {
      setLoading(false);
    }
  };

  const adicionarAluno = async (aluno) => {
    try {
      const novo = await inserirAlunoCompleto(aluno);
      setAlunos((prev) => [...prev, novo]);
      return novo;
    } catch (err) {
      setErro("Erro ao adicionar aluno.");
      throw err;
    }
  };

  useEffect(() => {
    carregarAlunos();
  }, []);

  return { alunos, adicionarAluno, loading, erro };
}
