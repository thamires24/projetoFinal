import MenuLateralProfessor from '../../components/MenuProfessor/MenuProfessor';
import styles from './HomeProfessor.module.css';
import ModuloResultados from '../../components/CompResultados/CompResultados';
import ModuloReceitas from '../../components/CompReceitas/CompReceitas';
import ModuloCadastroIngrediente from '../../components/compCadastroIngredientes/compCadastroIngredientes'
import ModuloCadastroAluno from '../../components/compCadastroAluno/compCadastroAluno';
import ModuloConfiguracaoDoJogo from '../../components/CompConfigJogo/CompConfigJogo';
import ModuloTeste from '../../components/CompTesteJogo/CompTesteJogo';
import ErrorBoundary from '../../components/compCadastroIngredientes/ErrorBoundary';
import React, { useRef } from 'react';

export default function HomeProfessor() {
  const refs = {
    configuracao: useRef(null),
    alunos: useRef(null),
    ingredientes: useRef(null),
    receita: useRef(null),
    resultados: useRef(null),
    teste: useRef(null),
  };

  const resultadosExemplo = [
    { studentId: 1, ordersServed: 4, ordersRejected: 1, score: 120 },
    { studentId: 2, ordersServed: 3, ordersRejected: 2, score: 90 },
  ];

  const alunosExemplo = [
    { id: 1, name: "Aline" },
    { id: 2, name: "Bruno" },
  ];


  const scrollTo = (key) => {
    refs[key]?.current?.scrollIntoView({ behavior: 'smooth' });
  };

  return (
    <div className={styles.professorContainer}>
      <MenuLateralProfessor onNavigate={scrollTo} />

      <main className={styles.content}>
        <img className={styles.logo} alt="Logo da página Painel do Professor" src="../../src/assets/homeProfessor-logo_topo.svg"></img>

        <ErrorBoundary>
          <section id="configuracao" ref={refs.configuracao}>
            <ModuloConfiguracaoDoJogo />
          </section>
          <section id="alunos" ref={refs.alunos}>
            <ModuloCadastroAluno />
          </section>
          <section id="ingredientes" ref={refs.ingredientes}>

            <ModuloCadastroIngrediente />

          </section>
          <section id="receita" ref={refs.receita}>
            <ModuloReceitas />
          </section>
          <section id="resultados" ref={refs.resultados}>
            <ModuloResultados
              results={resultadosExemplo}
              students={alunosExemplo}
              onBack={() => console.log("Voltar")}
            />
          </section>
          <section ref={refs.teste}></section>
          <ModuloTeste />
          <button
            className={styles.scrollToTop}
            onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}
          >
            ↑ Voltar ao Topo
          </button>
        </ErrorBoundary>
      </main>
    </div>
  );
}
