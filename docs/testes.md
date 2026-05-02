# Testes

## Estado atual

O projeto possui, no momento, um teste base:

- `src/test/java/com/projeto/ProjetoApplicationTests.java`

Esse teste usa `@SpringBootTest` para validar o carregamento do contexto da aplicação.

## Como executar

```powershell
.\mvnw test
```

## O que vale testar neste projeto

### Autenticação

- login válido
- login inválido
- refresh token expirado
- logout

### Upload e processamento

- upload de arquivo válido
- arquivo vazio
- formato não suportado
- arquivo maior que 10MB
- nome duplicado

### Transações

- listagem sem filtros
- listagem com `start` e `end`
- validação de intervalo de datas

### Dashboard

- dashboard global
- dashboard filtrado por extratos
- ano inválido
- extrato que não pertence ao usuário

### WebSocket

- autenticação no `CONNECT`
- envio de status para `/user/queue/status`

## Estratégia recomendada

1. Testes unitários para serviços de domínio.
2. Testes de integração para controllers.
3. Testes de segurança para rotas protegidas.
4. Testes de contrato para respostas de WebSocket e JSON.

## Lacunas identificadas

Ainda é recomendável adicionar testes para:

- `AuthController`
- `ExtractService`
- `TransactionService`
- `DashboardService`
- `AiParserService`
- `WebSocket` autenticado

