import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, fmtData, fmtMin } from '../api.js';
import { query } from '../filtros.js';
import FiltrosConsulta from '../components/FiltrosConsulta.jsx';
import { useAuth } from '../auth.js';

function Barra({ valor }) {
  const pct = Math.max(0, Math.min(100, Number(valor) || 0));
  return <div className="barra" role="progressbar" aria-valuenow={pct} aria-valuemin="0" aria-valuemax="100">
    <div style={{ width: `${pct}%` }} /><span>{pct}%</span>
  </div>;
}

export default function Dashboard() {
  const { user } = useAuth();
  const [dados, setDados] = useState(null);
  const [rec, setRec] = useState([]);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);
  const pesquisar = async (f = {}) => {
    setErro(''); setCarregando(true);
    try { setDados(await api('/relatorios' + query(f))); }
    catch (e) { setErro(e.message); }
    finally { setCarregando(false); }
  };
  useEffect(() => {
    pesquisar();
    api('/recomendacoes').then(setRec).catch((e) => setErro(e.message));
  }, []);

  const maxSemana = Math.max(1, ...(dados?.ultimosSeteDias || []).map((d) => d.minutosRealizados));
  return (
    <>
      <div className="cabecalho-pagina">
        <div><h2>Olá, {user.nome.split(' ')[0]}!</h2><p className="muted">Seu desempenho de estudos atualizado a partir dos dados cadastrados.</p></div>
        <Link className="btn ghost" to="/relatorios">Ver relatórios</Link>
      </div>
      <FiltrosConsulta onPesquisar={pesquisar} carregando={carregando} />
      {erro && <div role="alert" className="alert erro">{erro}</div>}
      {dados && <>
        <div className="grid3">
          <div className="card stat"><span>Atividades concluídas</span><strong>{dados.concluidas}/{dados.totalAtividades}</strong>
            <Barra valor={dados.totalAtividades ? Math.round(100 * dados.concluidas / dados.totalAtividades) : 0} /></div>
          <div className="card stat"><span>Atividades pendentes</span><strong>{dados.pendentes}</strong>
            <small className="muted">{dados.atrasadas} com prazo ultrapassado</small></div>
          <div className="card stat"><span>Tempo estudado</span><strong>{fmtMin(dados.minutosRealizados)}</strong>
            <small className="muted">{fmtMin(dados.minutosPlanejados)} planejados · {dados.sessoesConcluidas} sessões concluídas</small></div>
        </div>
        <div className="grid2">
          <section className="card">
            <h3>Tempo estudado nos últimos 7 dias</h3>
            <p className="muted">Minutos realizados em sessões concluídas. {dados.ultimosSeteDias.length ? `Até ${fmtData(dados.ultimosSeteDias.at(-1).data)}` : ''}.</p>
            <div className="grafico-semana" role="img" aria-label="Gráfico de minutos estudados por dia">
              {dados.ultimosSeteDias.map((dia) => <div key={dia.data} className="barra-dia">
                <strong>{dia.minutosRealizados}m</strong>
                <div className="coluna-fundo"><div className="coluna-valor" style={{ height: `${100 * dia.minutosRealizados / maxSemana}%` }} /></div>
                <small>{fmtData(dia.data).slice(0, 5)}</small>
              </div>)}
            </div>
          </section>
          <section className="card">
            <h3>Distribuição por tipo</h3>
            {dados.totalAtividades === 0 && <p className="muted">Nenhuma atividade encontrada.</p>}
            {dados.tipos.map((t) => <div key={t.tipo} className="linha-prog">
              <span>{({ PROVA: 'Provas', TRABALHO: 'Trabalhos', TAREFA: 'Tarefas', OUTRO: 'Outros' })[t.tipo]} ({t.total})</span>
              <Barra valor={dados.totalAtividades ? Math.round(t.total * 100 / dados.totalAtividades) : 0} />
            </div>)}
          </section>
        </div>
        <section className="card">
          <h3>Progresso por disciplina</h3>
          {!dados.disciplinas.length && <p className="muted">Sem disciplinas para os filtros selecionados.</p>}
          {dados.disciplinas.map((d) => <div key={d.id} className="linha-prog">
            <span>{d.nome} <small className="muted">({d.concluidas}/{d.total} concluídas · {fmtMin(d.minutosRealizados)} estudados)</small></span>
            <Barra valor={Math.round(100 * d.concluidas / d.total)} />
          </div>)}
        </section>
      </>}
      <section className="card">
        <h3>Recomendações de estudo</h3>
        <ul>{rec.map((r, i) => <li key={i}>{r}</li>)}</ul>
        <Link className="btn" to="/planejamento">Ir para o planejamento</Link>
      </section>
    </>
  );
}
