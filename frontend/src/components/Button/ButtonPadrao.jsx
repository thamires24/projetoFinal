import { CirclePlus, NotepadText } from "lucide-react";
import styles from "./ButtonPadrao.module.css"

export function BotaoSalvar({ children="Salvar", message, onClick, className = "" }) {
  return (
    <button className={`${styles.botao} ${className}`} onClick={onClick} type="button">
     <span className={styles.label}>{message}</span>
     <span className={styles.label}>{children}</span>
      </button>
  );
}

export function BotaoAdicionar({ onClick, children = "Adicionar", className = '' }) {
  return (
    <button className={`${styles.botaoAdicionar} ${className}`} onClick={onClick} type="button">
      <span className={styles.icon}><CirclePlus /></span>
      <span className={styles.label}>{children}</span>
    </button>
  );
}

export function BotaoExportar({ onClick, children = "Exportar Relatório", className = '' }) {
  return (
    <button className={`${styles.botaoSalvar} ${className}`} onClick={onClick} type="button">
      <span className={styles.icon}><NotepadText /></span>
      <span className={styles.label}>{children}</span>
    </button>
  );
}
