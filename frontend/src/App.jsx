import { useEffect, useState } from 'react';
import { NavLink, Navigate, Outlet, Route, Routes, useNavigate } from 'react-router-dom';
import { api } from './api.js';
import { AuthCtx, useAuth } from './auth.js';
import Auth from './pages/Auth.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Disciplinas from './pages/Disciplinas.jsx';
import Atividades from './pages/Atividades.jsx';
import Disponibilidade from './pages/Disponibilidade.jsx';
import Planejamento from './pages/Planejamento.jsx';
import Admin from './pages/Admin.jsx';
import Relatorios from './pages/Relatorios.jsx';
import Historico from './pages/Historico.jsx';

function Layout() {
  const { user, setUser } = useAuth();
  const navigate = useNavigate();
  const [erroSaida, setErroSaida] = useState('');
  const sair = async () => {
    setErroSaida('');
    try {
      await api('/auth/logout', { method: 'POST' });
      setUser(null);
      navigate('/login');
    } catch (e) { setErroSaida('Não foi possível encerrar a sessão: ' + e.message); }
  };
  return (
    <>
      <a className="skip-link" href="#conteudo-principal">Pular para o conteúdo</a>
      <header className="topbar">
        <strong className="brand">StudyFlow</strong>
        <nav aria-label="Navegação principal">
          <NavLink to="/" end>Início</NavLink>
          <NavLink to="/disciplinas">Disciplinas</NavLink>
          <NavLink to="/atividades">Atividades</NavLink>
          <NavLink to="/disponibilidade">Disponibilidade</NavLink>
          <NavLink to="/planejamento">Planejamento</NavLink>
          <NavLink to="/relatorios">Relatórios</NavLink>
          <NavLink to="/historico">Histórico</NavLink>
          {user.perfil === 'ADMIN' && <NavLink to="/admin">Administração</NavLink>}
        </nav>
        <span className="user">
          {user.nome} <small>({user.perfil === 'ADMIN' ? 'Administrador' : 'Estudante'})</small>
          <button className="btn small ghost" onClick={sair}>Sair</button>
        </span>
      </header>
      <main className="container" id="conteudo-principal" tabIndex={-1}>
        {erroSaida && <div role="alert" className="alert erro">{erroSaida}</div>}
        <Outlet />
      </main>
    </>
  );
}

function Protegida({ admin }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (admin && user.perfil !== 'ADMIN') return <Navigate to="/" replace />;
  return <Outlet />;
}

export default function App() {
  const [user, setUser] = useState(null);
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    api('/auth/me').then(setUser).catch(() => setUser(null)).finally(() => setCarregando(false));
    const expirou = () => setUser(null);
    window.addEventListener('sf-unauthorized', expirou);
    return () => window.removeEventListener('sf-unauthorized', expirou);
  }, []);

  if (carregando) return <p className="center" role="status">Carregando...</p>;

  return (
    <AuthCtx.Provider value={{ user, setUser }}>
      <Routes>
        <Route path="/login" element={user ? <Navigate to="/" replace /> : <Auth modo="login" />} />
        <Route path="/cadastro" element={user ? <Navigate to="/" replace /> : <Auth modo="cadastro" />} />
        <Route element={<Protegida />}>
          <Route element={<Layout />}>
            <Route path="/" element={<Dashboard />} />
            <Route path="/disciplinas" element={<Disciplinas />} />
            <Route path="/atividades" element={<Atividades />} />
            <Route path="/disponibilidade" element={<Disponibilidade />} />
            <Route path="/planejamento" element={<Planejamento />} />
            <Route path="/relatorios" element={<Relatorios />} />
            <Route path="/historico" element={<Historico />} />
            <Route element={<Protegida admin />}>
              <Route path="/admin" element={<Admin />} />
            </Route>
          </Route>
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthCtx.Provider>
  );
}
