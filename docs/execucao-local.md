# Execução local

## Pré-requisitos

Antes de subir a aplicação, garanta os seguintes componentes:

- Java 21
- Maven ou Maven Wrapper
- MySQL local
- RabbitMQ local
- Serviço de IA compatível com Ollama em `http://localhost:11434`

## Passo a passo

### 1. Configurar as variáveis de ambiente

O projeto depende de variáveis usadas em `application.properties`:

- `JWT_SECRET`
- `JWT_EXPIRATION`
- `JWT_REFRESH_EXPIRATION`

Exemplo:

```powershell
$env:JWT_SECRET="chave-base64-forte"
$env:JWT_EXPIRATION="3600000"
$env:JWT_REFRESH_EXPIRATION="604800000"
```

### 2. Subir o MySQL

A configuração padrão aponta para:

- banco: `sobrou`
- host: `localhost`
- porta: `3306`
- usuário: `root`
- senha: `root`

Crie o banco se ele ainda não existir.

### 3. Subir o RabbitMQ

A aplicação espera conexão em:

- host: `localhost`
- porta: `5672`
- usuário: `user`
- senha: `password`

### 4. Subir o backend de IA

A configuração padrão aponta para:

- base URL: `http://localhost:11434`
- modelo: `gpt-oss:120b-cloud`

## Comandos úteis

### Rodar a aplicação

```powershell
.\mvnw spring-boot:run
```

### Rodar testes

```powershell
.\mvnw test
```

### Gerar pacote

```powershell
.\mvnw clean package
```

## Porta da aplicação

A aplicação sobe por padrão em `8080`.

## Perfis e observações

- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect`
- suporte comentado para H2 existe no `application.properties`, mas não está ativo por padrão.

## Checklist rápido

- [ ] MySQL acessível
- [ ] RabbitMQ acessível
- [ ] JWT configurado
- [ ] IA acessível em `http://localhost:11434`
- [ ] Aplicação iniciada em `8080`

