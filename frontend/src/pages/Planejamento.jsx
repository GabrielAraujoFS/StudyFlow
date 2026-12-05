import { useEffect, useState } from 'react';
import { api, fmtData, fmtMin } from '../api.js';

export default function Planejamento() {
  const [prioridades, setPrioridades] = useState([]);
  const [sessoes, setSessoes] = useState([]);
  const [avisos, setAvisos] = useState([]);
  const [erro, setErro] = useState('');
  const [msg, setMsg] = useState('');
  const [gerando, setGerando] = useState(false);

  const carregar = () =>
    Promise.all([api('/planejamento/prioridades'), api('/planejamento')])
      .then(([p, s]) => { setPrioridades(p); setSessoes(s); })
      .catch((e) => setErro(e.message));
  useEffect(() => { carregar(); }, []);

  const gerar = async () => {
    setErro(''); setMsg(''); setGerando(true);
    try {
      const r = await api('/planejamento/gerar', { method: 'POST' });
      setSessoes(r.sessoes); setAvisos(r.avisos);
      setMsg('Planejamento gerado com sucesso.');
      setPrioridades(await api('/planejamento/prioridades'));
    } catch (err) { setErro(err.message); setAvisos([]); }
    finally { setGerando(false); }
  };

  const concluir = async (s) => {
    setErro(''); setMsg('');
    try {
      await api(`/sessoes/${s.id}/concluir`, { method: 'PATCH', body: {} });
      setMsg('Sessão concluída. Bom trabalho!');
      carregar();
    } catch (err) { setErro(err.message); }
  };

  const porData = sessoes.reduce((acc, s) => { (acc[s.dataEstudo] ||= []).push(s); return acc; }, {});

  return (
    <>
      <h2>Planejamento inteligente</h2>
      {erro && <div role="alert" className="alert erro">{erro}</div>}
      {msg && <div role="status" className="alert ok">{msg}</div>}
      {avisos.map((a, i) => <div key={i} className="alert aviso">{a}</div>)}

      <div className="card">
        <h3>Prioridade das atividades pendentes</h3>
        <p className="muted">Pontuação de 0 a 100 calculada a partir do prazo, dificuldade, desempenho na disciplina e tempo necessário.</p>
        <table>
          <thead><tr><th>#</th><th>Atividade</th><th>Disciplina</th><th>Prazo</th><th>Pontos</th><th>Motivo</th></tr></thead>
          <tbody>
            {prioridades.length === 0 && <tr><td colSpan={6} className="muted">Nenhuma atividade pendente.</td></tr>}
            {prioridades.map((p, i) => (
              <tr key={p.atividadeId}>
                <td>{i + 1}</td><td>{p.titulo}</td><td>{p.disciplina}</td>
                <td>{fmtData(p.prazo)} <small className="muted">({p.diasRestantes < 0 ? 'atrasada' : `${p.diasRestantes} d`})</small></td>
                <td><strong>{p.score.toFixed(1)}</strong></td><td>{p.motivo}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <div className="actions"><button className="btn" onClick={gerar} disabled={gerando}>{gerando ? 'Gerando...' : 'Gerar planejamento'}</button></div>
      </div>

      <div className="card">
        <h3>Sessões de estudo recomendadas</h3>
        {sessoes.length === 0 && <p className="muted">Ainda não há sessões. Clique em “Gerar planejamento”.</p>}
        {Object.entries(porData).map(([data, itens]) => (
          <div key={data} className="dia-bloco">
            <h4>{fmtData(data)} <small className="muted">— {fmtMin(itens.reduce((s, x) => s + x.minutosPlanejados, 0))}</small></h4>
            {itens.map((s) => (
              <div key={s.id} className={`sessao ${s.concluida ? 'feita' : ''}`}>
                <span><strong>{s.atividadeTitulo}</strong> <small className="muted">· {s.disciplinaNome}</small></span>
                <span>{s.concluida ? `✔ ${fmtMin(s.minutosRealizados)} realizados` : fmtMin(s.minutosPlanejados)}</span>
                {!s.concluida && <button className="btn small" onClick={() => concluir(s)}>Concluir</button>}
              </div>
            ))}
          </div>
        ))}
      </div>
    </>
  );
}
