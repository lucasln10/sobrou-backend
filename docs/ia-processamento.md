# IA e processamento de extratos

## Objetivo

O objetivo deste fluxo é converter um arquivo de extrato em transações estruturadas, usando extração de texto + IA para interpretar os lançamentos.

## Componentes envolvidos

- `AiController`
- `AiProcessingService`
- `ExtractService`
- `BaseFileProcessorService`
- `PdfFileService`
- `CsvFileService`
- `XlsxFileService`
- `AiParserService`
- `LoadPromptService`
- `AssistantConfig`
- `TransactionService`

## Fluxo detalhado

### 1. Upload do arquivo

O usuário envia:

- o arquivo do extrato;
- o nome do banco;
- data inicial;
- data final;
- data de referência.

### 2. Validação e criação do extrato

`ExtractService.createExtract` verifica:

- se o arquivo existe e não está vazio;
- se o nome é válido;
- se a extensão é suportada (`.pdf`, `.csv`, `.xlsx`);
- se o tamanho não ultrapassa `10MB`;
- se já existe outro extrato com o mesmo nome.

Se tudo estiver certo, o extrato é salvo com status `PROCESSING` e depois atualizado para `VALIDATED`.

### 3. Seleção do processador

`AiProcessingService` escolhe o primeiro `FileProcessorService` que suporta a extensão do arquivo.

Processadores disponíveis:

- `PdfFileService`
- `CsvFileService`
- `XlsxFileService`

### 4. Extração de texto

Cada processador usa um `TextExtractor` especializado.

### 5. Envio para a IA

`BaseFileProcessorService` chama `AiParserService.parse`.

`AiParserService`:

- carrega o prompt em `LoadPromptService`;
- envia o texto para `AssistantAiService`;
- tenta até `3` vezes;
- valida a estrutura da resposta.

### 6. Persistência das transações

Se a resposta da IA for válida, cada item vira uma transação persistida por `TransactionService.createTransactions`.

## Validação da resposta da IA

Uma resposta só é considerada válida se cada item contiver:

- `localTransfer` não nulo;
- `category` não nula;
- `type` diferente de nulo e igual a `IN` ou `OUT`;
- `amount` maior que zero.

## Prompt

O prompt usado atualmente é carregado de:

- `src/main/resources/prompts/v1.txt`

## Configuração da IA

`AssistantConfig` define:

- `OllamaChatModel`
- base URL em `ai.api.url`
- modelo em `ai.api.model`
- timeout de 300 segundos

## Resumo do fluxo

```mermaid
sequenceDiagram
    participant U as Usuário
    participant C as AiController
    participant P as AiProcessingService
    participant E as ExtractService
    participant F as FileProcessorService
    participant A as AiParserService
    participant T as TransactionService

    U->>C: Upload do extrato
    C->>P: processFile(...)
    P->>E: createExtract(...)
    P->>F: process(...)
    F->>A: parse(text, prompt)
    A->>T: createTransactions(...)
```

## Pontos de atenção

- o processamento depende de IA local/compatível com Ollama;
- a resposta da IA precisa seguir o formato esperado para não falhar na validação;
- o processamento é comunicado ao usuário via WebSocket.

