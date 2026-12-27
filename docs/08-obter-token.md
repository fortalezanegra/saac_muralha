# Obtenção de token (Authorization Code + PKCE)

## Objetivo
Testar o login e a emissão de tokens sem frontend.

## Script: `scripts/obter-token.ps1`

```powershell
$ErrorActionPreference = "Stop"

$issuer   = "https://10.0.0.76:8084"
$clientId = "saac-frontend"
$redirect = "http://localhost:4200/callback"   # igual a APP_FRONTEND_URL + /callback
$ca       = Join-Path $PSScriptRoot "..\keys\tls\ca.crt"

function ConvertTo-Base64Url([byte[]]$bytes) {
    [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')
}
function New-RandomValue {
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    ConvertTo-Base64Url $bytes
}

$verifier  = New-RandomValue
$state     = New-RandomValue
$sha       = [Security.Cryptography.SHA256]::Create()
$challenge = ConvertTo-Base64Url $sha.ComputeHash([Text.Encoding]::ASCII.GetBytes($verifier))

$url = "$issuer/oauth2/authorize?response_type=code&client_id=$clientId" +
       "&redirect_uri=$([uri]::EscapeDataString($redirect))" +
       "&scope=openid%20profile&state=$state" +
       "&code_challenge=$challenge&code_challenge_method=S256"
Start-Process $url

$callback = Read-Host "Cole a URL completa do callback"
if ($callback -notmatch "[?&]state=$state(&|$)") { throw "state não confere" }
if ($callback -notmatch "[?&]code=([^&]+)") { throw "code não encontrado" }
$code = $Matches[1]

curl.exe -s --ssl-no-revoke --cacert $ca "$issuer/oauth2/token" `
    --data-urlencode "grant_type=authorization_code" `
    --data-urlencode "client_id=$clientId" `
    --data-urlencode "code=$code" `
    --data-urlencode "redirect_uri=$redirect" `
    --data-urlencode "code_verifier=$verifier"
```

## Execução
Com a aplicação rodando:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\obter-token.ps1
```
1. Entre com o usuário `user`.
2. `ERR_CONNECTION_REFUSED` no callback é esperado sem o frontend.
3. Copie a URL completa da barra de endereço e cole no terminal (o código vale 5 minutos, uso único).

## Resposta

| Campo | Significado |
|---|---|
| `access_token` | JWT para acessar APIs |
| `id_token` | Identidade do usuário (OIDC) |
| `token_type` | `Bearer` |
| `scope` | `openid profile` |
| `expires_in` | Validade restante, em segundos |

## Cuidados
- O PKCE impede o uso de um código interceptado sem o `verifier`.
- Nunca salve tokens ou senhas em arquivos versionados.
