import { useState } from "react";
import { criarJogo } from "@/service/jogosService.jsx";

export function useConfigurarJogo(onSuccess) {
  const [form, setForm] = useState({
    tempoTotal: "",
    cicloPedido: "",
    numCiclos: "",
    maxProdutos: "",
    minProdutos: "",
    receita: ""
  });

  const [loading, setLoading] = useState(false);
  const [erro, setErro] = useState(null);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setErro(null);

    try {
      const payload = {
        tempoTotal: parseInt(form.tempoTotal),
        numeroCiclos: parseInt(form.numCiclos),
        maximoPizzas: parseInt(form.maxProdutos),
        // campos adicionais associados depois
      };

      const jogoCriado = await criarJogo(payload);
      if (onSuccess) onSuccess(jogoCriado);
    } catch (err) {
      console.error(err);
      setErro("Erro ao configurar o jogo.");
    } finally {
      setLoading(false);
    }
  };

  return {
    form,
    handleChange,
    handleSubmit,
    loading,
    erro
  };
}
