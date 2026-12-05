# StudyFlow — Documentação da API REST

**Versão de referência:** Release Candidate da Sprint 10  
**Base URL local:** `http://localhost:8080`  
**Formato:** JSON (`application/json`), exceto exportações CSV.  
**Datas:** `AAAA-MM-DD` (ISO 8601).  
**Autenticação:** sessão HTTP por cookie; não utiliza Bearer token.

## 1. Autenticação, sessão e proteção CSRF

As rotas de cadastro, login e obtenção do token CSRF são públicas. As demais rotas `/api/**` exigem sessão autenticada. As rotas `/api/admin/**` exigem perfil `ADMIN`, consultado no banco de dados no momento da autorização.

Para qualquer operação que altere dados (`POST`, `PUT`, `PATCH` ou `DELETE`):

1. Faça `GET /api/auth/csrf` com `credentials: same-origin`.
2. A resposta contém `token` e `headerName`; o servidor também mantém o cookie CSRF.
3. Envie o token no cabeçalho cujo nome foi retornado em `headerName` e mantenha o cookie de sessão nas chamadas seguintes.

O cliente React já executa esse fluxo automaticamente em `frontend/src/api.js`.

### Resposta do token CSRF

```json
{
  "token": "<token-csrf>",
  "headerName": "X-XSRF-TOKEN"
}
```

### Resposta de usuário

```json
{
  "id": 12,
  "nome": "Estudante Exemplo",
  "email": "aluno@exemplo.com",
  "perfil": "ESTUDANTE",
  "criadoEm": "2026-12-04T18:00:00"
}
```

A resposta não expõe a senha nem o hash armazenado.

## 2. Endpoints

### 2.1 Autenticação — `/api/auth`

| Método | Rota | Entrada | Resposta de sucesso | Acesso |
|---|---|---|---|---|
| GET | `/api/auth/csrf` | — | `200`; `{token, headerName}` | Público |
| POST | `/api/auth/register` | `{nome, email, senha}` | `201`; usuário criado com perfil `ESTUDANTE` | Público + CSRF |
| POST | `/api/auth/login` | `{email, senha}` | `200`; usuário e cookie de sessão | Público + CSRF |
| POST | `/api/auth/logout` | — | `204`; sessão invalidada | Autenticado + CSRF |
| GET | `/api/auth/me` | — | `200`; usuário da sessão | Autenticado |

**Validações do cadastro:** nome obrigatório (até 100 caracteres); e-mail obrigatório, válido, até 150 caracteres e único; senha obrigatória, de 6 a 72 caracteres. O cadastro público sempre define `ESTUDANTE`.

Exemplo de cadastro/login:

```http
POST /api/auth/register
Content-Type: application/json
X-XSRF-TOKEN: <token-retornado-pelo-endpoint-csrf>

{"nome":"Estudante Exemplo","email":"aluno@exemplo.com","senha":"senha123"}
```

```http
POST /api/auth/login
Content-Type: application/json
X-XSRF-TOKEN: <token-retornado-pelo-endpoint-csrf>

{"email":"aluno@exemplo.com","senha":"senha123"}
```

### 2.2 Disciplinas — `/api/disciplinas`

| Método | Rota | Entrada | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/disciplinas` | — | `200`; lista do usuário autenticado |
| GET | `/api/disciplinas/{id}` | ID na rota | `200`; disciplina |
| POST | `/api/disciplinas` | `{nome, dificuldade, desempenho}` | `201`; disciplina criada |
| PUT | `/api/disciplinas/{id}` | Mesmo corpo do POST | `200`; disciplina atualizada |
| DELETE | `/api/disciplinas/{id}` | ID na rota | `204`; removida |

**Regras:** `nome` obrigatório, máximo 100 caracteres e sem duplicidade para o mesmo usuário; `dificuldade` entre 1 e 5; `desempenho` entre 0 e 10. A consulta e a alteração são limitadas ao proprietário. A exclusão de disciplina também remove suas atividades e sessões relacionadas, conforme as relações configuradas.

Exemplo:

```json
{"nome":"Banco de Dados","dificuldade":4,"desempenho":7.5}
```

### 2.3 Atividades — `/api/atividades`

| Método | Rota | Entrada | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/atividades` | Filtros opcionais na query | `200`; lista filtrada |
| GET | `/api/atividades/{id}` | ID na rota | `200`; atividade |
| POST | `/api/atividades` | Corpo de atividade | `201`; atividade criada |
| PUT | `/api/atividades/{id}` | Corpo de atividade | `200`; atividade atualizada |
| PATCH | `/api/atividades/{id}/concluida?valor=true` | `valor` opcional (padrão `true`) | `200`; atividade atualizada |
| DELETE | `/api/atividades/{id}` | ID na rota | `204`; removida |

