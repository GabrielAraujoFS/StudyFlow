# StudyFlow — Organização e Planejamento de Estudos

**Grupo 38 · Fábrica de Software + Tópicos Integrados · UNINASSAU Recife · Turma 8NB · Semestre 2026.2**

O StudyFlow é uma aplicação web para organização acadêmica. O estudante cadastra disciplinas e atividades, informa sua disponibilidade semanal e recebe um planejamento de estudo priorizado por prazo, dificuldade, desempenho e tempo estimado. O sistema também oferece acompanhamento do progresso, dashboard, relatórios, filtros, exportação CSV e histórico de operações.

## Objetivo

Centralizar a organização de estudos e apoiar o estudante na definição de prioridades, distribuição do tempo e acompanhamento de tarefas acadêmicas.

## Funcionalidades

- Cadastro, login e encerramento de sessão.
- Perfis `ESTUDANTE` e `ADMIN`, com autorização administrativa no backend.
- CRUD de disciplinas e atividades.
- Cadastro da disponibilidade semanal.
- Priorização de atividades e geração de sessões de estudo.
- Conclusão de sessões e acompanhamento de progresso.
- Dashboard com indicadores reais do usuário autenticado.
- Relatórios, pesquisa e filtros por texto, disciplina, tipo, situação e período.
- Exportação CSV de atividades ou sessões.
- Histórico de operações por usuário.

## Tecnologias

| Camada | Tecnologia | Responsabilidade |
|---|---|---|
| Frontend | React 18, Vite, React Router | Interface, formulários e navegação |
| Backend | Java 17, Spring Boot 3.3 | API REST e regras de negócio |
| Segurança | Spring Security, sessão HTTP, BCrypt, CSRF | Autenticação, proteção e autorização |
| Persistência | Spring Data JPA / Hibernate | Mapeamento e acesso aos dados |
| Banco de dados | MySQL 8+ / InnoDB | Persistência relacional |
| Testes | JUnit e Node.js Test Runner | Testes automatizados de backend e frontend |

## Requisitos para execução

- Java 17 ou superior.
- Maven 3.9 ou superior.
- Node.js 18 ou superior e npm.
- MySQL 8 ou superior.
- MySQL Workbench (recomendado para executar e inspecionar o schema).

## Instalação e configuração

### 1. Obter o projeto

```bash
git clone https://github.com/GabrielAraujoFS/StudyFlow.git
cd StudyFlow
```

Se estiver usando o pacote ZIP, extraia a pasta `studyflow` e abra o terminal dentro dela.

### 2. Configurar o banco de dados

1. Inicie o servidor MySQL.
2. Abra o MySQL Workbench e conecte-se ao servidor local.
3. Abra `database/schema.sql` e execute o script.
4. O script cria o banco `studyflow` e as seis tabelas. A instrução `DROP DATABASE` permanece comentada para evitar apagar dados existentes.
5. Confira a estrutura com `SHOW TABLES;`.

A aplicação lê as configurações abaixo. Os valores entre `${...:...}` são os padrões locais definidos em `backend/src/main/resources/application.properties`. A senha não possui valor padrão; configure-a no ambiente local quando necessária:

| Variável | Padrão | Uso |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/studyflow?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Recife` | URL de conexão |
| `DB_USER` | `root` | Usuário MySQL |
| `DB_PASSWORD` | vazio | Senha do MySQL. Defina localmente quando o servidor exigir senha; não mantenha credenciais no código ou no Git |
| `SEED_DEMO` | `false` | Habilita contas e dados de demonstração apenas quando `true` |

**Windows PowerShell:**

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="sua_senha"
$env:SEED_DEMO="false"
```

**Linux/macOS:**

```bash
export DB_USER=root
export DB_PASSWORD='sua_senha'
export SEED_DEMO=false
```

Não publique credenciais reais ou contas de demonstração em repositórios públicos. O seeder não é ativado por padrão.

### 3. Executar o backend

Em um terminal, a partir da raiz do projeto:

```bash
cd backend
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

### 4. Executar o frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`.

### 5. Contas de demonstração (opcional)

Somente se `SEED_DEMO=true` tiver sido definido antes de iniciar o backend:

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | `admin@studyflow.com` | `admin123` |
| Estudante | `aluno@studyflow.com` | `aluno123` |

Essas credenciais destinam-se exclusivamente a demonstração local. Em uso real, mantenha `SEED_DEMO=false` e utilize contas próprias.

## Testes e build

Frontend (Node.js nativo, sem framework de testes externo):

```bash
cd frontend
npm test
npm run build
```

Backend:

```bash
cd backend
mvn test
```

Os testes devem ser executados após configurar as dependências e o banco. Não considere um teste aprovado sem executar o comando e conferir o resultado.

## API REST

A API usa sessão HTTP por cookie. As operações de escrita exigem token CSRF obtido em `GET /api/auth/csrf`; o cliente React trata esse fluxo automaticamente.

