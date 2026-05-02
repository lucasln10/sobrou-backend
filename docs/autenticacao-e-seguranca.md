# Autenticação e segurança

## Visão geral

A aplicação usa autenticação baseada em JWT com refresh token em cookie HTTP-only.

Componentes principais:

- `SecurityConfig`
- `JwtAuthenticationFilter`
- `JwtTokenProvider`
- `RefreshTokenService`
- `AuthController`
- `CustomUserDetailsService`

## Como a autenticação funciona

### Login

Endpoint: `POST /auth/login`

Fluxo:

1. O backend valida usuário e senha com `AuthenticationManager`.
2. Gera um `access token` JWT.
3. Gera um `refresh token` aleatório.
4. Salva o refresh token de forma persistida e hashada.
5. Retorna o `access token` no corpo da resposta.
6. Envia o refresh token em cookie `HttpOnly`.

### Refresh

Endpoint: `GET /auth/refresh`

Fluxo:

1. O cookie `refreshToken` é lido.
2. O token é validado e comparado com o valor hashado no banco.
3. Se estiver válido e não expirado, um novo `access token` é emitido.

### Logout

Endpoint: `POST /auth/logout`

Fluxo:

1. Remove o refresh token persistido, quando presente.
2. Limpa o cookie no navegador.

## JWT

O `JwtTokenProvider`:

- decodifica a chave em Base64;
- assina tokens com HMAC;
- inclui `subject`, `issuedAt`, `expiration` e roles no token;
- valida token e monta o `Authentication`.

## Regras da cadeia de segurança

A configuração atual libera:

- `/auth/login`
- `/auth/refresh`
- `/auth/logout`
- `/auth/register`
- `/auth/me`
- `/ws/**`
- requisições `OPTIONS`

Todas as demais rotas exigem autenticação.

## WebSocket e autenticação

O filtro JWT ignora `/ws/**`, porque a autenticação do STOMP acontece no `CONNECT` via `StompAuthChannelInterceptor`.

## Observações importantes

- O cookie do refresh token está com `secure(false)` para desenvolvimento local.
- Em produção, o ideal é usar `secure(true)` e HTTPS.
- O refresh token é armazenado hashado no banco, não em texto puro.

## Endpoint `me`

`GET /auth/me` devolve `200` quando houver autenticação válida e `401` caso contrário.

