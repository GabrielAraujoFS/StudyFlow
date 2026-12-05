import { useEffect, useState } from 'react';
import { api, DIAS, fmtMin } from '../api.js';

export default function Disponibilidade() {
  const [dias, setDias] = useState(DIAS.map((_, i) => ({ diaSemana: i + 1, minutosDisponiveis: 0 })));
  const [erro, setErro] = useState('');
  const [msg, setMsg] = useState('');

  useEffect(() => { api('/disponibilidade').then(setDias).catch((e) => setErro(e.message)); }, []);

  const alterar = (i, v) => setDias(dias.map((d, k) => (k === i ? { ...d, minutosDisponiveis: v } : d)));
  const total = dias.reduce((s, d) => s + (Number(d.minutosDisponiveis) || 0), 0);

  const salvar = async (e) => {
    e.preventDefault();
    setErro(''); setMsg('');
    for (const d of dias) {
      const n = Number(d.minutosDisponiveis);
      if (d.minutosDisponiveis === '' || !Number.isInteger(n) || n < 0 || n > 1440) return setErro('Informe minutos inteiros entre 0 e 1440 em todos os dias.');
    }
    try {
      const r = await api('/disponibilidade', { method: 'PUT', body: { itens: dias.map((d) => ({ diaSemana: d.diaSemana, minutosDisponiveis: Number(d.minutosDisponiveis) })) } });
      setDias(r);
      setMsg('Disponibilidade salva. Gere o planejamento novamente para aplicá-la.');
    } catch (err) { setErro(err.message); }
  };

  return (
    <>
      <h2>Tempo disponível para estudo</h2>
      <p className="muted">Informe quantos minutos você consegue estudar em cada dia da semana.</p>
      {erro && <div role="alert" className="alert erro">{erro}</div>}
      {msg && <div role="status" className="alert ok">{msg}</div>}
      <form className="card" onSubmit={salvar} noValidate>
        <div className="dias">
          {dias.map((d, i) => (
            <label key={d.diaSemana}>{DIAS[i]}
              <input type="number" min="0" max="1440" step="15" value={d.minutosDisponiveis} onChange={(e) => alterar(i, e.target.value)} />
              <small className="muted">{fmtMin(Number(d.minutosDisponiveis) || 0)}</small>
            </label>
          ))}
        </div>
        <p><strong>Total semanal:</strong> {fmtMin(total)}</p>
        <button className="btn">Salvar disponibilidade</button>
      </form>
    </>
  );
}
