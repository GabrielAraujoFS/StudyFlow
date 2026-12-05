import { useEffect, useState } from 'react';
import { api, fmtData, fmtMin } from '../api.js';
import { baixarCSV, filtrosIniciais, query } from '../filtros.js';
import FiltrosConsulta from '../components/FiltrosConsulta.jsx';

const rotuloTipo = { PROVA: 'Prova', TRABALHO: 'Trabalho', TAREFA: 'Tarefa', OUTRO: 'Outro' };

export default function Relatorios() {
  const [dados, setDados] = useState(null);
  const [filtros, setFiltros] = useState({ ...filtrosIniciais });
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);
  const [exportando, setExportando] = useState(false);
  const pesquisar = async (f = filtrosIniciais) => {
    setCarregando(true); setErro('');
    try {
      const r = await api('/relatorios' + query(f));
      setDados(r); setFiltros({ ...f });
    } catch (e) { setErro(e.message); }
    finally { setCarregando(false); }
  };
  useEffect(() => { pesquisar(); }, []);
  const exportar = async (formato) => {
    setErro(''); setExportando(true);
    try { await baixarCSV(filtros, formato); }
    catch (e) { setErro(e.message); }
    finally { setExportando(false); }
  };
  return <>
    <h2>Relatórios de estudos</h2>
    <p className="muted">Consulte atividades, desempenho e sessões com filtros combináveis. A exportação usa os mesmos critérios da tela.</p>
    <FiltrosConsulta onPesquisar={pesquisar} carregando={carregando} />
    {erro && <div role="alert" className="alert erro">{erro}</div>}
    {dados && <>
      <div className="grid3">
        <div className="card stat"><span>Atividades encontradas</span><strong>{dados.totalAtividades}</strong></div>
        <div className="card stat"><span>Concluídas / pendentes</span><strong>{dados.concluidas} / {dados.pendentes}</strong></div>
        <div className="card stat"><span>Tempo realizado</span><strong>{fmtMin(dados.minutosRealizados)}</strong><small className="muted">{dados.sessoesConcluidas} sessões concluídas</small></div>
      </div>
      <section className="card">
        <h3>Resumo por disciplina</h3>
        <table><thead><tr><th>Disciplina</th><th>Atividades</th><th>Concluídas</th><th>Tempo estudado</th></tr></thead>
          <tbody>{dados.disciplinas.length === 0 && <tr><td colSpan="4" className="muted">Sem dados para os filtros.</td></tr>}
          {dados.disciplinas.map((d) => <tr key={d.id}><td>{d.nome}</td><td>{d.total}</td><td>{d.concluidas}</td><td>{fmtMin(d.minutosRealizados)}</td></tr>)}</tbody>
        </table>
      </section>
      <section className="card">
        <div className="cabecalho-pagina"><h3>Listagem de atividades</h3>
          <button className="btn small" disabled={exportando} onClick={() => exportar('atividades')}>Exportar atividades (CSV)</button></div>
        <table><thead><tr><th>Título</th><th>Disciplina</th><th>Tipo</th><th>Prazo</th><th>Tempo estimado</th><th>Situação</th></tr></thead>
          <tbody>{dados.atividades.length === 0 && <tr><td colSpan="6" className="muted">Nenhuma atividade encontrada.</td></tr>}
            {dados.atividades.map((a) => <tr key={a.id}><td>{a.titulo}</td><td>{a.disciplinaNome}</td><td>{rotuloTipo[a.tipo]}</td>
              <td>{fmtData(a.prazo)}</td><td>{fmtMin(a.tempoEstimadoMin)}</td><td>{a.concluida ? 'Concluída' : 'Pendente'}</td></tr>)}</tbody>
        </table>
      </section>
      <section className="card">
        <div className="cabecalho-pagina"><h3>Sessões de estudo</h3>
          <button className="btn small" disabled={exportando} onClick={() => exportar('sessoes')}>Exportar sessões (CSV)</button></div>
        <table><thead><tr><th>Atividade</th><th>Disciplina</th><th>Data</th><th>Planejado</th><th>Realizado</th><th>Situação</th></tr></thead>
          <tbody>{dados.sessoes.length === 0 && <tr><td colSpan="6" className="muted">Nenhuma sessão encontrada.</td></tr>}
            {dados.sessoes.map((s) => <tr key={s.id}><td>{s.atividadeTitulo}</td><td>{s.disciplinaNome}</td><td>{fmtData(s.dataEstudo)}</td>
              <td>{fmtMin(s.minutosPlanejados)}</td><td>{fmtMin(s.minutosRealizados)}</td><td>{s.concluida ? 'Concluída' : 'Pendente'}</td></tr>)}</tbody>
        </table>
      </section>
    </>}
  </>;
}
