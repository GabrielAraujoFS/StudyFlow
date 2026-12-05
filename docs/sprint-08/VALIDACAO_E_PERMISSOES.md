# Sprint 08 — Entrega final e revisão de regras

## Status verificável

- **Revisões implementadas no código:** permissões administrativas conferidas pelo perfil atualizado no MySQL; bloqueio da alteração do próprio perfil e prevenção da remoção do último administrador; proteção CSRF em operações mutáveis por cookie de sessão; melhorias de navegação/teclado, apresentação de mensagens e confirmação administrativa; contas de demonstração desativadas por padrão.
- **Funcionalidades já disponíveis no projeto:** cadastro/login/logout, disciplinas, atividades, disponibilidade, prioridades, planejamento, sessões, progresso, recomendações, dashboard, relatórios, pesquisa/filtros, CSV e histórico.
- **Verificação executada neste ambiente:** análise sintática de 15 arquivos JS/JSX; simulação do cliente HTTP verificando que POST envia o CSRF retornado e GET não faz requisição extra de token. Não é um teste de integração com Spring Boot/MySQL.
- **Pendente:** `mvn test`, execução real de fluxos completos, confirmação de 401/403/404, build de Vite no sistema operacional da equipe e capturas reais. **Não declarar aprovação sem preencher estes itens depois de testá-los.**

## 1. Permissões esperadas

| Recurso/ação | Sem login | ESTUDANTE | ADMIN |
|---|---|---|---|
| Login, cadastro, obtenção do token CSRF | Liberado | Liberado | Liberado |
| CRUD de disciplinas e atividades próprias | 401 | Permitido | Permitido (próprios dados) |
| Disponibilidade e planejamento próprios | 401 | Permitido | Permitido (próprios dados) |
| Dashboard, relatórios, filtros, CSV, histórico próprios | 401 | Permitido | Permitido (próprios dados) |
| Visualizar ou atualizar registros de outro estudante | 401 | 404 | 404 |
| Administração de usuários e perfis | 401 | 403 | Permitido |
| Alterar próprio perfil / remover último administrador | 401 | 403 | 400 (regra de negócio) |
| POST/PATCH/PUT/DELETE sem token CSRF | 403 | 403 | 403 |

**Nota:** após o perfil ser alterado por outro administrador, a API revê as permissões no banco. O menu da sessão aberta pode precisar de atualização da página para refletir o perfil novo, mas o endpoint administrativo já deve negar o acesso.

## 2. Roteiro funcional (preencher evidências)

1. Configure MySQL e Java 17 + Maven; execute o backend (`mvn spring-boot:run`) e o frontend (`npm install && npm run dev`). Se for usar dados de demonstração localmente, habilite `SEED_DEMO=true` **somente para a apresentação**. O padrão é `false`.
2. Crie um usuário estudante e entre. Cadastre disciplina, tarefa com prazo futuro e disponibilidade semanal. Gere planejamento, conclua sessão, abra Dashboard e Relatórios, pesquise, filtre e exporte CSV. Confira os eventos em Histórico.
3. Com o estudante, tente acessar `/admin` pela URL e `GET /api/admin/usuarios` pelo navegador/DevTools. Esperado: redirecionamento pela interface e resposta 403 da API.
4. Entre com um administrador. Confira a listagem de usuários. Altere o perfil de outra conta (sem modificar sua própria conta). Na sessão da conta alterada, recarregue e tente usar `/api/admin/usuarios`; uma conta rebaixada deve receber 403.
5. Sem sessão, acesse GET `/api/disciplinas` pela API: deve retornar 401. Com sessão e `id` de outro usuário, tente GET `/api/atividades/{id}`: deve retornar 404.
6. No DevTools > Network, confira o GET `/api/auth/csrf` antes de POST/PATCH/PUT/DELETE e o cabeçalho `X-XSRF-TOKEN` nos envios. Tente uma requisição de teste sem o token (ex.: Postman) e verifique 403, **sem alterar dados**.
7. Teste telas estreitas (DevTools > dispositivo móvel) e Tab/Shift+Tab. A primeira parada de foco deve exibir “Pular para o conteúdo”.
8. Confira no MySQL Workbench as tabelas `usuario`, `disciplina`, `atividade`, `sessao_estudo`, `disponibilidade` e `registro_operacao`. Capture as evidências.

