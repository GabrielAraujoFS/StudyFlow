# Sprint 09 — Testes, correções e documentação

Projeto **StudyFlow** · Grupo 38 · Turma 8NB · UNINASSAU, Recife · 2026.2

## 1. Testes automatizados presentes

- `backend/src/test/java/com/studyflow/controller/AutenticacaoSprint09Test.java`: cadastro, e-mail duplicado, senha incorreta, logout.
- `backend/src/test/java/com/studyflow/controller/FluxosFuncionaisSprint09Test.java`: operações em disciplinas/atividades, prazos vencidos, usuário proprietário, conclusão e disponibilidade repetida.
- `backend/src/test/java/com/studyflow/controller/ValidacoesSprint09Test.java`: validações de cadastro, disciplina, atividade, disponibilidade e conclusão de sessão.
- `backend/src/test/java/com/studyflow/service/PlanejamentoSprint09Test.java`: planejamento sem disponibilidade/atividades e acesso à sessão de outro estudante.
- Testes anteriores: `PlanejadorTest`, `ConsultaServiceTest`, `RelatorioControllerTest`, `PermissoesEFluxosTest`. `RelatorioControllerTest` ganhou cenário de CSV com espaços antes de fórmula.
- `frontend/tests/filtros-e-navegacao.test.mjs`: geração de filtros, rotas registradas, links de menu e proteção estrutural da área administrativa.

**Limites de comprovação:** os testes Node foram executados localmente. Sem Maven e MySQL nesta preparação, os testes JUnit, testes HTTP com Spring Boot e os cenários de interface precisam ser executados no ambiente da equipe. A verificação de rotas em Node é estrutural, não substitui teste interativo em navegador.

## 2. Registro de bugs e correções

| ID | Problema detectado pela revisão do código | Correção | Verificação / situação |
|---|---|---|---|
| BUG09-01 | Um item `null` poderia atravessar a validação em cascata na lista de disponibilidade e provocar erro interno. | `@NotNull` no elemento da lista de `DisponibilidadeRequest`. | Teste JUnit adicionado; aguarda execução Maven. |
| BUG09-02 | Conteúdo CSV com espaços antes de `=`/`+`/`-`/`@` podia não ser neutralizado. | Inspeção do primeiro caractere não branco antes da exportação; prefixo de proteção. | Teste JUnit adicionado; aguarda execução Maven/Excel. |
| BUG09-03 | A tela de atividades impedia apenas tempo estimado abaixo de 15 minutos, mas não acima de 6000 nem valores fracionários. | Validação local de inteiro entre 15 e 6000, coerente com a API. | Revisão de código; confirmar em navegador. |
| BUG09-04 | A tela de disponibilidade podia enviar minutos fracionários ao backend. | Validação local de inteiros entre 0 e 1440, antes da requisição. | Revisão de código; confirmar em navegador. |

Esses itens são achados de **análise de código**, não defeitos reproduzidos em um servidor integrado. Registrar como aprovado/reprovado somente após testes reais da equipe.

## 3. Matriz de testes manuais a executar

Preencher para cada caso: **data**, **usuário/perfil**, **resultado obtido**, **status** e **print**.

