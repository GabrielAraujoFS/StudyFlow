import { test } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { query, filtrosIniciais } from '../src/filtros.js';

const app = readFileSync(new URL('../src/App.jsx', import.meta.url), 'utf8');

const rotas = ['/login', '/cadastro', '/', '/disciplinas', '/atividades',
  '/disponibilidade', '/planejamento', '/relatorios', '/historico', '/admin'];

test('filtros produzem a mesma query para todas as telas', () => {
  const params = new URLSearchParams(query({ busca:'Banco de Dados', disciplinaId: 3,
    tipo:'PROVA', situacao:'CONCLUIDA', inicio:'2026-11-01', fim:'2026-11-30' }).slice(1));
  assert.equal(params.get('busca'),'Banco de Dados');
  assert.equal(params.get('disciplinaId'),'3');
  assert.equal(params.get('tipo'),'PROVA');
  assert.equal(params.get('situacao'),'CONCLUIDA');
  assert.equal(params.get('inicio'),'2026-11-01');
  assert.equal(params.get('fim'),'2026-11-30');
});

test('parâmetros opcionais vazios não são enviados', () => {
  const params = new URLSearchParams(query(filtrosIniciais).slice(1));
  assert.equal(params.size, 1);
  assert.equal(params.get('situacao'),'TODAS');
});

test('rotas de login, módulos, relatórios e histórico estão registradas', () => {
  for (const path of rotas) {
    assert.ok(app.includes(`path="${path}"`), `Rota ausente: ${path}`);
  }
});

test('administração possui proteção por perfil no roteamento', () => {
  assert.match(app, /<Protegida admin\s*\/>/);
  assert.match(app, /user\.perfil === 'ADMIN' && <NavLink to="\/admin"/);
});

test('navegação geral inclui áreas acadêmicas e de acompanhamento', () => {
  for (const path of rotas.slice(3, 9)) {
    assert.ok(app.includes(`<NavLink to="${path}">`), `Menu sem ${path}`);
  }
});