Corpo de criação/edição:

```json
{
  "disciplinaId": 3,
  "titulo": "Revisão para a prova",
  "tipo": "PROVA",
  "descricao": "Revisar os conteúdos da unidade.",
  "prazo": "2026-12-15",
  "tempoEstimadoMin": 120,
  "dificuldade": 4
}
```

**Campos e regras:** `disciplinaId` deve pertencer ao usuário autenticado; `titulo` obrigatório, até 150 caracteres; `tipo` em `PROVA`, `TRABALHO`, `TAREFA` ou `OUTRO`; `descricao` opcional, até 1000 caracteres; `prazo` obrigatório e não pode ser anterior à data atual ao criar; `tempoEstimadoMin` inteiro entre 15 e 6000; `dificuldade` entre 1 e 5.

Filtros disponíveis no `GET /api/atividades`:

| Parâmetro | Tipo | Valores / significado |
|---|---|---|
| `busca` | texto | Busca por título, descrição ou nome da disciplina |
| `disciplinaId` | inteiro | ID de disciplina do usuário |
| `tipo` | enum | `PROVA`, `TRABALHO`, `TAREFA`, `OUTRO` |
| `situacao` | enum | `TODAS` (padrão), `PENDENTE`, `CONCLUIDA`, `ATRASADA` |
| `inicio` | data | Data inicial do prazo, `AAAA-MM-DD` |
| `fim` | data | Data final do prazo, `AAAA-MM-DD` |

Exemplo: `GET /api/atividades?busca=Banco&tipo=PROVA&situacao=PENDENTE&inicio=2026-12-01&fim=2026-12-31`.

### 2.4 Disponibilidade — `/api/disponibilidade`

| Método | Rota | Entrada | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/disponibilidade` | — | `200`; sete dias, de segunda a domingo |
| PUT | `/api/disponibilidade` | `{itens:[{diaSemana,minutosDisponiveis}]}` | `200`; disponibilidade atualizada |

Exemplo:

```json
{
  "itens": [
    {"diaSemana": 1, "minutosDisponiveis": 90},
    {"diaSemana": 2, "minutosDisponiveis": 120},
    {"diaSemana": 3, "minutosDisponiveis": 0}
  ]
}
```

`diaSemana` aceita 1 a 7 (1 = segunda; 7 = domingo); `minutosDisponiveis` aceita 0 a 1440. Não são permitidos dias repetidos no mesmo envio. O GET completa os dias sem cadastro com zero minutos.

### 2.5 Planejamento, sessões e progresso — `/api`

| Método | Rota | Entrada | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/planejamento/prioridades` | — | `200`; ranking das atividades pendentes |
| POST | `/api/planejamento/gerar` | — | `200`; `{sessoes, avisos}` |
| GET | `/api/planejamento` | — | `200`; sessões do usuário |
| PATCH | `/api/sessoes/{id}/concluir` | Corpo opcional `{minutosRealizados}` | `200`; sessão concluída |
| GET | `/api/progresso` | — | `200`; indicadores gerais e por disciplina |
| GET | `/api/recomendacoes` | — | `200`; lista de recomendações em texto |

O planejamento exige disponibilidade semanal maior que zero e ao menos uma atividade pendente. A geração substitui sessões ainda pendentes do usuário e mantém sessões já concluídas. Ao concluir uma sessão, `minutosRealizados` pode ser informado entre 0 e 1440; se omitido, é usado o tempo planejado. Ao atingir o tempo estimado acumulado, a atividade é concluída automaticamente.

