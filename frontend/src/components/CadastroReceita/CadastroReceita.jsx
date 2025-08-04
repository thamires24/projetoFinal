import React, { useState } from 'react';
import styles from './CadastroReceita.module.css';
import InputCampo from '../InputCampo/InputCampo';
import { useIngredientes } from '../../hooks/useIngredientes.jsx';
import { useReceitas } from '../../hooks/useReceitas.jsx';

export default function CadastroReceita({ isOpen, onClose }) {
  const { ingredientes, loading: loadingIngr, erro: erroIngr, adicionarIngrediente } = useIngredientes();
  const { adicionarReceita, loading: loadingReceita, erro: erroReceita } = useReceitas();
  const [formData, setFormData] = useState({
    ingredienteId: '',
    unidade: '',
    quantidade: '',
    tempoPreparo: ''
  });
  const [mensagem, setMensagem] = useState('');
  const [erro, setErro] = useState('');

  function handleChange(e) {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    setMensagem('');

    if (!formData.ingredienteId || !formData.quantidade || !formData.tempoPreparo || !formData.unidade) {
      setErro("Preencha todos os campos obrigatórios.");
      return;
    }

    const payload = {
      nome: "Nova receita",
      ingredientes: [{
        ingredienteId: parseInt(formData.ingredienteId),
        quantidade: parseFloat(formData.quantidade),
        tempoPreparo: parseInt(formData.tempoPreparo)
      }],
      unidade: formData.unidade
    };

    try {
      await adicionarReceita(payload);
      setMensagem("Receita cadastrada com sucesso!");
      setFormData({ ingredienteId: '', unidade: '', quantidade: '', tempoPreparo: '' });
      setTimeout(onClose, 1500); // Pode remover ou substituir por feedback visual
    } catch {
      setErro("Erro ao cadastrar receita.");
    }
  }

  function handleClose() {
    setErro('');
    setMensagem('');
    onClose();
  }

  if (!isOpen) return null;

  return (
    <div className={styles.overlay} onClick={handleClose}>
      <div className={styles.modal} onClick={e => e.stopPropagation()}>
        <button className={styles.closeBtn} onClick={handleClose}>X</button>
        <h2>Cadastro de Receita</h2>
        {loadingIngr && <p>Carregando ingredientes...</p>}
        {erroIngr && <p className={styles.erro}>{erroIngr}</p>}
        <form onSubmit={handleSubmit}>
          <InputCampo
            label="Ingrediente:"
            name="ingredienteId"
            type="select"
            value={formData.ingredienteId}
            onChange={handleChange}
            options={ingredientes.map(i => ({ value: i.id, label: i.nome }))}
          />
          <InputCampo
            label="Unidade:"
            name="unidade"
            placeholder="Ex: kg, L, unidade"
            value={formData.unidade}
            onChange={handleChange}
          />
          <InputCampo
            label="Quantidade:"
            name="quantidade"
            placeholder="Quantidade"
            value={formData.quantidade}
            onChange={handleChange}
            type="number"
            min={0}
          />
          <InputCampo
            label="Tempo de Preparo (min):"
            name="tempoPreparo"
            value={formData.tempoPreparo}
            onChange={handleChange}
            type="number"
            min={0}
          />
          <button
            type="submit"
            className={styles.botaoSalvar}
            disabled={loadingReceita}
          >
            {loadingReceita ? "Salvando..." : "Salvar"}
          </button>
        </form>
        {erro && <p className={styles.erro}>{erro}</p>}
        {mensagem && <p className={styles.sucesso}>{mensagem}</p>}
      </div>
    </div>
  );
}
