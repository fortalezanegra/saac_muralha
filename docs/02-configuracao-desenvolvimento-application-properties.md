# Etapa 2: Configuração de desenvolvimento

## Objetivo
Configurar HTTPS, banco, JWT, erros e CORS, mantendo os dados variáveis no `.env`.

## 1. `src/main/resources/application.properties`

```properties
spring.application.name=saac_muralha
spring.config.import=optional:file:.env[.properties]

# Servidor
server.address=${SERVER_ADDRESS:0.0.0.0}
server.port=${SERVER_PORT:8084}

# HTTPS
server.ssl.enabled=true
server.ssl.certificate=file:${SSL_CERTIFICATE_PATH:keys/tls/server.crt}
server.ssl.certificate-private-key=file:${SSL_CERTIFICATE_KEY_PATH:keys/tls/server.key}
server.ssl.enabled-protocols=TLSv1.3,TLSv1.2

# Authorization Server
spring.security.oauth2.authorizationserver.issuer=${AUTH_ISSUER_URL}

# Banco de dados
spring.datasource.url=jdbc:mariadb://${DB_SERVER}/${DB_NAME}?sslMode=disable
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.mariadb.jdbc.Driver

# JWT
jwt.private-key-path=${JWT_PRIVATE_KEY_PATH:keys/private.pem}
jwt.public-key-path=${JWT_PUBLIC_KEY_PATH:keys/public.pem}

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
spring.jpa.open-in-view=false

# Logs
logging.level.org.springframework=INFO
logging.level.br.com.adbrascosmopolis.saac_muralha=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=OFF
logging.level.org.springframework.transaction=INFO

# Respostas de erro (padrão seguro)
spring.web.error.include-message=${ERROR_INCLUDE_MESSAGE:never}
spring.web.error.include-binding-errors=${ERROR_INCLUDE_BINDING_ERRORS:never}
spring.web.error.include-stacktrace=${ERROR_INCLUDE_STACKTRACE:never}

# CORS
cors.allowed-origins=${CORS_ALLOWED_ORIGINS:https://localhost:4200}

app.frontend-url=${APP_FRONTEND_URL:https://localhost:4200}
auth.access-token-ttl=${AUTH_ACCESS_TOKEN_TTL:PT15M}

```

## 2. `.env.example` (versionado, sem senhas)

```properties
# Modelo: copie para .env. NUNCA versione senhas reais.
SERVER_ADDRESS=0.0.0.0
SERVER_PORT=8084
SSL_CERTIFICATE_PATH=keys/tls/server.crt
SSL_CERTIFICATE_KEY_PATH=keys/tls/server.key
AUTH_ISSUER_URL=https://10.0.0.76:8084
APP_FRONTEND_URL=http://localhost:4200
DB_SERVER=10.0.1.10:3306
DB_NAME=saac_auth
DB_USERNAME=
DB_PASSWORD=
JWT_PRIVATE_KEY_PATH=keys/private.pem
JWT_PUBLIC_KEY_PATH=keys/public.pem
CORS_ALLOWED_ORIGINS=http://localhost:4200
# Somente desenvolvimento
ERROR_INCLUDE_MESSAGE=always
ERROR_INCLUDE_BINDING_ERRORS=always
ERROR_INCLUDE_STACKTRACE=on_param
DEV_USER_PASSWORD=

```

Copie as variáveis para o `.env` (ignorado pelo Git), com os valores reais e sem aspas.

## Erros por ambiente

| Variável | Desenvolvimento | Produção (padrão) |
|---|---|---|
| `ERROR_INCLUDE_MESSAGE` | `always` | `never` |
| `ERROR_INCLUDE_BINDING_ERRORS` | `always` | `never` |
| `ERROR_INCLUDE_STACKTRACE` | `on_param` | `never` |

Em produção, não defina essas variáveis.

## Situação
A inicialização e o HTTPS serão testados após a geração das chaves RSA.