| Método | Rota | Descrição | Acesso |
|---|---|---|---|
| GET/POST | `/api/auth/csrf`, `/api/auth/register` | Token CSRF e cadastro | Público |
| POST/GET | `/api/auth/login`, `/api/auth/me` | Login e usuário atual | Login público; `/me` autenticado |
| POST | `/api/auth/logout` | Encerrar sessão | Autenticado |
| GET/POST | `/api/disciplinas` | Listar e cadastrar disciplinas | Autenticado |
| GET/PUT/DELETE | `/api/disciplinas/{id}` | Consultar, editar e excluir disciplina | Autenticado |
| GET/POST | `/api/atividades` | Pesquisar e cadastrar atividades | Autenticado |
| GET/PUT/DELETE | `/api/atividades/{id}` | Consultar, editar e excluir atividade | Autenticado |
| PATCH | `/api/atividades/{id}/concluida` | Concluir ou reabrir atividade | Autenticado |
| GET/PUT | `/api/disponibilidade` | Consultar e salvar disponibilidade | Autenticado |
| GET/POST | `/api/planejamento`, `/api/planejamento/gerar` | Consultar e gerar planejamento | Autenticado |
| GET | `/api/planejamento/prioridades`, `/api/progresso`, `/api/recomendacoes` | Prioridades, progresso e recomendações | Autenticado |
| PATCH | `/api/sessoes/{id}/concluir` | Concluir sessão de estudo | Autenticado |
| GET | `/api/relatorios` | Relatório consolidado | Autenticado |
| GET | `/api/relatorios/exportar.csv` | Exportar atividades ou sessões | Autenticado |
| GET | `/api/historico` | Histórico de operações | Autenticado |
| GET/PATCH | `/api/admin/usuarios` e `/api/admin/usuarios/{id}/perfil` | Administração de usuários e perfis | ADMIN |

Documentação completa com parâmetros, exemplos, payloads, respostas e regras de negócio: [`docs/api/API.md`](docs/api/API.md). Especificação OpenAPI 3.1: [`docs/api/openapi.yaml`](docs/api/openapi.yaml).

## Banco de dados

O script `database/schema.sql` cria as tabelas `usuario`, `disciplina`, `atividade`, `sessao_estudo`, `disponibilidade` e `registro_operacao`. A documentação de chaves primárias/estrangeiras, restrições, relacionamentos e consultas de inspeção está em [`docs/database/ESTRUTURA.md`](docs/database/ESTRUTURA.md).

## Estrutura do projeto

```text
studyflow/
├── backend/
│   └── src/main/java/com/studyflow/
│       ├── config/       # Segurança, sessão e usuário atual
│       ├── controller/   # Endpoints REST
│       ├── dto/          # Contratos de entrada e saída
│       ├── exception/    # Tratamento centralizado de erros
│       ├── model/        # Entidades JPA
│       ├── repository/   # Persistência
│       └── service/      # Regras de negócio e planejamento
├── frontend/
│   ├── src/components/  # Componentes reutilizáveis
│   ├── src/pages/       # Telas do sistema
│   └── tests/           # Testes Node.js
├── database/
│   └── schema.sql
├── docs/
│   ├── api/             # API.md e OpenAPI
│   ├── database/        # Estrutura do banco
│   ├── sprint-06/       # Implementação do dashboard e relatórios
│   ├── sprint-08/       # Validação de permissões e usabilidade
│   ├── sprint-09/       # Testes e correções
│   └── sprint-10/       # Release Candidate
├── scripts/
└── README.md
```

## Identificação da equipe

- José Denilson Moreira dos Santos Júnior
- Gabriel Araújo Farias de Santana
- João Gunttemberg de Almeida Coimbra
- Rodolpho Dihego Freire da Rocha Filho

**Grupo:** 38 · **Turma:** 8NB · **Instituição:** UNINASSAU Recife.  
**Repositório informado:** https://github.com/GabrielAraujoFS/StudyFlow

## Documentação da entrega final

Os manuais e os registros finais ficam em `docs/entrega-final/`: Manual do Usuário, Manual Técnico, arquitetura, modelo de dados, revisão de código e guia de publicação no GitHub. As telas incluídas no Manual do Usuário são esquemáticas e estão identificadas como ilustrações; substitua-as por capturas reais após a homologação no navegador.

## Release Candidate — Sprint 10

A versão candidata consolida as funcionalidades e documentação descritas neste README. A homologação final exige que a equipe execute `mvn test`, `npm test`, `npm run build`, valide a conexão real com MySQL e percorra os principais fluxos no navegador. Os resultados obtidos e as pendências devem ser registrados em [`docs/sprint-10/RELEASE_CANDIDATE.md`](docs/sprint-10/RELEASE_CANDIDATE.md).

## Estado das verificações nesta preparação

- `node --test tests/*.test.mjs`: **5 testes aprovados**.
- Compilação direta do `Planejador.java` e execução de `PlanejadorRegression`: **3 verificações aprovadas**.
- `mvn test`: **não executado nesta preparação** (Maven não disponível no ambiente).
- `npm run build`: **não confirmado nesta preparação** (a instalação das dependências não foi concluída no tempo disponível).
- Integração com MySQL e homologação visual no navegador: **pendentes de execução pela equipe**.

