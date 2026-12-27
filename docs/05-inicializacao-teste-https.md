# Etapa 5: Inicialização e teste do HTTPS

## Objetivo
Validar a inicialização, a conexão com o banco e o acesso por HTTPS.

## Pré-requisitos
- Java 21.
- Certificados em `keys/tls/` (`ca.crt`, `server.crt`, `server.key`).
- Chaves JWT em `keys/` (`private.pem`, `public.pem`).
- `.env` preenchido.
- MariaDB em `10.0.1.10`, com o banco `saac_auth` e suas tabelas.

## Inicialização
```powershell
.\mvnw.cmd spring-boot:run
```

Linhas esperadas no log:
```text
HikariPool-1 - Start completed.
Tomcat started on port 8084 (https)
Started SaacMuralhaApplication
```

## Teste do HTTPS
Em outro terminal:
```powershell
curl.exe -i --ssl-no-revoke --cacert .\keys\tls\ca.crt https://10.0.0.76:8084/oauth2/jwks
```

Resultado esperado: `HTTP/1.1 200` e um JSON com a chave **pública**.

`--ssl-no-revoke` é necessário porque a CA local não oferece consulta de revogação. O certificado continua sendo validado.

## Problemas encontrados

| Erro | Causa | Solução |
|---|---|---|
| `Failed to determine a suitable driver class` | URL do banco não carregada | Conferir `application.properties` e `.env` |
| `Connection refused` em `10.0.0.76` | Servidor de banco incorreto | Usar `10.0.1.10` |
| `Could not resolve placeholder 'jwt.expiration-ms'` | Classes antigas do JWT manual | Remover as classes |

## Pendências
- Confirmar a inicialização pelo Maven (`mvnw`).

## Situação
HTTPS e `/oauth2/jwks` validados em 27/12/2026.
