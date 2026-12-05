# StudyFlow — Estrutura final do banco de dados

**SGBD de referência:** MySQL 8+  
**Banco:** `studyflow`  
**Script de referência:** `database/schema.sql`  
**Engine:** InnoDB  
**Codificação:** `utf8mb4` / `utf8mb4_unicode_ci`.

## 1. Entidades e finalidade

| Tabela | Finalidade | Chave primária | Relações principais |
|---|---|---|---|
| `usuario` | Contas, credenciais em hash e perfil | `id` | Um usuário possui disciplinas, disponibilidade e registros de operação |
| `disciplina` | Disciplinas acadêmicas do usuário | `id` | `usuario_id` → `usuario.id` |
| `atividade` | Provas, trabalhos, tarefas e outros itens | `id` | `disciplina_id` → `disciplina.id` |
| `sessao_estudo` | Blocos planejados e realizados | `id` | `atividade_id` → `atividade.id` |
| `disponibilidade` | Minutos disponíveis por dia da semana | `id` | `usuario_id` → `usuario.id` |
| `registro_operacao` | Histórico/auditoria de ações relevantes | `id` | `usuario_id` → `usuario.id` |

## 2. Relacionamentos

```text
usuario 1 ─── N disciplina 1 ─── N atividade 1 ─── N sessao_estudo
   │
   ├── 1 ─── N disponibilidade
   └── 1 ─── N registro_operacao
```

Atividades e sessões pertencem ao usuário indiretamente por meio da disciplina e da atividade. As consultas do backend percorrem esses relacionamentos e filtram pelo usuário autenticado. Não existe coluna `usuario_id` diretamente em `atividade` ou `sessao_estudo` no esquema atual.

## 3. Integridade e restrições

- `usuario.email` é único; `perfil` aceita `ESTUDANTE` ou `ADMIN`.
- `disciplina.usuario_id` é chave estrangeira; dificuldade entre 1 e 5; desempenho entre 0 e 10.
- `atividade.disciplina_id` é chave estrangeira; tipo em `PROVA`, `TRABALHO`, `TAREFA` ou `OUTRO`; tempo estimado positivo no banco e limitado a 15–6000 minutos pela API; dificuldade entre 1 e 5.
- `sessao_estudo.atividade_id` é chave estrangeira; minutos planejados positivos e realizados não negativos.
- `disponibilidade` possui unicidade composta por `(usuario_id, dia_semana)`; dia de 1 a 7 e minutos de 0 a 1440.
- `registro_operacao` preserva a descrição da operação e tem índice por `(usuario_id, criado_em)` para consulta do histórico.
- As relações de disciplina, atividade e sessão usam exclusão em cascata para registros dependentes. O histórico é mantido separadamente, embora os logs do usuário sejam removidos se a própria conta for excluída.

## 4. Como criar/atualizar sem apagar dados

1. Faça backup do banco antes de alterações estruturais.
2. No MySQL Workbench, conecte-se ao servidor e abra `database/schema.sql`.
3. Execute o script com a linha `DROP DATABASE` ainda comentada.
4. A aplicação usa `spring.jpa.hibernate.ddl-auto=update` para completar entidades ausentes; o script SQL continua sendo a referência versionada.
5. Não descomente `DROP DATABASE IF EXISTS studyflow` em um banco com dados que precisam ser preservados.

## 5. Consultas de verificação no MySQL Workbench

```sql
USE studyflow;
SHOW TABLES;

SELECT TABLE_NAME, ENGINE, TABLE_COLLATION
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'studyflow'
ORDER BY TABLE_NAME;

SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_KEY
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'studyflow'
ORDER BY TABLE_NAME, ORDINAL_POSITION;

SELECT TABLE_NAME, CONSTRAINT_NAME, COLUMN_NAME,
       REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'studyflow'
  AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME, CONSTRAINT_NAME;
```

Essas consultas mostram a estrutura realmente criada no servidor. Para a evidência da Sprint 10, capture `SHOW TABLES`, as colunas e as chaves estrangeiras no Workbench após executar o script no ambiente da equipe.
