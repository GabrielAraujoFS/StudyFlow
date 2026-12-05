#!/usr/bin/env bash
# Cria commits organizados por etapa (execute na raiz do repositório clonado: bash scripts/commit-por-etapas.sh).
# Os commits recebem a data real de hoje (nada é "falsificado"); depois basta: git push
set -e
c() { git add "$1" 2>/dev/null && git commit -q -m "$2" && echo "commit: $2" || echo "(nada novo em $1)"; }

c "README.md .gitignore"                                  "chore: estrutura inicial do projeto e instruções de execução"
c "database/"                                             "database: cria schema do StudyFlow com restrições e índices"
c "backend/pom.xml backend/src/main/resources backend/src/main/java/com/studyflow/StudyFlowApplication.java" "chore(backend): configura Spring Boot e conexão com MySQL"
c "backend/src/main/java/com/studyflow/model backend/src/main/java/com/studyflow/repository" "feat(backend): entidades JPA e repositórios"
c "backend/src/main/java/com/studyflow/exception backend/src/main/java/com/studyflow/dto" "feat(backend): DTOs com validações e tratamento centralizado de erros"
c "backend/src/main/java/com/studyflow/config backend/src/main/java/com/studyflow/controller/AuthController.java backend/src/main/java/com/studyflow/controller/AdminController.java" "feat(auth): cadastro, login com BCrypt, sessão e controle de perfis"
c "backend/src/main/java/com/studyflow/controller/DisciplinaController.java" "feat(disciplinas): CRUD de disciplinas"
c "backend/src/main/java/com/studyflow/controller/AtividadeController.java backend/src/main/java/com/studyflow/controller/DisponibilidadeController.java" "feat(modulo1): atividades, conclusão e disponibilidade"
c "backend/src/main/java/com/studyflow/service backend/src/main/java/com/studyflow/controller/PlanejamentoController.java" "feat(modulo2): prioridade, geração de planejamento, progresso e recomendações"
c "backend/src/test"                                       "test: testes automatizados do algoritmo de planejamento"
c "frontend/package.json frontend/vite.config.js frontend/index.html frontend/src/main.jsx frontend/src/App.jsx frontend/src/auth.js frontend/src/api.js frontend/src/index.css frontend/src/pages/Auth.jsx frontend/src/pages/Disciplinas.jsx frontend/src/pages/Admin.jsx" "feat(frontend): base React, login, cadastro, disciplinas e administração"
c "frontend/src/pages/Atividades.jsx frontend/src/pages/Disponibilidade.jsx" "feat(frontend): telas de atividades e disponibilidade (módulo 1)"
c "frontend/src/pages/Planejamento.jsx frontend/src/pages/Dashboard.jsx" "feat(frontend): planejamento, progresso e recomendações (módulo 2)"
c "docs scripts"                                           "docs: documentação das sprints 01 a 05"
echo "Pronto. Envie para o GitHub com: git push"
