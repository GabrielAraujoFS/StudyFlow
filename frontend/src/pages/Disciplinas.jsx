import { useEffect, useState } from 'react';
import { api } from '../api.js';

const vazio = { nome: '', dificuldade: 3, desempenho: 7 };

export default function Disciplinas() {
  const [lista, setLista] = useState([]);
  const [f, setF] = useState(vazio);
  const [editando, setEditando] = useState(null);
  const [erro, setErro] = useState('');
  const [msg, setMsg] = useState('');

  const carregar = () => api('/disciplinas').then(setLista).catch((e) => setErro(e.message));
  useEffect(() => { carregar(); }, []);

  const salvar = async (e) => {
    e.preventDefault();
    setMsg(''); setErro('');
    if (!f.nome.trim()) return setErro('Informe o nome da disciplina.');
    const d = Number(f.desempenho);
    if (f.desempenho === '' || !Number.isFinite(d) || d < 0 || d > 10) return setErro('O desempenho deve estar entre 0 e 10.');
    try {
      const body = { nome: f.nome, dificuldade: Number(f.dificuldade), desempenho: d };
      if (editando) await api(`/disciplinas/${editando}`, { method: 'PUT', body });
      else await api('/disciplinas', { method: 'POST', body });
      setMsg(editando ? 'Disciplina atualizada com sucesso.' : 'Disciplina cadastrada com sucesso.');
      setF(vazio); setEditando(null); carregar();
    } catch (err) { setErro(err.message); }
  };

  const editar = (d) => { setEditando(d.id); setF({ nome: d.nome, dificuldade: d.dificuldade, desempenho: d.desempenho }); setMsg(''); setErro(''); };
  const cancelar = () => { setEditando(null); setF(vazio); setErro(''); };
  const excluir = async (d) => {
    if (!window.confirm(`Excluir "${d.nome}"? As atividades e sessões desta disciplina também serão removidas.`)) return;
    try { await api(`/disciplinas/${d.id}`, { method: 'DELETE' }); setMsg('Disciplina excluída.'); carregar(); }
    catch (err) { setErro(err.message); }
  };

  return (
    <>
      <h2>Disciplinas</h2>
      {erro && <div role="alert" className="alert erro">{erro}</div>}
      {msg && <div role="status" className="alert ok">{msg}</div>}
      <form className="card form-grid" onSubmit={salvar} noValidate>
        <label>Nome<input value={f.nome} maxLength={100} onChange={(e) => setF({ ...f, nome: e.target.value })} /></label>
        <label>Dificuldade
          <select value={f.dificuldade} onChange={(e) => setF({ ...f, dificuldade: e.target.value })}>
            <option value={1}>1 - Muito fácil</option><option value={2}>2 - Fácil</option><option value={3}>3 - Média</option>
            <option value={4}>4 - Difícil</option><option value={5}>5 - Muito difícil</option>
          </select>
        </label>
        <label>Desempenho atual (0 a 10)
          <input type="number" step="0.1" min="0" max="10" value={f.desempenho} onChange={(e) => setF({ ...f, desempenho: e.target.value })} />
        </label>
        <div className="actions">
          <button className="btn">{editando ? 'Salvar alterações' : 'Cadastrar'}</button>
          {editando && <button type="button" className="btn ghost" onClick={cancelar}>Cancelar</button>}
        </div>
      </form>
      <div className="card">
        <table>
          <thead><tr><th>Disciplina</th><th>Dificuldade</th><th>Desempenho</th><th></th></tr></thead>
          <tbody>
            {lista.length === 0 && <tr><td colSpan={4} className="muted">Nenhuma disciplina cadastrada.</td></tr>}
            {lista.map((d) => (
              <tr key={d.id}>
                <td>{d.nome}</td><td>{d.dificuldade} / 5</td><td>{Number(d.desempenho).toFixed(1)}</td>
                <td className="right">
                  <button className="btn small ghost" onClick={() => editar(d)}>Editar</button>{' '}
                  <button className="btn small danger" onClick={() => excluir(d)}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
