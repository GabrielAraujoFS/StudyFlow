import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { query } from '../filtros.js';

const inicial = { busca: '', acao: '', inicio: '', fim: '' };
const nomes = { CRIAR: 'Cadastro', EDITAR: 'Edição', EXCLUIR: 'Exclusão', CONCLUIR: 'Conclusão', REABRIR: 'Reabertura', GERAR: 'Planejamento' };

export default function Historico() {
  const [f, setF] = useState({ ...inicial });
  const [lista, setLista] = useState([]);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);
  const pesquisar = async (filtro = inicial) => {
    setErro(''); setCarregando(true);
    try { setLista(await api('/historico' + query(filtro))); }
    catch (e) { setErro(e.message); }
    finally { setCarregando(false); }
  };
  useEffect(() => { pesquisar(); }, []);
  const alterar = (k, v) => setF((anterior) => ({ ...anterior, [k]: v }));
  return <>
    <h2>Histórico de operações</h2>
    <p className="muted">Rastreabilidade das ações da sua conta, mesmo após excluir uma atividade. São exibidos até os 500 registros mais recentes da pesquisa.</p>
    <form className="card" onSubmit={(e) => { e.preventDefault(); pesquisar(f); }}>
      <div className="filtro-grid">
        <label>Pesquisar nos registros<input value={f.busca} onChange={(e) => alterar('busca', e.target.value)} placeholder="Ação, título ou disciplina" /></label>
        <label>Ação<select value={f.acao} onChange={(e) => alterar('acao', e.target.value)}><option value="">Todas</option>
          {Object.entries(nomes).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</select></label>
        <label>Data inicial<input type="date" value={f.inicio} onChange={(e) => alterar('inicio', e.target.value)} /></label>
        <label>Data final<input type="date" value={f.fim} onChange={(e) => alterar('fim', e.target.value)} /></label>
      </div>
      <div className="actions"><button className="btn" disabled={carregando}>Pesquisar histórico</button>
        <button className="btn ghost" type="button" onClick={() => { setF({ ...inicial }); pesquisar(inicial); }}>Limpar</button></div>
    </form>
    {erro && <div role="alert" className="alert erro">{erro}</div>}
    <div className="card">
      <table><thead><tr><th>Data / hora</th><th>Ação</th><th>Entidade</th><th>Detalhes</th></tr></thead>
        <tbody>{lista.length === 0 && <tr><td colSpan="4" className="muted">Nenhuma operação registrada nesta consulta.</td></tr>}
          {lista.map((r) => <tr key={r.id}><td>{new Date(r.criadoEm).toLocaleString('pt-BR')}</td>
            <td><span className="tag">{nomes[r.acao] || r.acao}</span></td><td>{r.entidade}</td><td>{r.descricao}</td></tr>)}</tbody></table>
    </div>
  </>;
}
