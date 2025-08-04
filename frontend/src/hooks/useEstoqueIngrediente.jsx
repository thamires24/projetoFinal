import { useState, useEffect } from "react";
import { buscarIngredientes, criarIngrediente } from "../service/ingredientesService.jsx";
import { criarEstoque } from "../service/estoqueService.jsx";

export function useEstoqueIngrediente() {
    const [dados, setDados] = useState([]);
    const [loading, setLoading] = useState(true);
    const [erro, setErro] = useState(null);


    const carregarDados = async () => {
        setLoading(true);
        try {
            const ingredientes = await buscarIngredientes();
            setDados(ingredientes); // Assumindo que o backend já retorna os ingredientes com campos como estoque
        } catch (err) {
            setErro("Erro ao carregar ingredientes.");
        } finally {
            setLoading(false);
        }
    };

    const adicionarIngredienteComEstoque = async ({
        nome,
        unidade,
        estoqueAtual,
        estoqueMinimo,
        estoqueMaximo,
        leadTime,
        pontoPedido
    }) => {
        setErro(null);
        try {
            const novoIngrediente = await criarIngrediente({ nome, unidade });

            await criarEstoque({
                ingredienteId: novoIngrediente.id,
                jogoId: 1, // ajustar conforme necessário
                estoqueAtual: parseFloat(estoqueAtual),
                estoqueMinimo: parseFloat(estoqueMinimo),
                estoqueMax: parseFloat(estoqueMaximo),
                leadTime: parseInt(leadTime),
                pontoPedido: parseFloat(pontoPedido),
            });

            await carregarDados(); // Recarrega ingredientes após criação

            return novoIngrediente;
        } catch (err) {
            setErro("Erro ao adicionar ingrediente.");
            throw err;
        }
    };

    useEffect(() => {
        carregarDados();
    }, []);

    return {
        dados,
        adicionarIngredienteComEstoque,
        loading,
        erro,
        recarregar: carregarDados
    };
}
