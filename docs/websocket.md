# WebSocket

## Visão geral

O sistema envia eventos de progresso do processamento para o usuário autenticado em tempo real.

## Endpoint

- STOMP endpoint: `/ws`

## Broker

Configurado em `WebSocketConfig`:

- broker simples: `/queue`, `/topic`
- prefixo de destino por usuário: `/user`

## Autenticação

A conexão STOMP deve enviar o header:

```http
Authorization: Bearer <access_token>
```

Esse token é validado no `StompAuthChannelInterceptor` durante o `CONNECT`.

## Destino do usuário

O backend envia mensagens para:

- `/user/queue/status`

## DTOs usados

### `WebSocketMessageDTO`

```json
{
  "type": "PROCESSING_STATUS",
  "message": "Texto extraido",
  "payload": {
    "extractId": "123",
    "name": "extrato.pdf"
  }
}
```

### `ProcessingPayloadDTO`

Contém:

- `extractId`
- `name`

## Eventos principais

O enum `WebSocketEventType` contém:

- `PROCESSING_STATUS`
- `PROCESSING_STARTED`
- `PROCESSING_VALIDATED`
- `PROCESSING_PROGRESS`
- `PROCESSING_DONE`
- `PROCESSING_ERROR`

## Mensagens emitidas no fluxo

- `Processamento iniciado`
- `Arquivo Validado`
- `Texto extraido`
- `IA processando texto`
- `Pronto`

## Onde os eventos são disparados

- `AiProcessingService`
- `ExtractService`
- `BaseFileProcessorService`
- `AiParserService`
- `TransactionService`

## Exemplo de assinatura no frontend

1. Conectar em `/ws`.
2. Enviar o JWT no `Authorization` durante o `CONNECT`.
3. Assinar o destino `/user/queue/status`.
4. Atualizar a UI conforme o `message` recebido.

