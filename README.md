<p align="center">
  <img src="./docs/assets/logo.png" 
       alt="BuildPrice Logo" 
       width="100%">
</p>

<h1 align="center">BuildPrice</h1>

<p align="center">
  Sistema de elaboração de orçamentos de obras com base na tabela SINAPI.
</p>

API para elaborar orçamentos de obras com composições e preços do **Sistema Nacional de Pesquisa de Custos e Índices da Construção Civil (SINAPI)**. O usuário organiza serviços por etapas, inclui cotações próprias, aplica BDI e gera um PDF para apresentar ao cliente. A Curva ABC mostra quais itens mais pesam no custo da obra.

Este repositório contém o backend Java. A interface React é desenvolvida separadamente e consome a API REST.

[Executar localmente](#executar-localmente) · [Primeiro orçamento](#primeiro-orçamento) · [Rotas](#rotas-da-api) · [Integração React](#integrar-o-frontend) · [Testes](#testes) · [Arquitetura](#arquitetura)

## Como funciona

1. **Escolha a referência de preços.** Consulte as versões disponíveis por UF, mês e regime de encargos sociais.
2. **Crie o projeto.** Informe nome, estado e regime. É possível vincular um cliente e definir o BDI padrão.
3. **Monte o orçamento.** Selecione uma versão da tabela, crie grupos e subgrupos e adicione composições ou itens manuais.
4. **Revise os custos.** Ajuste quantidades e BDI, consulte os totais e identifique os itens de maior impacto na Curva ABC.
5. **Conclua e exporte.** O orçamento concluído fica bloqueado para edição. Para alterá-lo, reabra-o. Para retomar um orçamento, consulte a lista do projeto.

Um projeto pode ter vários orçamentos. Cada orçamento guarda a versão SINAPI escolhida e cada item registra seu preço unitário no momento da inclusão. Uma nova referência de preços não recalcula automaticamente o histórico.

## Executar localmente

Use **JDK 21**, Git e Docker com o plugin Compose. O repositório inclui o Maven Wrapper. A primeira execução precisa de acesso à internet para baixar dependências e imagens.

```bash
git clone https://github.com/Tomazbr9/BuildPrice.git
cd BuildPrice
docker compose up -d postgres
docker compose exec postgres pg_isready -U admin -d buildprice-db
```

Quando o banco indicar `accepting connections`, inicie a API na raiz do projeto.

```bash
./mvnw spring-boot:run
```

No PowerShell, use `.\mvnw.cmd spring-boot:run`. O [Compose](docker-compose.yaml) inicia o PostgreSQL 16 na porta 5432. O Spring Boot executa as [migrações Flyway](src/main/resources/db/migration) e o Hibernate valida o esquema. A API fica disponível na porta 8080.

| Recurso | Endereço local |
| --- | --- |
| Documentação interativa | [Swagger UI](http://localhost:8080/swagger-ui/index.html) |
| Contrato para geração de clientes | [OpenAPI JSON](http://localhost:8080/v3/api-docs) ou [OpenAPI YAML](http://localhost:8080/v3/api-docs.yaml) |

Para encerrar, pressione Ctrl+C no terminal da aplicação e execute `docker compose stop postgres`. Os dados permanecem no volume `postgres_data`.

## Primeiro orçamento

### Demonstração com Postman

O Flyway cadastra as UFs. Para criar um orçamento, o banco também precisa de uma versão do catálogo. Com a API iniciada e um catálogo local vazio, execute em outro terminal Bash, na raiz do projeto.

```bash
docker compose exec -T postgres psql -U admin -d buildprice-db -v ON_ERROR_STOP=1 < docs/frontend/demo.sql
```

Importe a [coleção Postman](docs/frontend/BuildPrice.postman_collection.json) e escolha **Run collection**. Execute as 19 requisições em ordem, em uma única iteração. A coleção cria uma conta, renova a sessão, monta o orçamento, confere os totais, baixa o PDF e encerra a sessão. Cada execução grava novos dados no banco local.

A [carga de demonstração](docs/frontend/demo.sql) usa preços fictícios de SP em janeiro de 2000 e pode ser repetida. Ela recusa um catálogo que já contenha outras versões. Para instruções em PowerShell e detalhes das telas, consulte o [guia do frontend](docs/frontend/README.md).

| Item | Quantidade | Preço unitário | Custo |
| --- | ---: | ---: | ---: |
| Pintura de demonstração | 5 m² | R$ 10,00 | R$ 50,00 |
| Proteção do piso | 2 un. | R$ 25,00 | R$ 50,00 |
| **Custo direto** | | | **R$ 100,00** |
| BDI de 20% | | | R$ 20,00 |
| **Preço final** | | | **R$ 120,00** |

### Autenticação pelo Swagger

1. Em `POST /api/v1/users/register`, envie `name`, `email` e `password`. O cadastro cria uma conta com perfil `USER`.
2. Em `POST /api/auth/login`, envie `email` e `password`. A resposta contém `accessToken` e `refreshToken`.
3. Em **Authorize**, cole apenas o valor de `accessToken`. O Swagger acrescenta o prefixo `Bearer`.
4. Execute `GET /api/v1/projects`. Uma conta recém-criada recebe `200 OK` com `[]`.

Por padrão, o token de acesso dura 15 minutos e o de renovação dura 30 dias. Para renovar, envie `{"refreshToken":"<token atual>"}` a `POST /api/auth/refresh`. Substitua os dois tokens e atualize o **Authorize**. O refresh token anterior é revogado. Para sair, envie o refresh token mais recente a `POST /api/auth/logout` e descarte os dois tokens no cliente.

### Criar e retomar um orçamento

Com os dados de demonstração, consulte `GET /api/v1/catalog/versions?state=SP&referenceMonth=2000-01`. Escolha a versão que corresponde ao regime do projeto. Use o campo `stateId` para criar o projeto e o campo `id` como `sinapiTableVersionId` no orçamento.

Exemplo de corpo para `POST /api/v1/projects`. Substitua os UUIDs dos exemplos pelos valores devolvidos pela sua API.

```json
{
  "name": "Reforma da sala",
  "stateId": "11111111-1111-4111-8111-111111111111",
  "taxReliefRegime": "NOT_EXEMPTED",
  "bdiPercentage": 20
}
```

Envie o ID do projeto criado e o ID da versão a `POST /api/v1/budgets`.

```json
{
  "projectId": "22222222-2222-4222-8222-222222222222",
  "sinapiTableVersionId": "badd0000-0000-4000-8000-000000000001"
}
```

Para retomar o trabalho, consulte `GET /api/v1/budgets?projectId={projectId}`. A resposta traz `id`, `projectId`, `sinapiTableVersionId`, `status` e `bdiPercentage` de cada orçamento. Use o `id` escolhido em `GET /api/v1/budgets/{budgetId}` para carregar grupos, itens e totais.

## Regras de cálculo

- **Custo direto** corresponde à soma dos custos dos grupos. Cada item usa quantidade e preço unitário registrado.
- **BDI** significa Benefícios e Despesas Indiretas. Informe `20` para 20%. O orçamento recebe o BDI inicial do projeto e permite alterá-lo individualmente.
- **Preço final** é o custo direto mais o valor do BDI. Os totais monetários usam `BigDecimal`, duas casas decimais e arredondamento `HALF_EVEN`.
- **Curva ABC** considera o custo direto, sem BDI. Os itens são ordenados por custo decrescente. A classificação usa o acumulado anterior ao grupo de itens empatados. Abaixo de 80% é A, de 80% a menos de 95% é B e a partir de 95% é C. Itens de custo zero ficam sem classificação.
- **Edição** é permitida em `DRAFT`. A conclusão muda o status para `COMPLETED`. A reabertura restaura `DRAFT`.

## Rotas da API

As rotas de cadastro e sessão dispensam o token de acesso. Nas demais, envie `Authorization: Bearer <accessToken>`. A importação exige perfil `ADMIN`. O Swagger detalha os corpos das requisições e respostas.

| Método | Rota | Operação |
| --- | --- | --- |
| POST | `/api/v1/users/register` | Cadastrar usuário |
| POST | `/api/auth/login` | Iniciar sessão |
| POST | `/api/auth/refresh` | Renovar tokens |
| POST | `/api/auth/logout` | Revogar refresh token |
| GET, POST | `/api/v1/clients` | Listar ou criar clientes |
| GET, PUT, DELETE | `/api/v1/clients/{clientId}` | Consultar, atualizar ou excluir cliente |
| GET, POST | `/api/v1/projects` | Listar ou criar projetos |
| GET, PUT, DELETE | `/api/v1/projects/{projectId}` | Consultar, atualizar ou excluir projeto |
| GET | `/api/v1/catalog/versions` | Filtrar por `state` e `referenceMonth` |
| GET | `/api/v1/catalog/compositions` | Pesquisar composições |
| GET | `/api/v1/catalog/versions/{versionId}/compositions/{code}` | Consultar composição por código |
| GET | `/api/v1/catalog/versions/{versionId}/compositions/{code}/details` | Detalhar a composição |
| GET | `/api/v1/catalog/items` | Pesquisar insumos |
| GET | `/api/v1/catalog/versions/{versionId}/items/{code}` | Consultar insumo por código |
| POST | `/api/v1/admin/sinapi/import` | Importar planilha SINAPI |
| GET | `/api/v1/budgets` | Listar orçamentos pelo parâmetro obrigatório `projectId` |
| POST | `/api/v1/budgets` | Criar orçamento |
| GET | `/api/v1/budgets/{budgetId}` | Consultar estrutura e totais |
| POST | `/api/v1/budgets/{budgetId}/groups` | Criar grupo ou subgrupo com `parentGroupId` |
| POST | `/api/v1/budgets/groups/{groupId}/items/sinapi` | Adicionar composição da versão selecionada |
| POST | `/api/v1/budgets/groups/{groupId}/items/manual` | Adicionar cotação manual |
| PATCH | `/api/v1/budgets/items/{itemId}/quantity` | Alterar quantidade |
| DELETE | `/api/v1/budgets/items/{itemId}` | Remover item |
| PATCH | `/api/v1/budgets/{budgetId}/bdi` | Atualizar BDI |
| PATCH | `/api/v1/budgets/{budgetId}/complete` | Concluir orçamento |
| PATCH | `/api/v1/budgets/{budgetId}/reopen` | Reabrir orçamento |
| GET | `/api/v1/reports/budgets/{budgetId}/abc-curve` | Consultar Curva ABC |
| GET | `/api/v1/reports/budgets/{budgetId}/export/pdf` | Baixar PDF |

As pesquisas de insumos e composições recebem `versionId` e `query`. A paginação começa em `page=0` com `size=20`. Leia os resultados em `content` e os totais em `totalElements` e `totalPages`.

## Importar uma referência SINAPI

Use uma conta com perfil `ADMIN` e uma planilha `.xlsx` compatível. O cadastro público cria apenas usuários comuns. A importação é manual e processa uma combinação de UF, mês e regime por requisição. O sistema rejeita combinações já cadastradas.

| Regime | Valor na API | Abas da planilha |
| --- | --- | --- |
| Sem desoneração | `NOT_EXEMPTED` | `ISD`, `CSD`, `Analítico` |
| Com desoneração | `EXEMPTED` | `ICD`, `CCD`, `Analítico` |

Em uma instalação local nova, obtenha o UUID da UF na tabela criada pelo Flyway. O exemplo consulta o Maranhão.

```bash
docker compose exec postgres psql -U admin -d buildprice-db -c "SELECT id FROM tb_states WHERE state_abbreviation = 'MA'"
```

No Swagger, abra a operação de importação e use `multipart/form-data`. Os campos abaixo correspondem ao exemplo de teste do repositório. Para dados reais, informe as datas da publicação correspondente.

| Campo | Valor |
| --- | --- |
| `stateId` | UUID da UF |
| `referenceMonth` | `2026-08` |
| `taxReliefRegime` | `NOT_EXEMPTED` |
| `publicationDate` | Data no formato `AAAA-MM-DD` |
| `file` | [Planilha usada nos testes](src/test/resources/sinapi/SINAPI_Referencia_2026_08.xlsx) |

O limite padrão é de 100 MB por arquivo e por requisição. Após a importação, confira a versão em `GET /api/v1/catalog/versions?state=MA&referenceMonth=2026-08`.

## Integrar o frontend

Em React com Vite, defina `VITE_API_URL=http://localhost:8080` no arquivo `.env.local` do frontend. O exemplo abaixo recebe o token de acesso da sessão e lista os orçamentos do projeto selecionado.

```js
export async function listarOrcamentos(projectId, accessToken) {
  const url = new URL("/api/v1/budgets", import.meta.env.VITE_API_URL)
  url.searchParams.set("projectId", projectId)

  const response = await fetch(url, {
    headers: { Authorization: `Bearer ${accessToken}` }
  })

  if (!response.ok) {
    throw new Error(`Falha ao consultar orçamentos (HTTP ${response.status})`)
  }

  return response.json()
}
```

A API usa JWT no cabeçalho, sem cookies. Ao renovar a sessão, evite requisições concorrentes com o mesmo refresh token. Para baixar o PDF, use `response.blob()`. O CORS expõe os cabeçalhos `Content-Disposition` e `Location`.

Por padrão, as origens permitidas são `http://localhost:5173`, `http://localhost:3000` e `http://localhost:4200`. Para substituir a lista, informe as origens separadas por vírgulas, sem caminho nem barra final, e reinicie a API.

```bash
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://127.0.0.1:5173 ./mvnw spring-boot:run
```

Em computadores diferentes, configure a URL de uma API acessível pelo navegador e autorize a origem exata do frontend. O endereço `localhost` aponta para a máquina que executa o navegador.

## Configuração

As configurações padrão estão em [application.yaml](src/main/resources/application.yaml). As variáveis abaixo pertencem ao processo Java. O serviço PostgreSQL do Compose possui configuração própria.

| Variável de ambiente | Padrão ou finalidade |
| --- | --- |
| `SERVER_PORT` | Porta HTTP, padrão `8080` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/buildprice-db` |
| `SPRING_DATASOURCE_USERNAME` | Usuário local `admin` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do PostgreSQL |
| `SPRING_JPA_SHOW_SQL` | Exibição de SQL, habilitada localmente |
| `JWT_SECRET` | Segredo de assinatura dos tokens |
| `JWT_ACCESS_TOKEN_EXPIRATION` | Duração do access token em milissegundos, padrão `900000` |
| `SECURITY_REFRESH_TOKEN_EXPIRATION_DAYS` | Validade do refresh token em dias, padrão `30` |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas para chamadas do navegador |
| `API_DOCS_ENABLED` | Habilita Swagger UI e OpenAPI, padrão `true` |

**Antes de publicar** substitua o segredo JWT e as credenciais locais por valores próprios do ambiente, restrinja as origens ao frontend publicado e configure HTTPS. Mantenha os segredos no backend. Para desativar a documentação pública e a exibição de SQL, defina `API_DOCS_ENABLED=false` e `SPRING_JPA_SHOW_SQL=false`.

## Arquitetura

O BuildPrice é um **monólito modular** em Java 21 e Spring Boot 4.1.1. Os módulos seguem princípios de Clean Architecture e DDD. O Spring Modulith verifica os limites entre eles. A aplicação usa Spring Security e JJWT para autenticação, Spring Data JPA e PostgreSQL para persistência, Flyway para migrações, Apache POI para planilhas e OpenPDF para relatórios.

| Módulo | Responsabilidade |
| --- | --- |
| [identity](src/main/java/com/tomazbr9/buildprice/identity) | Cadastro, autenticação, tokens e perfis |
| [clients](src/main/java/com/tomazbr9/buildprice/clients) | Clientes vinculados ao usuário |
| [projects](src/main/java/com/tomazbr9/buildprice/projects) | Obras, cliente, UF, regime e BDI padrão |
| [catalog](src/main/java/com/tomazbr9/buildprice/catalog) | Versões SINAPI, composições, insumos e importação |
| [budget](src/main/java/com/tomazbr9/buildprice/budget) | Orçamentos, etapas, itens, valores e estado de edição |
| [reports](src/main/java/com/tomazbr9/buildprice/reports) | Curva ABC e exportação de PDF |
| [shared](src/main/java/com/tomazbr9/buildprice/shared) | Contratos compartilhados de segurança e tratamento de erros |

Nos módulos de negócio, `presentation` recebe as chamadas HTTP, `application` coordena os casos de uso, `domain` concentra regras e entidades e `infrastructure` implementa persistência e integrações. Os pacotes `api` expõem contratos entre módulos.

## Testes

Mantenha o Docker ativo para o Testcontainers e o PostgreSQL local disponível para o teste de inicialização da aplicação. A suíte inclui testes unitários, de controllers, de persistência, de integração com PostgreSQL e de arquitetura modular.

| Objetivo | Comando |
| --- | --- |
| Executar a suíte completa | `./mvnw clean test` |
| Verificar limites dos módulos | `./mvnw -Dtest=ModularArchitectureTest test` |
| Verificar OpenAPI e CORS | `./mvnw -Dtest=ApiIntegrationTest test` |
| Testar a listagem de orçamentos | `./mvnw -Dtest=ListBudgetsByProjectUseCaseImplTest,BudgetControllerTest test` |
| Testar a importação da planilha | `./mvnw -Dtest=ImportSinapiUseCaseIntegrationTest test` |
| Executar os testes e gerar o JAR | `./mvnw clean package` |

Os relatórios do Maven Surefire ficam em `target/surefire-reports/`. Para executar o pacote gerado com a versão atual do [pom.xml](pom.xml), mantenha o banco ativo e encerre a outra instância da API.

```bash
java -jar target/buildprice-0.0.1-SNAPSHOT.jar
```

## Diagnóstico rápido

| Sintoma | O que conferir |
| --- | --- |
| A API não conecta ao banco | Execute `docker compose ps` e `docker compose logs postgres`. Verifique a porta 5432 e as credenciais. |
| Swagger retorna 404 | Confira a porta da API e o valor de `API_DOCS_ENABLED`. |
| O navegador bloqueia a requisição | Compare a origem da página, incluindo protocolo e porta, com `CORS_ALLOWED_ORIGINS`. |
| A API retorna 401 | Confira o token de acesso e o prefixo `Bearer`. Renove a sessão se necessário. |
| A importação retorna 403 | Confira se a conta autenticada tem perfil `ADMIN`. |
| O catálogo retorna uma lista vazia | Remova os filtros para verificar as versões cadastradas. Em uma base nova, importe uma referência ou use a demonstração. |
| A listagem de orçamentos retorna 400 ou 404 | Para 400, confira o UUID obrigatório em `projectId`. Para 404, confira se o projeto existe e pertence à conta autenticada. Um projeto acessível sem orçamentos retorna `200 []`. |

## Documentação do projeto

- [Integração do frontend e cenário de demonstração](docs/frontend/README.md)
- [Visão geral e escopo do MVP](docs/mvp/1-visao-geral-e-escopo.md)
- [Requisitos e regras de negócio](docs/mvp/2-levantamento-de-requisitos.md)
- [Arquitetura](docs/mvp/3-arquitetura-do-sistema.md) e [modelagem de dados](docs/mvp/4-modelagem-de-dados.md)
- [Ingestão de dados](docs/mvp/5-pipeline-de-ingestao-de-dados.md) e [referência SINAPI](docs/tabela-sinapi.md)
- [Decisões arquiteturais](docs/mvp/6-decisoes-arquiteturais.md) e [backlog](docs/mvp/8-quebra-de-tarefas-backlog.md)

Os documentos do MVP incluem funcionalidades planejadas. Consulte o OpenAPI da versão em execução para confirmar as operações disponíveis.