## 3. Matriz de testes — resultados a preencher pela equipe

| ID | Teste | Resultado esperado | Obtido | Evidência |
|---|---|---|---|---|
| CT08-01 | Cadastro e autenticação | Conta criada como ESTUDANTE; login e logout | Pendente | — |
| CT08-02 | CRUD, planejamento e progresso | Fluxo acadêmico completo com persistência | Pendente | — |
| CT08-03 | Dashboard, relatórios, filtros, CSV, histórico | Dados consistentes e relativos ao usuário | Pendente | — |
| CT08-04 | Sem login acessar API protegida | HTTP 401 | Pendente | — |
| CT08-05 | Estudante acessar rota ADMIN | HTTP 403 | Pendente | — |
| CT08-06 | ADMIN listar e alterar outros perfis | Permitido, registro em histórico | Pendente | — |
| CT08-07 | Acessar atividade de outra conta | HTTP 404 | Pendente | — |
| CT08-08 | Perfil ADMIN rebaixado (sessão antiga) | Acesso admin negado após mudança | Pendente | — |
| CT08-09 | Alteração sem token CSRF | HTTP 403 | Pendente | — |
| CT08-10 | Alteração com token CSRF | Requisição aceita se autorizada e válida | Pendente | — |
| CT08-11 | Alterar próprio perfil / último ADMIN | HTTP 400 (regra de negócio) | Pendente | — |
| CT08-12 | Mobile, teclado, erros e confirmações | Navegação clara, sem perda de funcionalidades | Pendente | — |

### Comandos

```bash
cd backend
mvn test
mvn spring-boot:run
```

```bash
cd frontend
npm install
npm run build
npm run dev
```

Em PowerShell, para ativar as contas de exemplo apenas na apresentação: `$env:SEED_DEMO="true"` antes de iniciar o backend. Recomenda-se utilizar as contas de exemplo somente em ambiente local. A flag `false` **não exclui** contas anteriormente gravadas.

## 4. Alterações justificadas em relação ao planejamento

- O componente avançado de priorização permanece implementado em Java (`Planejador`), sem serviço Python/ML separado, conforme decisão registrada na Sprint 03. A proposta de priorização é atendida pelo algoritmo existente; modelos de ML externos não fazem parte desta entrega.
- A exportação é feita em CSV; PDF e XLSX ficam fora do escopo atual, pois CSV é adequado à necessidade e abre em planilhas.
- Não existe funcionalidade prometida de envio automático de relatórios por e-mail. Nenhuma deve ser marcada como entregue.

## 5. Capturas para o Word

- EV08-01: login e dashboard com dados cadastrados
- EV08-02: disciplinas, atividades e planejamento (fluxo completo)
- EV08-03: relatórios, filtros, CSV e histórico
- EV08-04: acesso negado a estudante na área administrativa (403)
- EV08-05: administração disponível ao ADMIN e alteração de perfil de outro usuário
- EV08-06: DevTools com CSRF e/ou teste sem token (403)
- EV08-07: layout móvel com navegação acessível
- EV08-08: MySQL Workbench com registros reais

## 6. Limitações

A compilação completa do backend e o teste real do aplicativo com MySQL devem ser realizados no computador da equipe. Os testes de segurança adicionados são testes unitários e não substituem os testes de integração dos papéis e da sessão. O frontend não pôde gerar build neste ambiente porque `node_modules` era oriundo do Windows e faltava o pacote nativo Linux de Rollup. Execute `npm install` no Windows após extrair o ZIP.
