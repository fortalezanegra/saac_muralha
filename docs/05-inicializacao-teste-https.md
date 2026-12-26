# Etapa 5: Inicialização e teste do HTTPS

## Objetivo
Validar a inicialização da aplicação, a conexão com o banco e o acesso por HTTPS.

## Pré-requisitos
- Java 21.
- Certificados em `keys/tls/` (`ca.crt`, `server.crt`, `server.key`).
- Chaves JWT em `keys/` (`private.pem`, `public.pem`).
- MariaDB de desenvolvimento acessível em `10.0.1.10`, com o banco `saac_auth`.

## Inicialização
Na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Linhas esperadas no log:

```text
HikariPool-1 - Start completed.
Schema `saac_auth` is up to date. No migration necessary.
Tomcat started on port 8084 (https) with context path '/'
Started SaacMuralhaApplication
```

## Teste do HTTPS
Com a aplicação rodando, em outro terminal:

```powershell
curl.exe -i --ssl-no-revoke --cacert .\keys\tls\ca.crt https://localhost:8084/
```

Resultado obtido:

```text
HTTP/1.1 401
WWW-Authenticate: Basic realm="Realm", charset="UTF-8"
Strict-Transport-Security: max-age=31536000 ; includeSubDomains
```

- A conexão TLS foi validada pela CA local.
- O `401` é esperado, pois a requisição não tem autenticação.
- `--ssl-no-revoke` é necessário porque a CA local não oferece consulta de revogação. O certificado continua sendo validado.

## Problemas encontrados

| Erro | Causa | Solução |
|---|---|---|
| `Failed to determine a suitable driver class` | URL do banco não carregada na execução pelo Maven | Conferir se o `application.properties` e as variáveis de ambiente são carregados |
| `Connection refused` em `10.0.0.76` | Servidor de banco incorreto | Usar `10.0.1.10` |

## Pendências
- A segurança padrão do Spring (Basic) ainda está ativa; falta configurar o JWT.
- A inicialização bem-sucedida foi feita pelo IntelliJ; falta confirmar pelo Maven (`mvnw`).

## Situação
Concluída em 26/12/2026.
