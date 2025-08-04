export function ExportarRelatorio(resultadosFiltrados) {
    var csvContent = [
        ['Aluno', 'Turma', 'Receita', 'Pontuação', 'Tempo (min)', 'Custo (R$)', 'Data', 'Status']
    ];

    for (var i = 0; i < resultadosFiltrados.length; i++) {
        var r = resultadosFiltrados[i];
        csvContent.push([
            r.aluno,
            r.turma,
            r.receita,
            r.pontuacao,
            r.tempoGasto,
            r.custoFinal.toFixed(2),
            r.data,
            r.status
        ]);
    }

    var csvString = csvContent.map(function (row) {
        return row.join(',');
    }).join('\n');

    var blob = new Blob([csvString], { type: 'text/csv' });
    var url = window.URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = 'relatorio_resultados.csv';
    a.click();
}
