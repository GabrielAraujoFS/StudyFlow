import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.js';

export default function Auth({ modo }) {
  const cadastro = modo === 'cadastro';
  const { setUser } = useAuth();
  const navigate = useNavigate();
  const [f, setF] = useState({ nome: '', email: '', senha: '', confirmar: '' });
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const validar = () => {
    if (cadastro && !f.nome.trim()) return 'Informe o seu nome.';
    if (!/^\S+@\S+\.\S+$/.test(f.email)) return 'Informe um e-mail válido.';
    if (!f.senha) return 'Informe a senha.';
    if (cadastro && f.senha.length < 6) return 'A senha deve ter pelo menos 6 caracteres.';
    if (cadastro && f.senha !== f.confirmar) return 'A confirmação de senha não confere.';
    return '';
  };

  const enviar = async (e) => {
    e.preventDefault();
    const v = validar();
    if (v) return setErro(v);
    setErro('');
    setEnviando(true);
    try {
      if (cadastro) {
        await api('/auth/register', { method: 'POST', body: { nome: f.nome, email: f.email, senha: f.senha } });
      }
      const u = await api('/auth/login', { method: 'POST', body: { email: f.email, senha: f.senha } });
      setUser(u);
      navigate('/');
    } catch (err) {
      setErro(err.message);
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="auth-wrap">
      <form className="card auth" onSubmit={enviar} noValidate>
        <h1>StudyFlow</h1>
        <p className="muted">{cadastro ? 'Crie sua conta de estudante' : 'Entre para organizar seus estudos'}</p>
        {erro && <div role="alert" className="alert erro">{erro}</div>}
        {cadastro && (<label>Nome<input value={f.nome} onChange={set('nome')} maxLength={100} /></label>)}
        <label>E-mail<input type="email" value={f.email} onChange={set('email')} /></label>
        <label>Senha<input type="password" value={f.senha} onChange={set('senha')} /></label>
        {cadastro && (<label>Confirmar senha<input type="password" value={f.confirmar} onChange={set('confirmar')} /></label>)}
        <button className="btn" disabled={enviando}>{enviando ? 'Aguarde...' : cadastro ? 'Cadastrar' : 'Entrar'}</button>
        <p className="muted center">
          {cadastro ? <>Já tem conta? <Link to="/login">Entrar</Link></> : <>Não tem conta? <Link to="/cadastro">Cadastre-se</Link></>}
        </p>
      </form>
    </div>
  );
}
