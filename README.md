# BuildPrice API

Backend para orçamentos de obras com preços SINAPI. O contrato OpenAPI é gerado a partir dos controllers.

[Guia do frontend, dados de demonstração e coleção Postman](docs/frontend/README.md)

## Executar localmente

Use JDK 21 e Docker com Compose. Na raiz do repositório, execute

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. O Compose inicia o PostgreSQL na porta 5432. O Flyway cria o esquema na inicialização da aplicação.

| Recurso | Endereço local |
| --- | --- |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| OpenAPI YAML | http://localhost:8080/v3/api-docs.yaml |

## Autenticar pelo Swagger UI

1. Use `POST /api/v1/users/register` com `name`, `email` e `password`.
2. Use `POST /api/auth/login` com `email` e `password`.
3. Em **Authorize**, cole somente o valor de `accessToken`. Teste `GET /api/v1/projects`. Uma conta nova deve retornar uma lista vazia.
4. Para renovar, envie `{"refreshToken":"<token atual>"}` a `POST /api/auth/refresh`. Guarde os dois novos tokens e atualize o **Authorize**. Evite renovações simultâneas com o mesmo token.
5. Para encerrar a sessão, envie o refresh token mais recente a `POST /api/auth/logout` e descarte os dois tokens no cliente.

## Integrar o frontend

Use `http://localhost:8080` como URL base. As rotas de sessão usam `/api/auth` e as demais usam `/api/v1`. Envie o access token no cabeçalho das chamadas protegidas.

```js
const response = await fetch("http://localhost:8080/api/v1/projects", {
  headers: { Authorization: `Bearer ${accessToken}` }
})
if (!response.ok) throw new Error(`HTTP ${response.status}`)
const projects = await response.json()
```

O CORS aceita por padrão `http://localhost:5173`, `http://localhost:3000` e `http://localhost:4200`. Para substituir a lista, defina as origens no backend, separadas por vírgulas, sem caminho nem barra final. Reinicie a API após mudar a configuração.

```bash
CORS_ALLOWED_ORIGINS=http://localhost:5173,https://app.example.com ./mvnw spring-boot:run
```

A API usa Bearer JWT sem cookies. O navegador pode ler `Location` ao criar clientes e projetos e `Content-Disposition` ao baixar o PDF com `response.blob()`.

Para orçar, consulte `GET /api/v1/catalog/versions?state=SP&referenceMonth=2026-10` com a UF e o mês desejados. Use o `stateId` e o regime da versão para criar o projeto. Ao criar o orçamento, envie o ID do projeto e o ID da versão como `sinapiTableVersionId`. Guarde o ID retornado para consultar o orçamento. Uma base nova precisa de uma importação SINAPI por um usuário ADMIN.

## Ambientes publicados

A documentação é pública por padrão. Defina `API_DOCS_ENABLED=false` para desativar a interface e o contrato. Restrinja `CORS_ALLOWED_ORIGINS` à origem HTTPS do frontend e substitua as configurações locais de JWT e banco por variáveis de ambiente próprias, incluindo `JWT_SECRET`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`.
