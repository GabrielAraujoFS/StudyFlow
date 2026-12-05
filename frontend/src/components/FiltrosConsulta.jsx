import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { filtrosIniciais } from '../filtros.js';

export default function FiltrosConsulta({ onPesquisar, carregando = false }) {
  const [f, setF] = useState({ ...filtrosIniciais });
  const [disciplinas, setDisciplinas] = useState([]);
  const [erro, setErro] = useState('');
  useEffect(() => {
    api('/disciplinas').then(setDisciplinas).catch((e) => setErro(e.message));
  }, []);
  const alterar = (chave, valor) => setF((atual) => ({ ...atual, [chave]: valor }));
  const limpar = () => {
    setF({ ...filtrosIniciais });
    onPesquisar({ ...filtrosIniciais });
  };
  return (
    <form className="card filtro-consulta" onSubmit={(e) => { e.preventDefault(); onPesquisar(f); }}>
      <h3>Pesquisa e filtros</h3>
      {erro && <p className="alert erro">{erro}</p>}
      <div className="filtro-grid">
        <label className="filtro-busca">Pesquisar atividade ou disciplina
          <input aria-label="Pesquisar" value={f.busca} placeholder="Título, descrição ou disciplina" onChange={(e) => alterar('busca', e.target.value)} />
        </label>
        <label>Disciplina
          <select value={f.disciplinaId} onChange={(e) => alterar('disciplinaId', e.target.value)}>
            <option value="">Todas</option>
            {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}
          </select>
        </label>
        <label>Tipo
          <select value={f.tipo} onChange={(e) => alterar('tipo', e.target.value)}>
            <option value="">Todos</option>
            <option value="PROVA">Prova</option><option value="TRABALHO">Trabalho</option>
            <option value="TAREFA">Tarefa</option><option value="OUTRO">Outro</option>
          </select>
        </label>
        <label>Situação
          <select value={f.situacao} onChange={(e) => alterar('situacao', e.target.value)}>
            <option value="TODAS">Todas</option><option value="PENDENTE">Pendente</option>
            <option value="CONCLUIDA">Concluída</option><option value="ATRASADA">Atrasada</option>
          </select>
        </label>
        <label>Prazo a partir de
          <input type="date" value={f.inicio} onChange={(e) => alterar('inicio', e.target.value)} />
        </label>
        <label>Prazo até
          <input type="date" value={f.fim} onChange={(e) => alterar('fim', e.target.value)} />
        </label>
      </div>
      <div className="actions">
        <button className="btn" disabled={carregando}>Pesquisar / aplicar filtros</button>
        <button className="btn ghost" type="button" onClick={limpar} disabled={carregando}>Limpar filtros</button>
      </div>
      <small className="muted">O período filtra o prazo das atividades; as sessões do relatório também respeitam a data do estudo.</small>
    </form>
  );
}
