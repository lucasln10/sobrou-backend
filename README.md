# Sobrou

Aplicação Java/Spring Boot para organização financeira com importação de extratos bancários, processamento assistido por IA, geração de transações, dashboard analítico, autenticação JWT e atualização de status em tempo real via WebSocket.

## Visão geral

O sistema recebe arquivos de extrato (`.pdf`, `.csv`, `.xlsx`), valida o conteúdo, cria um registro de extrato, extrai texto do arquivo, envia esse texto para um modelo de IA e persiste as transações retornadas.

Além disso, a aplicação oferece:

- autenticação com `JWT` e `refresh token` em cookie HTTP-only;
- cadastro e consulta do usuário autenticado;
- listagem e exclusão de extratos;
- listagem de transações com filtros por data;
- dashboard com consolidação financeira;
- notificações em tempo real via WebSocket/STOMP.

## Stack principal

- Java 21
- Spring Boot 3.4.1
- Spring Web / WebFlux
- Spring Security
- Spring Data JPA
- MySQL
- RabbitMQ
- WebSocket/STOMP
- LangChain4j + Ollama
- JJWT
- MapStruct
- Apache POI / PDFBox / Commons CSV

## Estrutura do projeto

```text
src/main/java/com/projeto
├── config
│   ├── ai
│   ├── security
│   └── websocket
├── domain
│   ├── ai
│   ├── dashboard
│   ├── extract
│   ├── transaction
│   └── user
├── exceptions
└── infrastructure
    ├── interfaces
    ├── sendToAi
    ├── util
    └── websocket
```

## Fluxo principal da aplicação

1. O usuário faz login em `/auth/login`.
2. A aplicação gera um `access token` e um `refresh token`.
3. O frontend abre conexão WebSocket em `/ws` e envia o token JWT no header `Authorization` durante o `CONNECT`.
4. O usuário faz upload de um extrato em `/api/transactions/upload`.
5. O extrato é validado e persistido.
6. O arquivo é processado pelo parser adequado (`pdf`, `csv` ou `xlsx`).
7. O texto é enviado para a IA configurada em `AssistantConfig`.
8. As transações retornadas são persistidas.
9. O backend envia eventos de progresso para o usuário autenticado via WebSocket.

## Pré-requisitos

Para executar localmente, você normalmente precisa de:

- JDK 21
- Maven 3.9+ ou o wrapper `mvnw`
- MySQL em `localhost:3306`
- RabbitMQ em `localhost:5672`
- Um backend de IA compatível com `Ollama` em `http://localhost:11434`

## Variáveis de ambiente

O arquivo `src/main/resources/application.properties` referencia as seguintes variáveis:

- `JWT_SECRET`
- `JWT_EXPIRATION`
- `JWT_REFRESH_EXPIRATION`

Exemplo em `.env`:

```env
JWT_SECRET=base64_com_chave_forte
JWT_EXPIRATION=3600000
JWT_REFRESH_EXPIRATION=604800000
```

## Configuração local

### Banco de dados

A aplicação usa MySQL por padrão:

- URL: `jdbc:mysql://localhost:3306/sobrou`
- usuário: `root`
- senha: `root`

O Hibernate está configurado com `ddl-auto=update`.

### RabbitMQ

Configurado em:

- host: `localhost`
- porta: `5672`
- usuário: `user`
- senha: `password`

Filas/exchanges principais:

- `done_transactions`
- `transactions`
- `transactions.done`
- `processor`

### IA

A IA é configurada em `AssistantConfig` com:

- base URL: `http://localhost:11434`
- modelo: `gpt-oss:120b-cloud`

O prompt carregado por padrão é `src/main/resources/prompts/v1.txt`.

## Como executar

### Com Maven Wrapper

```powershell
.\mvnw spring-boot:run
```

### Executando os testes

```powershell
.\mvnw test
```

### Build do projeto

```powershell
.\mvnw clean package
```

## Endpoints principais

### Autenticação

- `POST /auth/login`
- `GET /auth/refresh`
- `POST /auth/logout`
- `GET /auth/me`
- `POST /auth/register`

### Extratos

- `GET /api/extract/getAll`
- `DELETE /api/extract/delete`

### Transações

- `GET /api/transactions`
- `POST /api/transactions/upload`

### Dashboard

- `GET /api/dashboard`
- `GET /api/dashboard/monthly`

## WebSocket

- endpoint: `/ws`
- broker: `/queue`, `/topic`
- destino do usuário: `/user/queue/status`

Os eventos de processamento usam o tipo `PROCESSING_STATUS` e mensagens como:

- `Processamento iniciado`
- `Arquivo Validado`
- `Texto extraido`
- `IA processando texto`
- `Pronto`

## Documentação complementar

- [`docs/arquitetura.md`](docs/arquitetura.md)
- [`docs/execucao-local.md`](docs/execucao-local.md)
- [`docs/autenticacao-e-seguranca.md`](docs/autenticacao-e-seguranca.md)
- [`docs/api.md`](docs/api.md)
- [`docs/websocket.md`](docs/websocket.md)
- [`docs/ia-processamento.md`](docs/ia-processamento.md)
- [`docs/testes.md`](docs/testes.md)

## Observações importantes

- O cookie do `refresh token` está com `.secure(false)` no ambiente local.
- O endpoint de WebSocket está liberado na configuração de segurança; a autenticação é feita no `CONNECT` STOMP.
- O upload aceita apenas arquivos `.pdf`, `.csv` e `.xlsx` com até `10MB`.

