# Organização do GitHub - StudyFlow

**Repositório informado:** https://github.com/GabrielAraujoFS/StudyFlow

## Estado verificado

Em 04/12/2026, a página pública do repositório informava que o repositório estava vazio. Esta preparação foi feita localmente; não houve publicação remota nem criação de commits.

## Estrutura que deve ser publicada

- `README.md` - objetivo, integrantes, pré-requisitos e execução.
- `backend/` - código Java, `pom.xml`, configuração e testes.
- `frontend/` - código React, `package.json`, `package-lock.json` e testes.
- `database/schema.sql` - definição do banco e das tabelas.
- `docs/api/` - documentação textual e OpenAPI.
- `docs/database/` - modelo e regras de persistência.
- `docs/entrega-final/` - manuais, documentação e diagramas.
- `docs/sprint-*/` - registros produzidos durante as Sprints.
- `scripts/` - scripts de apoio e regressão.

## Antes do commit

1. Rode `git status --short` e confira os arquivos preparados.
2. Não inclua `.env`, senhas, tokens, dumps com dados pessoais, `node_modules/`, `target/`, `dist/`, logs ou backups.
3. Confira `.gitignore` e rode `git diff --check`.
4. Revise se o README e os manuais não contêm credenciais reais.

## Publicação inicial

Execute na pasta raiz do projeto depois de ter permissão de escrita no repositório: 

```bash
git init
git add .
git commit -m "chore: prepare StudyFlow final delivery"
git branch -M main
git remote add origin https://github.com/GabrielAraujoFS/StudyFlow.git
git push -u origin main
```

Se já existir `.git`, não repita `git init` nem crie um segundo remoto; confira `git remote -v`, `git status` e o histórico antes de enviar.

## Histórico de commits sugerido

- `docs: add user and technical manuals`
- `fix: remove default database password`
- `chore: update gitignore for local secrets and build artifacts`
- `docs: consolidate final project documentation`

Os exemplos são sugestões de mensagens. Não representam commits que já tenham sido realizados.
