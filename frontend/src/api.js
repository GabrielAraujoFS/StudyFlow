// Cliente HTTP: converte as respostas de erro da API em mensagens claras para o usuário.
export async function api(path, { method = 'GET', body } = {}) {
  let res;
  try {
    // Protege a autenticação por cookie: cada alteração exige um token CSRF válido.
    const headers = body !== undefined ? { 'Content-Type': 'application/json' } : {};
    if (!['GET', 'HEAD', 'OPTIONS'].includes(method.toUpperCase())) {
      const tokenResponse = await fetch('/api/auth/csrf', { credentials: 'same-origin' });
      if (!tokenResponse.ok) throw new Error('Não foi possível validar a sessão. Atualize a página e tente novamente.');
      const csrf = await tokenResponse.json();
      headers[csrf.headerName] = csrf.token;
    }
    res = await fetch('/api' + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
      credentials: 'same-origin',
    });
  } catch (erro) {
    if (erro?.message?.startsWith('Não foi possível validar')) throw erro;
    throw new Error('Não foi possível conectar ao servidor. Verifique se o backend está em execução.');
  }
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    if (res.status === 401 && !path.startsWith('/auth/login') && !path.startsWith('/auth/me')) {
      window.dispatchEvent(new Event('sf-unauthorized'));
    }
    let msg = data?.erro;
    if (data?.campos) msg = `${msg} ${Object.values(data.campos).join(' ')}`;
    if (!msg && res.status === 403) msg = 'Você não tem permissão para acessar este recurso.';
    if (!msg && res.status === 401) msg = 'Sessão expirada. Faça login novamente.';
    const err = new Error(msg || `Erro inesperado (${res.status}).`);
    err.status = res.status;
    throw err;
  }
  return data;
}

export const fmtData = (iso) => (iso ? iso.split('-').reverse().join('/') : '');
export const DIAS = ['Segunda', 'Terça', 'Quarta', 'Quinta', 'Sexta', 'Sábado', 'Domingo'];
export const fmtMin = (m) => (m >= 60 ? `${Math.floor(m / 60)}h${m % 60 ? String(m % 60).padStart(2, '0') : ''}` : `${m} min`);
