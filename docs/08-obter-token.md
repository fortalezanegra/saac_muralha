# Obtenção de token (Authorization Code + PKCE)

## Objetivo
Testar de ponta a ponta o login e a emissão de tokens do `saac_muralha`, sem frontend.

**Script:** `scripts/obter-token.ps1`

## Execução
Com a aplicação rodando, na raiz do projeto:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\obter-token.ps1
```

1. Entre com o usuário de teste.
2. O navegador vai para `https://localhost:4200/callback?code=...`. `ERR_CONNECTION_REFUSED` é esperado sem o frontend.
3. Cole no terminal o valor de `code` (vale 5 minutos, uso único).

## Funcionamento do script

| Etapa | Função |
|---|---|
| `$verifier` | Segredo aleatório de 32 bytes em Base64URL, criado a cada execução. |
| `$challenge` | Hash SHA-256 do `verifier`, enviado na autorização. |
| `Start-Process` | Abre `/oauth2/authorize` no navegador. |
| `Read-Host` | Recebe o código de autorização. |
| `curl.exe ... /oauth2/token` | Troca o código e o `verifier` pelos tokens. |

O servidor só entrega o token se o hash do `verifier` for igual ao `challenge`. Assim, um código interceptado não basta.

## Resposta

| Campo | Significado |
|---|---|
| `access_token` | JWT usado para acessar APIs. |
| `id_token` | JWT com a identidade do usuário (OpenID Connect). |
| `token_type` | `Bearer`: enviado em `Authorization: Bearer <token>`. |
| `scope` | Permissões concedidas: `openid profile`. |
| `expires_in` | Validade restante do `access_token`, em segundos (cerca de 15 min). |

## Principais claims do `access_token`
`sub` (usuário), `aud` (cliente), `iss` (emissor), `scope`, `iat` (emissão), `nbf` (válido a partir de), `exp` (expiração) e `jti` (ID único). O cabeçalho traz `alg: RS256` e o `kid` da chave.

## Cuidados
- `curl -k` ignora a validação do certificado: somente para testes.
- Nunca salvar tokens ou senhas em arquivos versionados.
