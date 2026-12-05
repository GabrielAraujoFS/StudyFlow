import { useEffect, useState } from 'react';
import FiltrosConsulta from '../components/FiltrosConsulta.jsx';
import { filtrosIniciais, query } from '../filtros.js';
import { api, fmtData } from '../api.js';

const vazio = { disciplinaId: '', titulo: '', tipo: 'PROVA', descricao: '', prazo: '', tempoEstimadoMin: 120, dificuldade: 3 };
const TIPOS = { PROVA: 'Prova', TRABALHO: 'Trabalho', TAREFA: 'Tarefa', OUTRO: 'Outro' };
const hojeISO = () => new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10);

export default function Atividades() {
  const [lista, setLista] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [f, setF] = useState(vazio);
  const [editando, setEditando] = useState(null);
  const [consulta, setConsulta] = useState({ ...filtrosIniciais });
  const [erro, setErro] = useState('');
  const [msg, setMsg] = useState('');

  const carregar = (filtroAtual = consulta) => api('/atividades' + query(filtroAtual)).then(setLista).catch((e) => setErro(e.message));
  useEffect(() => { carregar(); api('/disciplinas').then(setDisciplinas).catch((e) => setErro(e.message)); }, []);

  const salvar = async (e) => {
    e.preventDefault();
    setMsg(''); setErro('');
    if (!f.disciplinaId) return setErro('Selecione a disciplina. Se não houver nenhuma, cadastre uma antes.');
    if (!f.titulo.trim()) return setErro('Informe o título da atividade.');
    if (!f.prazo) return setErro('Informe o prazo.');
    if (!editando && f.prazo < hojeISO()) return setErro('O prazo não pode estar no passado.');
    if (!Number.isInteger(Number(f.tempoEstimadoMin)) || Number(f.tempoEstimadoMin) < 15 || Number(f.tempoEstimadoMin) > 6000) return setErro('O tempo estimado deve ser um número inteiro entre 15 e 6000 minutos.');
    try {
      const body = { ...f, disciplinaId: Number(f.disciplinaId), tempoEstimadoMin: Number(f.tempoEstimadoMin), dificuldade: Number(f.dificuldade) };
      if (editando) await api(`/atividades/${editando}`, { method: 'PUT', body });
      else await api('/atividades', { method: 'POST', body });
      setMsg(editando ? 'Atividade atualizada. Gere o planejamento novamente para refletir a mudança.' : 'Atividade cadastrada com sucesso.');
      setF(vazio); setEditando(null); carregar();
    } catch (err) { setErro(err.message); }
  };

  const editar = (a) => {
    setEditando(a.id); setMsg(''); setErro('');
    setF({ disciplinaId: a.disciplinaId, titulo: a.titulo, tipo: a.tipo, descricao: a.descricao || '', prazo: a.prazo, tempoEstimadoMin: a.tempoEstimadoMin, dificuldade: a.dificuldade });
  };
  const excluir = async (a) => {
    if (!window.confirm(`Excluir a atividade "${a.titulo}"?`)) return;
    try { await api(`/atividades/${a.id}`, { method: 'DELETE' }); setMsg('Atividade excluída.'); carregar(); }
    catch (err) { setErro(err.message); }
  };
  const alternar = async (a) => {
    try { await api(`/atividades/${a.id}/concluida?valor=${!a.concluida}`, { method: 'PATCH' }); carregar(); }
    catch (err) { setErro(err.message); }
  };

  const hoje = hojeISO();
  const pesquisar = (f) => { setConsulta({ ...f }); setErro(''); carregar(f); };
  const visiveis = lista;

  return (
    <>
      <h2>Atividades, provas e trabalhos</h2>
      {erro && <div role="alert" className="alert erro">{erro}</div>}
      {msg && <div role="status" className="alert ok">{msg}</div>}
      <form className="card form-grid" onSubmit={salvar} noValidate>
        <label>Disciplina
          <select value={f.disciplinaId} onChange={(e) => setF({ ...f, disciplinaId: e.target.value })}>
            <option value="">Selecione...</option>
            {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}
          </select>
        </label>
        <label>Título<input value={f.titulo} maxLength={150} onChange={(e) => setF({ ...f, titulo: e.target.value })} /></label>
        <label>Tipo
          <select value={f.tipo} onChange={(e) => setF({ ...f, tipo: e.target.value })}>
            {Object.entries(TIPOS).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
          </select>
        </label>
        <label>Prazo<input type="date" value={f.prazo} onChange={(e) => setF({ ...f, prazo: e.target.value })} /></label>
        <label>Tempo estimado (min)<input type="number" min="15" max="6000" step="15" value={f.tempoEstimadoMin} onChange={(e) => setF({ ...f, tempoEstimadoMin: e.target.value })} /></label>
        <label>Dificuldade (1 a 5)
          <select value={f.dificuldade} onChange={(e) => setF({ ...f, dificuldade: e.target.value })}>
            {[1, 2, 3, 4, 5].map((n) => <option key={n} value={n}>{n}</option>)}
          </select>
        </label>
        <label className="full">Descrição (opcional)<textarea rows={2} maxLength={1000} value={f.descricao} onChange={(e) => setF({ ...f, descricao: e.target.value })} /></label>
        <div className="actions">
          <button className="btn">{editando ? 'Salvar alterações' : 'Cadastrar atividade'}</button>
          {editando && <button type="button" className="btn ghost" onClick={() => { setEditando(null); setF(vazio); setErro(''); }}>Cancelar</button>}
        </div>
      </form>

      <FiltrosConsulta onPesquisar={pesquisar} />
      <div className="card">
        <h3>Resultados da pesquisa ({visiveis.length})</h3>
        <table>
          <thead><tr><th>Atividade</th><th>Disciplina</th><th>Prazo</th><th>Tempo</th><th>Dif.</th><th></th></tr></thead>
          <tbody>
            {visiveis.length === 0 && <tr><td colSpan={6} className="muted">Nenhuma atividade nesta visão.</td></tr>}
            {visiveis.map((a) => (
              <tr key={a.id} className={a.concluida ? 'feita' : ''}>
                <td><span className={`tag ${a.tipo}`}>{TIPOS[a.tipo]}</span> {a.titulo}</td>
                <td>{a.disciplinaNome}</td>
                <td>{fmtData(a.prazo)} {!a.concluida && a.prazo < hoje && <span className="tag atraso">atrasada</span>}</td>
                <td>{a.tempoEstimadoMin} min</td><td>{a.dificuldade}</td>
                <td className="right">
                  <button className="btn small" onClick={() => alternar(a)}>{a.concluida ? 'Reabrir' : 'Concluir'}</button>{' '}
                  <button className="btn small ghost" onClick={() => editar(a)}>Editar</button>{' '}
                  <button className="btn small danger" onClick={() => excluir(a)}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
