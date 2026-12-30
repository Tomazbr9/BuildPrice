# Do cadastro ao PDF

Para quem vai desenvolver o frontend do BuildPrice. Com uma API local e os dados de demonstração, você consegue criar um orçamento de R$ 120,00 e baixar o PDF sem importar uma planilha SINAPI.

## 1. Preparar o ambiente

Use JDK 21, Docker com Compose e um banco local de desenvolvimento. Execute os comandos na raiz do repositório.

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

No Windows, execute `mvnw.cmd spring-boot:run`. Aguarde a mensagem `Started BuildpriceApplication` e abra o [Swagger UI](http://localhost:8080/swagger-ui/index.html). O [contrato OpenAPI](http://localhost:8080/v3/api-docs) descreve os campos de cada operação.

Em outro terminal, carregue [demo.sql](demo.sql) após as migrações. Em Bash ou no Prompt de Comando do Windows, use

```bash
docker compose exec -T postgres psql -U admin -d buildprice-db -v ON_ERROR_STOP=1 < docs/frontend/demo.sql
```

No PowerShell, use

```powershell
Get-Content -Raw -Encoding UTF8 docs/frontend/demo.sql | docker compose exec -T postgres psql -U admin -d buildprice-db -v ON_ERROR_STOP=1
```

**Dados fictícios para uso local.** A carga cria uma versão de SP de janeiro de 2000, uma composição de pintura e um insumo. Pode ser repetida e recusa bancos com outras versões. Se já houver dados reais, preserve o banco e use uma instância separada para o teste. Os relatórios desta demonstração não servem para propostas comerciais.

## 2. Validar pelo Postman

1. Importe [BuildPrice.postman_collection.json](BuildPrice.postman_collection.json) no Postman Desktop.
2. Confira as variáveis da coleção. Use `baseUrl` igual a `http://localhost:8080` e `frontendOrigin` igual à origem do frontend, por padrão `http://localhost:5173`. Evite barras no fim das URLs.
3. Selecione **Run collection** e execute as 19 requisições em ordem, com uma iteração. As credenciais, os tokens e os IDs são gerados e reutilizados dentro dessa execução. Cada execução deixa no banco uma nova conta com cliente, projeto e orçamento.
4. Confira as 33 verificações. A resposta 401 na segunda requisição é esperada. O teste confirma que a API exige um token para consultar projetos.

Para repetir pelo terminal com Newman instalado, execute `newman run docs/frontend/BuildPrice.postman_collection.json`.

## 3. Implementar as telas

| Tela | Operação | O que guardar ou conferir |
| --- | --- | --- |
| Cadastro e login | POST `/api/v1/users/register` e POST `/api/auth/login` | Use sua própria conta de desenvolvimento na interface. Guarde os dois tokens da sessão. |
| Seleção da tabela | GET `/api/v1/catalog/versions?state=SP&referenceMonth=2000-01` | O campo `id` identifica a versão. Use `stateId` e `taxReliefRegime` no projeto. |
| Cliente e projeto | POST `/api/v1/clients` e POST `/api/v1/projects` | Passe o cliente em `clientId` e o percentual de BDI como `20`. |
| Busca | GET `/api/v1/catalog/compositions?versionId={id}&query=pintura&page=0&size=20` | Renderize `content`. Use o UUID da composição em `compositionId`, mesmo quando a busca for pelo código. |
| Orçamento | POST `/api/v1/budgets` | Envie `projectId` e `sinapiTableVersionId`. Guarde o `id` retornado na rota da tela. |
| Etapas e itens | POST `/api/v1/budgets/{budgetId}/groups` | Use o ID do grupo em `/api/v1/budgets/groups/{groupId}/items/sinapi` ou `/manual`. |
| Resumo | GET `/api/v1/budgets/{budgetId}` | Recarregue após alterações e exiba `directCost`, `bdiValue` e `finalPrice`. A consulta retorna `budgetId`. |
| Fechamento | PATCH `/api/v1/budgets/{budgetId}/complete` ou `/reopen` | Bloqueie edição em `COMPLETED`. A reabertura retorna a `DRAFT`. |
| Relatórios | GET `/api/v1/reports/budgets/{budgetId}/abc-curve` ou `/export/pdf` | A curva usa o custo direto. Para o PDF, use `response.blob()` e leia `Content-Disposition`. |

**Resultado de referência** — 5 m² de pintura a R$ 10,00 mais 2 unidades de proteção a R$ 25,00 somam R$ 100,00. O BDI de 20% acrescenta R$ 20,00. A Curva ABC usa R$ 100,00 e o orçamento totaliza R$ 120,00.

**Retomar um orçamento** — quando a operação `listBudgetsByProject` estiver disponível no Swagger, use `GET /api/v1/budgets?projectId={projectId}` ao abrir o projeto. Para cada orçamento, exiba o status e o BDI. Use o campo `id` para abrir os detalhes. A resposta `200 []` indica que o usuário já pode criar o primeiro orçamento. Uma resposta `404` indica que o projeto não existe ou não está acessível à conta atual.

## 4. Validar no navegador

Configure a URL da API no frontend. Com o backend e o frontend na mesma máquina, use `http://localhost:8080`. A API aceita por padrão as origens HTTP de localhost nas portas 5173, 3000 e 4200. Para outra origem, configure [CORS_ALLOWED_ORIGINS](../../README.md#integrar-o-frontend) no backend e reinicie-o.

Depois de entrar pela interface, abra **Rede** nas ferramentas do navegador e consulte os projetos. Verifique o cabeçalho `Authorization: Bearer <accessToken>`, a resposta 200 e a origem permitida. Se houver uma requisição OPTIONS, ela deve passar sem token. O Postman testa os cabeçalhos, mas só o navegador aplica a política de CORS.

Ao renovar a sessão, faça apenas um POST para `/api/auth/refresh` com o refresh token atual e substitua ambos os tokens. Se a renovação falhar, volte ao login. No logout, envie o refresh token mais recente a `/api/auth/logout` e descarte a sessão. Nunca salve tokens no repositório.
