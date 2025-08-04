import React from "react";
import styles from "./CompResultados.module.css";
import { Crown } from "lucide-react";
// import { ExportarRelatorio } from '/src/components/CompResultadosPrint/CompRelatorio.jsx?t=1753241214434';
import { BotaoExportar } from "../Button/ButtonPadrao";

export default function ModuloResultados({ results, students, onBack }) {
  const validResults = Array.isArray(results) ? results : [];

  const getStudentName = (studentId) => {
    const student = students.find((s) => s.id === studentId);
    return student ? student.name : "Desconhecido";
  };

  const sortedResults = [...validResults].sort((a, b) => b.score - a.score);
  const totalAtendidos = validResults.reduce(
    (sum, r) => sum + r.ordersServed,
    0
  );
  const totalRejeitados = validResults.reduce(
    (sum, r) => sum + r.ordersRejected,
    0
  );
  const mediaPontuacao = validResults.length
    ? Math.round(
        validResults.reduce((sum, r) => sum + r.score, 0) / validResults.length
      )
    : 0;

  return (
    <div className={styles.resultsContainer}>
      <section className={styles.resultsScreen}>
        <div className={styles.header}>
          <h1>Resultados</h1>
        </div>

        <div className={styles.card}>
          <div className={styles.tableContainer}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Posição</th>
                  <th>Nome do Aluno</th>
                  <th>Pedidos Atendidos</th>
                  <th>Pedidos Rejeitados</th>
                  <th>Pontuação</th>
                  <th>Taxa de Sucesso</th>
                </tr>
              </thead>
              <tbody>
                {sortedResults.length === 0 ? (
                  <tr>
                    <td colSpan={6} className={styles.semResultados}>
                      Nenhum resultado disponível para este jogo.
                    </td>
                  </tr>
                ) : (
                  sortedResults.map((result, index) => {
                    const total = result.ordersServed + result.ordersRejected;
                    const taxaSucesso =
                      total > 0
                        ? ((result.ordersServed / total) * 100).toFixed(1)
                        : "0.0";
                    return (
                      <tr key={result.studentId}>
                        <td>
                          <div
                            className={`${styles.badge} ${
                              styles[`pos${index}`]
                            }`}
                          >
                            {index + 1}
                          </div>
                        </td>
                        <td>{getStudentName(result.studentId)}</td>
                        <td>{result.ordersServed}</td>
                        <td>{result.ordersRejected}</td>
                        <td className={styles.pontuacao}>{result.score} pts</td>
                        <td>
                          <span
                            className={`
                              ${styles.sucesso}
                              ${
                                taxaSucesso >= 80
                                  ? styles.alta
                                  : taxaSucesso >= 60
                                  ? styles.media
                                  : styles.baixa
                              }`}
                          >
                            {taxaSucesso}%
                          </span>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>

          <div className={styles.statsGrid}>
            <div className={styles.statBox}>
              <div className={`${styles.statValue} ${styles.atendidos}`}>
                {totalAtendidos}
              </div>
              <div>Total de Pedidos Atendidos</div>
            </div>
            <div className={styles.statBox}>
              <div className={`${styles.statValue} ${styles.rejeitados}`}>
                {totalRejeitados}
              </div>
              <div>Total de Pedidos Rejeitados</div>
            </div>
            <div className={styles.statBox}>
              <div className={`${styles.statValue} ${styles.media}`}>
                {mediaPontuacao}
              </div>
              <div>Pontuação Média</div>
            </div>
          </div>

          {sortedResults.length > 0 && (
            <div className={styles.topAluno}>
              <div className={styles.coroa}>
                <Crown />
              </div>
              <div>
                <div className={styles.topNome}>
                  Melhor Desempenho:{" "}
                  {getStudentName(sortedResults[0].studentId)}
                </div>
                <div className={styles.topMeta}>
                  {sortedResults[0].score} pontos •{" "}
                  {sortedResults[0].ordersServed} pedidos
                </div>
              </div>
              {/* <BotaoExportar className={styles.buttonExportar} onClick={() => ExportarRelatorio(resultadosFiltrados)}>
                Exportar Relatório
              </BotaoExportar> */}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
