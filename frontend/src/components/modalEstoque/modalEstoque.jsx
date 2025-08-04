import React from 'react';
import styles from './modalEstoque.module.css';

const ModalEstoque = ({ isOpen, onClose, estoque }) => {
  if (!isOpen) return null;

 const getStatus = (item) => {
  const quantidade = Number(item.quantidade) || 0;
  if (quantidade === 0) return 'SEM ESTOQUE';
  if (quantidade < 5) return 'BAIXO ESTOQUE';
  if (quantidade < 8) return 'ENCOMENDAR';
  return 'EM ESTOQUE';
};

  return (
    <div className={styles.overlay}>
      <div className={styles.modal}>
        <h2>ESTOQUE</h2>
        <button className={styles.closeButton} onClick={onClose}>X</button>

        <div className={styles.tabela}>
          <div className={`${styles.linha} ${styles.cabecalho}`}>
            <span>INGREDIENTE</span>
            <span>QUANTIDADE</span>
            <span>STATUS</span>
          </div>

          {estoque.map((item, index) => (
            <div key={index} className={styles.linha}>
              <span>{item.nome}</span>
              <span>{Number(item.quantidade) || 0} Kg</span>
              <span className={`${styles.status} ${styles[getStatus(item).toLowerCase().replace(' ', '')]}`}>
                {getStatus(item)}
              </span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default ModalEstoque;