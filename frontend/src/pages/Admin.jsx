import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.js';

export default function Admin() {
  const { user } = useAuth();
  const [usuarios, setUsuarios] = useState([]);
  const [erro, setErro] = useState('');
  const [msg, setMsg] = useState('');

  const carregar = () => api('/admin/usuarios').then(setUsuarios).catch((e) => setErro(e.message));
  useEffect(() => { carregar(); }, []);

  const alterar = async (u, perfil) => {
    if (u.perfil === perfil) return;
    if (!window.confirm(`Alterar o perfil de ${u.nome} para ${perfil === 'ADMIN' ? 'Administrador' : 'Estudante'}?`)) return;
    setErro(''); setMsg('');
    try { await api(`/admin/usuarios/${u.id}/perfil`, { method: 'PATCH', body: { perfil } }); setMsg(`Perfil de ${u.nome} atualizado.`); carregar(); }
    catch (err) { setErro(err.message); }
  };

  return (
    <>
      <h2>Administração de usuários</h2>
      <p className="muted">Área restrita ao perfil Administrador.</p>
      {erro && <div role="alert" className="alert erro">{erro}</div>}
      {msg && <div role="status" className="alert ok">{msg}</div>}
      <div className="card">
        <table>
          <thead><tr><th>Nome</th><th>E-mail</th><th>Perfil</th></tr></thead>
          <tbody>
            {usuarios.map((u) => (
              <tr key={u.id}>
                <td>{u.nome}</td><td>{u.email}</td>
                <td>
                  <select aria-label={`Perfil de ${u.nome}`} value={u.perfil} disabled={u.id === user.id} onChange={(e) => alterar(u, e.target.value)}>
                    <option value="ESTUDANTE">Estudante</option><option value="ADMIN">Administrador</option>
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