Exemplo de conclusão:

```json
{"minutosRealizados": 75}
```

### 2.6 Relatórios, dashboard e exportação — `/api/relatorios`

| Método | Rota | Entrada | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/relatorios` | Mesmos filtros do GET de atividades | `200`; indicadores, resumos, atividades e sessões |
| GET | `/api/relatorios/exportar.csv` | `formato=atividades` ou `formato=sessoes`, mais filtros opcionais | `200`; arquivo CSV UTF-8 |

O relatório contém totais de atividades, concluídas, pendentes e atrasadas; totais de sessões; minutos planejados e realizados; resumo por disciplina; distribuição por tipo; série dos últimos sete dias; listagens de atividades e sessões.

O CSV usa UTF-8 com BOM, separador `;`, aspas para campos e proteção contra fórmulas em células. O nome do arquivo é `studyflow-atividades.csv` ou `studyflow-sessoes.csv`. Os filtros aplicados também são usados na exportação.

### 2.7 Histórico — `/api/historico`

| Método | Rota | Entrada | Resposta de sucesso |
|---|---|---|---|
| GET | `/api/historico` | `busca`, `acao`, `inicio`, `fim` opcionais | `200`; registros de operações do usuário |

O histórico registra operações relevantes, como criação, edição, exclusão, conclusão, reabertura, geração de planejamento e alterações administrativas. O retorno é isolado por usuário e limitado a até 500 registros, conforme a consulta do serviço.

Exemplo: `GET /api/historico?acao=CRIAR&inicio=2026-12-01&fim=2026-12-31`.

### 2.8 Administração — `/api/admin`

| Método | Rota | Entrada | Resposta de sucesso | Acesso |
|---|---|---|---|---|
| GET | `/api/admin/usuarios` | — | `200`; lista de usuários sem senha | `ADMIN` |
| PATCH | `/api/admin/usuarios/{id}/perfil` | `{perfil:"ESTUDANTE"}` ou `{perfil:"ADMIN"}` | `200`; usuário atualizado | `ADMIN` |

Não é permitido alterar o próprio perfil nem remover o último administrador ativo. A autorização consulta o perfil atual no banco, evitando depender somente do perfil armazenado na sessão.

## 3. Formato das respostas de erro

O tratamento centralizado retorna JSON. Os formatos mais comuns são:

```json
{"erro":"E-mail ou senha incorretos."}
```

```json
{
  "erro":"Dados inválidos. Corrija os campos e tente novamente.",
  "campos":{"email":"Informe um e-mail válido."}
}
```

| HTTP | Situação comum |
|---|---|
| 400 | Validação de campo, parâmetro inválido ou regra de negócio |
| 401 | Sessão ausente/inválida ou credenciais incorretas |
| 403 | Usuário autenticado sem permissão administrativa |
| 404 | Registro não encontrado ou não pertencente ao usuário |
| 409 | Conflito de integridade no banco de dados |
| 500 | Erro interno não tratado |

## 4. Exemplo de sequência de integração

1. `GET /api/auth/csrf` para obter token CSRF.
2. `POST /api/auth/login` enviando e-mail e senha; preservar o cookie de sessão.
3. `GET /api/auth/me` para confirmar a sessão.
4. `POST /api/disciplinas` para criar uma disciplina.
5. `POST /api/atividades` para criar uma atividade vinculada à disciplina.
6. `PUT /api/disponibilidade` para informar os minutos disponíveis.
7. `POST /api/planejamento/gerar` para gerar sessões.
8. `GET /api/relatorios` e `GET /api/historico` para consultar resultados e operações.
9. `POST /api/auth/logout` para encerrar a sessão.

## 5. Arquivo OpenAPI

O arquivo [`openapi.yaml`](openapi.yaml) apresenta a especificação OpenAPI 3.1 para consulta e importação em ferramentas compatíveis. A documentação textual deste arquivo descreve também regras de negócio e exemplos que complementam a especificação.