| ID | Módulo / ação | Resultado esperado | Status |
|---|---|---|---|
| TF09-01 | Cadastrar usuário com dados válidos | Conta ESTUDANTE criada, login possível | Pendente |
| TF09-02 | Cadastro com e-mail repetido | HTTP 400 e mensagem clara | Pendente |
| TF09-03 | Login com senha incorreta | HTTP 401 sem entrar | Pendente |
| TF09-04 | Logout e acesso à tela protegida | Redireciona para login | Pendente |
| TF09-05 | Disciplina: criar, consultar, editar, excluir | Operações persistem no MySQL | Pendente |
| TF09-06 | Disciplina com nome repetido | Rejeição e mensagem clara | Pendente |
| TF09-07 | Atividade: criar, consultar, editar e excluir | Operações persistem no MySQL e no histórico | Pendente |
| TF09-08 | Atividade com prazo passado | Rejeição no cadastro | Pendente |
| TF09-09 | Atividade com tempo 14, 6001 ou 1,5 min | Rejeição antes/depois da API | Pendente |
| TF09-10 | Concluir/reabrir atividade | Status muda e histórico registra operação | Pendente |
| TF09-11 | Disponibilidade válida | Salva 7 dias e total semanal | Pendente |
| TF09-12 | Disponibilidade com minutos negativos, acima de 1440 ou decimais | Entrada rejeitada com mensagem | Pendente |
| TF09-13 | Gerar plano sem disponibilidade | Erro compreensível | Pendente |
| TF09-14 | Gerar plano com atividade e disponibilidade | Sessões coerentes com prazo e minutos | Pendente |
| TF09-15 | Concluir sessão de estudo | Tempo realizado aparece em progresso | Pendente |
| TF09-16 | Dashboard e relatórios | Indicadores refletem dados cadastrados | Pendente |
| TF09-17 | Pesquisa e filtros | Exibe registros correspondentes aos critérios | Pendente |
| TF09-18 | Período invertido | Erro de validação | Pendente |
| TF09-19 | Exportar CSV | CSV abre sem fórmulas executadas, filtros respeitados | Pendente |
| TF09-20 | Histórico de operações | Eventos do usuário com data/hora e descrição | Pendente |
| TF09-21 | Acesso do estudante à administração | Sem menu; API retorna 403 | Pendente |
| TF09-22 | Acesso sem login às rotas protegidas | HTTP 401, interface redireciona | Pendente |
| TF09-23 | Estudante A acessa recurso de B | HTTP 404, sem vazamento | Pendente |
| TN09-01 | Login → Início → Disciplinas → Atividades | Navegação sem link quebrado | Pendente |
| TN09-02 | Disponibilidade → Planejamento → Dashboard | Fluxo contínuo e dados refletidos | Pendente |
| TN09-03 | Relatórios → CSV → Histórico | Abre as telas e baixa arquivo | Pendente |
| TN09-04 | URL desconhecida `/inexistente` | Redireciona à rota padrão ou login | Pendente |
| TN09-05 | Atualizar `/admin` sem permissão | Volta à página inicial e API nega acesso | Pendente |
| TN09-06 | Largura de celular e navegação por teclado | Conteúdo acessível e menu navegável | Pendente |

## 4. Execução no computador da equipe

No terminal 1:

```powershell
cd studyflow\backend
mvn test
mvn spring-boot:run
```

No terminal 2:

```powershell
cd studyflow\frontend
npm install
npm test
npm run build
npm run dev
```

Acesse `http://localhost:5173`. Antes de iniciar, configure `DB_USER`, `DB_PASSWORD` e MySQL 8+. Use `SEED_DEMO=true` **somente no ambiente acadêmico local** caso necessite de contas de demonstração. Para testar permissões, utilize contas ESTUDANTE e ADMIN distintas.

## 5. Capturas e evidências sugeridas

1. Tela de login: credenciais inválidas e mensagem exibida.
2. Disciplina e atividade: antes/depois da alteração, resultados no MySQL.
3. Formulários: validação de dados inválidos e campos obrigatórios.
4. Planejamento: sessões antes/depois de concluir e dashboard atualizado.
5. Relatórios, filtros, CSV aberto no Excel/LibreOffice e histórico.
6. Área administrativa com perfil ADMIN e tentativa negada no perfil ESTUDANTE.
7. Terminais exibindo resultado do `mvn test`, `npm test` e `npm run build`.

Insira as capturas **reais** e o número dos testes executados na Sprint 09 do Word. Não usar imagens fictícias como comprovação.

## 6. Arquitetura e documentação atualizadas

- **Arquitetura mantida:** React 18 + Vite → API Spring Boot 3.3 → Spring Data JPA → MySQL 8+; algoritmo de priorização em Java (`Planejador`).
- **Entidades:** `usuario`, `disciplina`, `atividade`, `disponibilidade`, `sessao_estudo` e `registro_operacao`.
- **Requisitos:** RF01–RF12 da fase inicial; RF13–RF18 para dashboard, relatórios, pesquisa, filtros, exportação e histórico.
- **Permissões:** ESTUDANTE e ADMIN, autenticação por sessão, validação no backend; token CSRF em requisições de alteração.
- **Mudanças na Sprint 09:** validações mais estritas em DTO/frontend e tratamento preventivo do CSV. Não há mudança do modelo relacional nem da arquitetura geral.
- **Limites de entrega:** não afirmar homologação integral sem execução e registro das evidências. Os casos pendentes estão registrados acima para a equipe concluir.
