# Sprint 10 — Release Candidate

**Projeto:** StudyFlow · **Grupo:** 38 · **Turma:** 8NB · **Release:** RC 1 (candidata à entrega final).

## 1. Objetivo

Consolidar o sistema e a documentação para a avaliação final. A versão candidata reúne os módulos de autenticação, disciplinas, atividades, disponibilidade, planejamento, dashboard, relatórios, pesquisa/filtros, exportação CSV, histórico e administração.

## 2. Situação técnica desta preparação

| Verificação | Resultado desta preparação |
|---|---|
| Testes Node.js (`node --test tests/*.test.mjs`) | 5 aprovados, 0 falhas |
| Regressão direta do algoritmo Java (`PlanejadorRegression`) | 3 verificações aprovadas |
| Testes JUnit com Maven (`mvn test`) | Pendente: Maven não está instalado neste ambiente |
| Build de produção do frontend (`npm run build`) | Pendente: instalação das dependências (`npm ci`) excedeu o tempo disponível |
| Integração real com MySQL 8+ | Pendente: precisa ser executada no servidor da equipe |
| Homologação visual e navegação manual no navegador | Pendente: precisa ser executada pela equipe |

Os testes aprovados são os que foram efetivamente executados. Os demais não são declarados aprovados nesta preparação.

## 3. Interface e fluxos

A versão de código inclui as rotas e módulos de autenticação, início/dashboard, disciplinas, atividades, disponibilidade, planejamento, relatórios, histórico e administração. A validação automatizada de rotas é estrutural; a conferência visual, responsiva e por interação deve ser feita no navegador.

## 4. Banco de dados

O script `database/schema.sql` define seis tabelas: `usuario`, `disciplina`, `atividade`, `sessao_estudo`, `disponibilidade` e `registro_operacao`. A descrição de chaves, relacionamentos, restrições e consultas de inspeção está em `docs/database/ESTRUTURA.md`.

## 5. APIs e README

- Documentação textual dos endpoints: `docs/api/API.md`.
- Especificação OpenAPI 3.1: `docs/api/openapi.yaml`.
- Instruções de instalação, configuração, execução e estrutura: `README.md`.

A documentação foi preparada no pacote local. A publicação no repositório remoto ainda precisa ser realizada pela equipe.

## 6. Correções e ajustes consolidados

- Mantida autenticação por sessão e armazenamento de senha com BCrypt.
- Mantido token CSRF nas operações de escrita.
- Mantida autorização administrativa baseada no perfil vigente no banco.
- Mantidas as regras para impedir alteração do próprio perfil e remoção do último administrador.
- Mantido isolamento das consultas pelo usuário autenticado.
- Mantidas validações de cadastro, disciplina, atividade, disponibilidade e sessão.
- Mantida proteção da exportação CSV contra fórmulas em células.
- README ampliado com identificação do grupo, requisitos, instalação, banco, execução, testes e links para documentação.
- Criada documentação de API e de estrutura final do banco.

Não foi identificada nesta preparação uma nova falha funcional confirmada por execução integrada. Isso não equivale a declarar o sistema livre de bugs: a homologação completa ainda está pendente.

## 7. Evidências a inserir pela equipe

1. Captura do login e do dashboard com dados de demonstração reais.
2. Captura do fluxo: disciplina → atividade → disponibilidade → planejamento → conclusão de sessão.
3. Captura da interface em tela desktop e largura móvel.
4. Terminal com saída de `mvn test`, `npm test` e `npm run build`.
5. MySQL Workbench com as seis tabelas, colunas e chaves estrangeiras.
6. Arquivo `docs/api/API.md` ou visualização do `openapi.yaml`.
7. Repositório GitHub contendo o README atualizado e a documentação.

**Não substituir os espaços de evidência por imagens ilustrativas.** As capturas devem ser produzidas no ambiente real da equipe.

## 8. Pendências e próximos passos

- Executar `mvn test` em ambiente com Maven 3.9+, Java 17+ e MySQL 8+ configurado.
- Executar `npm ci`, `npm test` e `npm run build` em ambiente com acesso ao registro npm.
- Executar o schema e os testes de integração no MySQL Workbench.
- Realizar a homologação manual dos fluxos e preencher a matriz de resultados com data e responsável.
- Publicar `README.md`, `docs/api/` e `docs/database/` no repositório GitHub e confirmar que o endereço está acessível.
- Inserir as evidências reais no documento final.
- Exportar o documento completo para um único PDF identificado como `GRUPO_38_STUDYFLOW_SPRINT_10.pdf`.
- O Scrum Master deve enviar o PDF único no Teams, após conferir a identificação de todos os integrantes.

## 9. Repositório e equipe

**GitHub informado no documento:** https://github.com/GabrielAraujoFS/StudyFlow  
**Grupo:** 38 · **Turma:** 8NB  
**Integrantes:** José Denilson Moreira dos Santos Júnior; Gabriel Araújo Farias de Santana; João Gunttemberg de Almeida Coimbra; Rodolpho Dihego Freire da Rocha Filho.
