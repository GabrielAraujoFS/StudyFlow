// Parâmetros compartilhados pela pesquisa de atividades, relatórios e dashboard.
export const filtrosIniciais = { busca: '', disciplinaId: '', tipo: '', situacao: 'TODAS', inicio: '', fim: '' };

export function query(filtros = {}) {
  const params = new URLSearchParams();
  for (const [chave, valor] of Object.entries(filtros)) {
    if (valor !== undefined && valor !== null && String(valor).trim() !== '') params.set(chave, valor);
  }
  return params.toString() ? '?' + params.toString() : '';
}

export async function baixarCSV(filtros, formato) {
  let resposta;
  try {
    resposta = await fetch('/api/relatorios/exportar.csv' + query({ ...filtros, formato }), { credentials: 'same-origin' });
  } catch {
    throw new Error('Não foi possível conectar ao servidor para exportar.');
  }
  if (!resposta.ok) {
    const erro = await resposta.json().catch(() => null);
    throw new Error(erro?.erro || 'Erro ao exportar o relatório.');
  }
  const arquivo = URL.createObjectURL(await resposta.blob());
  const link = document.createElement('a');
  link.href = arquivo;
  link.download = `studyflow-${formato}.csv`;
  document.body.append(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(arquivo), 2000);
}
