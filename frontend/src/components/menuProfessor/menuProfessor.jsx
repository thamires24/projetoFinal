import React, { useState } from "react";
import { User,MonitorCog,BookMarked,ChartColumn,Pizza,Menu as MenuIcon,X as CloseIcon,} from "lucide-react";
import styles from "@/components/menuProfessor/menuProfessor.module.css";

export default function MenuLateralProfessor({ onNavigate }) {
  const [isOpen, setIsOpen] = useState(false);

  const handleScrollTo = (id) => {
    const element = document.getElementById(id);
    if (element) {
      element.scrollIntoView({ behavior: "smooth" });
      setIsOpen(false);
    }
  };

  return (
    <aside className={`${styles.sidebar} ${isOpen ? styles.open : ""}`}>
      <div className={styles.topBar}>
        <button onClick={() => setIsOpen(!isOpen)} className={styles.menuButton}>
          {isOpen ? <CloseIcon size={24} /> : <MenuIcon className={styles.icons} size={24} />}
        </button>
        {isOpen && <h3 className={styles.welcome}>Olá, Professor Edson Anibal!</h3>}
      </div>

      <nav className={styles.navegacao}>
        <ul>
          <li onClick={() => handleScrollTo("configuracao")}>
            <MonitorCog size={24} />
            {isOpen && <span>Configuração do jogo</span>}
          </li>
          <li onClick={() => handleScrollTo("alunos")}>
            <User size={24} />
            {isOpen && <span>Cadastro de Alunos</span>}
          </li>
          <li onClick={() => handleScrollTo("ingredientes")}>
            <Pizza size={24} />
            {isOpen && <span>Cadastro de Ingredientes</span>}
          </li>
          <li onClick={() => handleScrollTo("receita")}>
            <BookMarked size={24} />
            {isOpen && <span>Receita do Produto</span>}
          </li>
          <li onClick={() => handleScrollTo("resultados")}>
            <ChartColumn size={24} />
            {isOpen && <span>Resultados</span>}
          </li>
        </ul>
      </nav>
    </aside>
  );
}
