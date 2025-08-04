import React from 'react';
import styles from '@/components/CompConfigJogo/CompConfigJogo.module.css';
import { useConfigurarJogo } from '@/hooks/useConfigurarJogo';
import { useNavigate } from 'react-router-dom';
import { BotaoSalvar } from '../Button/ButtonPadrao';

export default function ModuloConfiguracaoDoJogo({ receitas }) {
  const { form, handleChange, loading, erro } = useConfigurarJogo();
  const navigate = useNavigate();

  const redirecionarParaTeste = () => {
    // Você pode passar dados pela URL ou context, se necessário
    navigate("/teste-jogo");
  };

  return (
    <form className={styles['config-jogo-form']} aria-labelledby="config-jogo-titulo">
      <fieldset disabled={loading}>
        <legend id="config-jogo-titulo">Configuração do Jogo</legend>

        <div className={styles['form-row']}>
          <label htmlFor="tempoTotal">Tempo total do jogo:</label>
          <input
            id="tempoTotal"
            name="tempoTotal"
            type="number"
            value={form.tempoTotal}
            onChange={handleChange}
            placeholder="Ex: 1800 (segundos)"
            required
          />
        </div>

        <div className={styles['form-row']}>
          <label htmlFor="cicloPedido">Tempo do ciclo (pedido):</label>
          <input
            id="cicloPedido"
            name="cicloPedido"
            type="number"
            value={form.cicloPedido}
            onChange={handleChange}
            placeholder="Ex: 30"
            required
          />
        </div>

        <div className={styles['form-row']}>
          <label htmlFor="numCiclos">Número de ciclos:</label>
          <input
            id="numCiclos"
            name="numCiclos"
            type="number"
            value={form.numCiclos}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles['form-row']}>
          <label htmlFor="minProdutos">Mín. de produtos:</label>
          <input
            id="minProdutos"
            name="minProdutos"
            type="number"
            value={form.minProdutos}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles['form-row']}>
          <label htmlFor="maxProdutos">Máx. de produtos:</label>
          <input
            id="maxProdutos"
            name="maxProdutos"
            type="number"
            value={form.maxProdutos}
            onChange={handleChange}
            required
          />
        </div>

        <div className={styles['form-row']}>
          <label htmlFor="receita">Sabor da Pizza:</label>
          <select
            id="receita"
            name="receita"
            value={form.receita}
            onChange={handleChange}
            required
          >
            <option value="">Selecione...</option>
            {Array.isArray(receitas) &&
              receitas.map((r, i) => (
                <option key={r.id || i} value={r.id}>
                  {r.nome}
                </option>
              ))}
            <option value="novo">Criar novo sabor</option>
          </select>
        </div>

        {erro && <p className={styles['form-erro']}>{erro}</p>}

        <div className={styles['form-botoes']}>
          <BotaoSalvar onClick={redirecionarParaTeste}>
            Testar Jogo
          </BotaoSalvar>
        </div>
      </fieldset>
    </form>
  );
}
