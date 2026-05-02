# Arquitetura

## Visão geral

A aplicação é organizada em camadas, com separação entre configuração, domínio, infraestrutura e tratamento de exceções.

### Camadas principais

- **`config/`**: segurança, WebSocket, IA e outras configurações da aplicação.
- **`domain/`**: regras de negócio e casos de uso por contexto.
- **`infrastructure/`**: integrações, contratos, componentes reutilizáveis e utilitários técnicos.
- **`exceptions/`**: exceções de negócio e handler global de erros.

## Entrada da aplicação

O boot da aplicação acontece em `com.projeto.ProjetoApplication`, anotada com `@SpringBootApplication`.

## Módulos de domínio

### `domain/ai`

Responsável pelo fluxo de upload, processamento e parsing assistido por IA.

Componentes principais:

- `AiController`
- `AiProcessingService`
- `AiParserService`
- `LoadPromptService`

### `domain/extract`

Responsável pelo ciclo de vida dos extratos.

Componentes principais:

- `ExtractController`
- `ExtractService`
- `ExtractRepository`
- `ExtractMapper`

### `domain/transaction`

Responsável por persistir e consultar transações financeiras.

Componentes principais:

- `TransactionController`
- `TransactionService`
- `TransactionRepository`
- `TransactionMapper`

### `domain/dashboard`

Responsável pelas consultas agregadas e indicadores financeiros.

Componentes principais:

- `DashboardController`
- `DashboardService`
- `DashboardRepository`

### `domain/user`

Responsável por usuários, autenticação e carregamento de `UserDetails`.

Componentes principais:

- `UserService`
- `CustomUserDetailsService`
- `UserRepository`

## Infraestrutura

### Processamento de arquivos

O contrato `FileProcessorService` define como cada tipo de arquivo deve ser processado.

Implementações atuais:

- `PdfFileService`
- `CsvFileService`
- `XlsxFileService`

A classe abstrata `BaseFileProcessorService` centraliza:

- extração de texto;
- envio de status via WebSocket;
- chamada ao parser de IA.

### Extração de texto

O contrato `TextExtractor` representa a extração de texto de um `MultipartFile`.

Implementações esperadas no pacote `infrastructure/util`:

- `PdfTextExtractor`
- `CsvTextExtractor`
- `XlsxTextExtractor`

### WebSocket

O suporte a mensagens em tempo real é composto por:

- `WebSocketConfig`
- `StompAuthChannelInterceptor`
- `WebSocketNotifier`
- DTOs em `infrastructure/websocket/dto`

## Segurança

A segurança é baseada em JWT:

- `SecurityConfig` define a cadeia de filtros e as rotas públicas.
- `JwtAuthenticationFilter` lê o header `Authorization` e popula o contexto de segurança.
- `JwtTokenProvider` gera e valida tokens.
- `RefreshTokenService` gerencia o refresh token persistido.

## Fluxo de processamento

```mermaid
flowchart TD
    A[Upload de arquivo] --> B[AiController]
    B --> C[AiProcessingService]
    C --> D[ExtractService.createExtract]
    D --> E[Validação do arquivo]
    E --> F[Escolha do FileProcessorService]
    F --> G[Extração de texto]
    G --> H[AiParserService.parse]
    H --> I[AssistantAiService + prompt]
    I --> J[TransactionService.createTransactions]
    J --> K[Persistência em banco]
    J --> L[WebSocket: PROCESSING_DONE]
```

## Regras de negócio centrais

- upload aceito apenas para `.pdf`, `.csv` e `.xlsx`;
- arquivos com mais de `10MB` são rejeitados;
- nomes duplicados de extrato são bloqueados;
- transações retornadas pela IA precisam conter:
  - `localTransfer`
  - `category`
  - `type` (`IN` ou `OUT`)
  - `amount > 0`
- um usuário só acessa os próprios extratos e transações.

