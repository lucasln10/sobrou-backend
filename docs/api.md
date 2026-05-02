# API

## Convenções gerais

- Base URL local: `http://localhost:8080`
- Datas usam formato ISO: `YYYY-MM-DD`
- Rotas protegidas exigem header:

```http
Authorization: Bearer <access_token>
```

## Autenticação

### `POST /auth/login`

Autentica o usuário e retorna um JWT.

**Body**

```json
{
  "email": "usuario@email.com",
  "password": "senha"
}
```

**Resposta**

```json
{
  "accessToken": "jwt_aqui"
}
```

### `GET /auth/refresh`

Lê o cookie `refreshToken` e devolve um novo access token.

### `POST /auth/logout`

Remove o refresh token e limpa o cookie.

### `GET /auth/me`

Valida se o usuário está autenticado.

### `POST /auth/register`

Cria um novo usuário.

> Observação: o método está implementado usando `@RequestParam UserDTO`, então o contrato deve ser conferido no frontend antes do consumo.

## Upload e processamento de extrato

### `POST /api/transactions/upload`

Recebe um arquivo e os metadados do período.

**Content-Type**: `multipart/form-data`

Campos esperados:

- `file`
- `name`
- `start`
- `end`
- `date`

Exemplo:

```bash
file=@extrato.pdf
name=BancoX
start=2026-01-01
end=2026-01-31
date=2026-01-31
```

## Transações

### `GET /api/transactions`

Lista transações do usuário autenticado.

**Query params**

- `page` padrão `0`
- `size` padrão `10`
- `start` opcional
- `end` opcional

**Validação**

Se `start` e `end` forem enviados, `start` não pode ser maior que `end`.

## Extratos

### `GET /api/extract/getAll`

Lista extratos do usuário autenticado.

**Query params**

- `page` padrão `0`
- `size` padrão `10`

### `DELETE /api/extract/delete`

Remove um extrato e suas transações relacionadas.

**Query params**

- `id`

## Dashboard

### `GET /api/dashboard`

Retorna os indicadores consolidados do usuário.

**Query params opcionais**

- `extractIds` (lista de IDs)

Quando `extractIds` é informado, o cálculo é limitado aos extratos selecionados.

### `GET /api/dashboard/monthly`

Retorna a evolução mensal por ano.

**Query params**

- `year` obrigatório
- `extractIds` opcional

## Estrutura das respostas de página

O endpoint de transações retorna um `PageResponse` com:

- conteúdo
- número da página
- tamanho da página
- total de elementos
- total de páginas
- flag de última página

## Erros

A aplicação usa `GlobalExceptionHandler` para transformar exceções em respostas padronizadas.

Erros comuns:

- `400 BAD_REQUEST`
- `401 UNAUTHORIZED`
- `403 FORBIDDEN`
- `404 NOT_FOUND`
- `422 UNPROCESSABLE_ENTITY`
- `429 TOO_MANY_REQUESTS`
- `502 BAD_GATEWAY`
- `504 GATEWAY_TIMEOUT`

## Boas práticas de consumo

- sempre enviar JWT nas rotas protegidas;
- sempre usar datas ISO;
- não enviar arquivo sem extensão suportada;
- evitar `size > 50` no endpoint de transações, pois a aplicação limita o tamanho máximo internamente.

