import React, { useEffect } from 'react';
import styles from './encomendas.module.css';

const Encomendas = ({ isOpen, onClose, encomendas }) => {
  if (!isOpen) return null;

  useEffect(() => {
    const interval = setInterval(() => {
      // Atualizar o tempo restante (deve ser feito no componente pai)
    }, 1000);

    return () => clearInterval(interval);
  }, []);

  return (
    <div className={styles.overlay}>
      <div className={styles.modal}>
        <h2>Encomendas de Ingredientes</h2>
        <button className={styles.closeButton} onClick={onClose}>X</button>
        <ul className={styles.lista}>
          {encomendas.map((item, index) => (
            <li key={index} className={styles.item}>
              <strong>{item.ingrediente}</strong> – chega em <span>{item.tempoRestante}s</span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
};

export default Encomendas;