# Sprint 06 — Dashboard, relatórios, pesquisas, filtros, exportação e logs

## Objetivo

Ampliar a plataforma StudyFlow com mecanismos de acompanhamento e consulta dos estudos, utilizando dados persistidos no MySQL, mantendo as regras de negócio e o isolamento entre usuários.

## 1. Dashboard funcional

A página inicial consulta `GET /api/relatorios`, que reúne dados reais de atividades e sessões do usuário autenticado, e `GET /api/recomendacoes`, recurso já existente. A tela apresenta atividades concluídas/pendentes/atrasadas, tempo estudado x planejado, evolução de minutos por dia (últimos sete dias, terminando na data final selecionada), distribuição por tipo e progresso por disciplina. Todos os indicadores são recalculados quando os filtros são aplicados.

## 2. Relatórios

Nova rota `/relatorios`, que apresenta:

- Resumo por disciplina (total de atividades, concluídas e minutos estudados);
- Relação de atividades (título, disciplina, tipo, prazo, duração e situação);
- Sessões de estudo (atividade, data, duração planejada, realizada e situação);
- Indicadores gerais consolidados.

A API retorna um DTO `RelatorioResponse` construído em `ConsultaService`, com os mesmos filtros das pesquisas. Cada consulta restringe o conjunto ao ID do estudante autenticado.

## 3. Pesquisas

Na tela de atividades e no relatório, é possível pesquisar uma expressão contida no título, descrição ou nome da disciplina. O backend aplica a condição na consulta JPQL de `AtividadeRepository` por meio de parâmetros, evitando interpolação direta de SQL. O histórico também aceita busca textual.

## 4. Filtros

O formulário reutilizável `FiltrosConsulta.jsx` oferece:

- Disciplina;
- Tipo: prova, trabalho, tarefa ou outro;
- Situação: todas, pendente, concluída ou atrasada;
- Período: data inicial e final (inclusivas);
- Pesquisa por texto.

O intervalo de datas filtra o **prazo** das atividades. Para as sessões listadas e o tempo agregado, o intervalo também é aplicado à **data de estudo**. O backend rejeita período invertido. Combinar filtros é suportado.

## 5. Exportação

A equipe optou por **CSV** porque é um formato leve, interoperável, apropriado a listagens tabulares e facilmente aberto pelo Excel e Google Sheets. O botão de cada listagem exporta os **resultados filtrados** pelo servidor, em vez de dados fictícios ou desatualizados. Os arquivos são UTF-8 com BOM, campos entre aspas e delimitados por ponto e vírgula. Textos iniciados com operadores de fórmula são neutralizados para diminuir riscos ao abrir em planilhas.

Rotas: `GET /api/relatorios/exportar.csv?formato=atividades` e `?formato=sessoes`. Os mesmos parâmetros da consulta são aceitos. A alternativa PDF/XLSX não foi implementada porque o formato CSV já atende ao requisito, sem necessidade de dependências adicionais.

## 6. Logs e histórico de operações

A tabela nova `registro_operacao` contém usuário, ação, entidade, ID do registro alterado, descrição e data/hora. `AuditoriaService` registra inclusões, edições, exclusões, conclusão/reabertura de atividades, conclusão de sessões (incluindo conclusão automática), geração de planejamento, atualização de disponibilidade e alteração administrativa de perfil. As gravações ocorrem na mesma transação das alterações, e a tabela não depende por chave estrangeira do objeto editado (o histórico permanece após excluir a atividade). O acesso é filtrado pelo usuário da sessão, com limite de 500 resultados recentes.

**Escopo:** operações anteriores à instalação deste recurso não são reconstruídas; logs de leitura de páginas e eventos de autenticação não são coletados. Não é registrado conteúdo de senhas.

## Estrutura dos principais arquivos

| Camada | Arquivos |
|---|---|
| Frontend | `pages/Dashboard.jsx`, `pages/Relatorios.jsx`, `pages/Historico.jsx`, `pages/Atividades.jsx`, `components/FiltrosConsulta.jsx`, `filtros.js` |
| Backend | `controller/RelatorioController.java`, `controller/HistoricoController.java`, `service/ConsultaService.java`, `service/AuditoriaService.java` |
| Persistência | `model/RegistroOperacao.java`, `repository/RegistroOperacaoRepository.java`, `repository/AtividadeRepository.java`, `database/schema.sql` |
| Testes | `ConsultaServiceTest.java`, `RelatorioControllerTest.java` |

## Roteiro de validação manual

1. **Banco:** execute o script sem descomentar o `DROP DATABASE`; confirme a existência da tabela `registro_operacao`.
2. **Usuário:** faça login com uma conta de estudante. No dashboard inicial, confira os indicadores de atividades já cadastradas.
3. **Pesquisa:** cadastre uma atividade com título exclusivo e busque parte do nome. Confirme que somente ela é encontrada.
4. **Filtros:** selecione a disciplina, o tipo e a situação; combine os filtros e teste um período válido e outro invertido (deve aparecer mensagem de erro).
5. **Relatórios:** abra a tela de relatórios, aplique os mesmos filtros e confira contagem e listagem.
6. **Exportação:** exporte atividades e sessões em CSV e abra no Excel/LibreOffice; confira acentos, colunas e filtros.
7. **Log:** edite e conclua uma atividade, depois abra Histórico e verifique as ações com data/hora; exclua a atividade e confirme que o histórico permanece.
8. **Isolamento:** crie outra conta, acesse atividades, relatórios e histórico e confirme que os registros da conta anterior não aparecem.
9. **Cronograma:** gere um planejamento e conclua uma sessão, verificando a atualização do tempo realizado no dashboard e os eventos no histórico.

## Comandos de teste

No backend: `mvn test`

No frontend: `npm install && npm run build`

Esses comandos devem ser executados no ambiente com Java 17+, Maven, Node e as dependências do projeto instaladas. Para testes integrados do banco é necessário iniciar o MySQL.
