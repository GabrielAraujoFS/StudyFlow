# Revisão do código-fonte - StudyFlow

**Grupo 38 · Turma 8NB · UNINASSAU Recife · 2026.2**

## Escopo revisado

Foram inspecionados o frontend React, os controladores e serviços Spring Boot, DTOs, entidades JPA, segurança, configuração, schema SQL, documentação da API e testes presentes no pacote.

## Ajustes aplicados nesta preparação

1. `backend/src/main/resources/application.properties`: removido o fallback de senha `root`; `DB_PASSWORD` passou a ter padrão vazio e deve ser configurada no ambiente quando necessária.
2. `.gitignore`: adicionadas regras para ignorar `.env`, arquivos `.env.*`, logs, builds e temporários.
3. `frontend/src/pages/Auth.jsx`: removidos o estado `ok`, a referência residual ao setter e o bloco de interface não utilizado.
4. `README.md`: documentada a ausência de senha padrão do banco e adicionada referência aos documentos da entrega final.

## Boas práticas identificadas no código

- Senhas armazenadas com BCrypt.
- Sessão HTTP com proteção CSRF para operações de escrita.
- Perfil ADMIN conferido no banco para rotas administrativas.
- Consultas e alterações vinculadas ao usuário autenticado.
- Validações em DTOs e formulários.
- Tratamento centralizado de erros de API.
- Exportação CSV com UTF-8/BOM, separador `;` e neutralização de possíveis fórmulas.
- Separação em camadas: controller, service, repository, model e DTO.

## Resultado das verificações efetivamente executadas

- `node --test tests/*.test.mjs`: 5 aprovados, 0 falhas.
- Compilação direta de `Planejador.java` e `PlanejadorRegression.java`: 3 verificações aprovadas.

## Pendências de validação

- `mvn test`: não executado porque Maven não estava instalado no ambiente.
- `npm ci` / `npm run build`: não confirmado; a instalação excedeu o tempo disponível.
- MySQL 8+ e navegação integrada: pendentes no ambiente da equipe.
- Não foi possível verificar visualmente a aplicação em execução. As telas do manual são esquemáticas e identificadas como ilustrações.

## Conclusão

A inspeção estática e os testes independentes executados não identificaram falha nova confirmada em execução integrada. Isso não representa homologação integral nem garantia de ausência de bugs. A equipe deve concluir as verificações pendentes e anexar evidências reais antes de declarar a entrega homologada.
