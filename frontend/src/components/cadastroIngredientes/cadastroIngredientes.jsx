import React, { useState } from 'react';
import styles from './CadastroIngredientes.module.css';
import InputCampo from '../InputCampo/InputCampo';
import { useEstoqueIngrediente } from '../../hooks/useEstoqueIngrediente';

export default function CadastroIngrediente({ isOpen, onClose }) {
  const [formData, setFormData] = useState({
    ingrediente: '',
    unidade: '',
    estoqueAtual: '',
    estoqueMinimo: 10,
    estoqueMaximo: 180,
    leadTime: '',
    pontoDeSeguranca: ''
  });

  const { adicionarIngredienteComEstoque, loading, erro } = useEstoqueIngrediente();
  const [mensagem, setMensagem] = useState('');

  function handleChange(e) {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value
    });
  }

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      await adicionarIngredienteComEstoque({
        nome: formData.ingrediente,
        unidade: formData.unidade,
        estoqueAtual: formData.estoqueAtual,
        estoqueMinimo: formData.estoqueMinimo,
        estoqueMaximo: formData.estoqueMaximo,
        leadTime: formData.leadTime,
        pontoPedido: formData.pontoDeSeguranca,
      });

      setMensagem('Ingrediente cadastrado com sucesso!');
      setTimeout(() => {
        setMensagem('');
        onClose();
      }, 1500);
    } catch (err) {
      console.error(err);
    }
  }

  function handleClose() {
    const confirmar = window.confirm("Deseja realmente fechar? Os dados serão perdidos.");
    if (confirmar) {
      onClose();
      setMensagem('');
    }
  }

  if (!isOpen) return null;

  return (
    <div className={styles.overlay} onClick={handleClose}>
      <div className={styles.modal} onClick={(e) => e.stopPropagation()}>
        <button className={styles.closeBtn} onClick={handleClose}>X</button>
        <h2>Cadastro de Ingrediente</h2>
        <form onSubmit={handleSubmit}>
          <InputCampo label="Ingrediente:" name="ingrediente" placeholder="Nome do ingrediente" value={formData.ingrediente} onChange={handleChange} />
          <InputCampo label="Unidade:" name="unidade" placeholder="Ex: kg, L" value={formData.unidade} onChange={handleChange} />
          <InputCampo label="Estoque Atual:" name="estoqueAtual" type="number" value={formData.estoqueAtual} onChange={handleChange} />
          <InputCampo label="Estoque Mínimo:" name="estoqueMinimo" type="number" value={formData.estoqueMinimo} onChange={handleChange} />
          <InputCampo label="Estoque Máximo:" name="estoqueMaximo" type="number" value={formData.estoqueMaximo} onChange={handleChange} />
          <InputCampo label="Lead Time:" name="leadTime" type="number" value={formData.leadTime} onChange={handleChange} />
          <InputCampo label="Ponto de Segurança:" name="pontoDeSeguranca" type="number" value={formData.pontoDeSeguranca} onChange={handleChange} />
          <button type="submit" className={styles.botaoSalvar} disabled={loading}>
            {loading ? 'Salvando...' : 'Salvar'}
          </button>
        </form>
        {mensagem && <p className={styles.sucesso}>{mensagem}</p>}
        {erro && <p className={styles.erro}>{erro}</p>}
      </div>
    </div>
  );
}
