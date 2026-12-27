# Testa o fluxo Authorization Code + PKCE do saac_muralha
$base        = "https://10.0.0.76:8084"
$redirectUri = "https://127.0.0.1:4200/callback"

# 1. Gera o par PKCE
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$verifier = [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+','-').Replace('/','_')
$hash = [Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::ASCII.GetBytes($verifier))
$challenge = [Convert]::ToBase64String($hash).TrimEnd('=').Replace('+','-').Replace('/','_')

# 2. Abre o login no navegador
Start-Process "$base/oauth2/authorize?response_type=code&client_id=saac-frontend&redirect_uri=$redirectUri&scope=openid%20profile&code_challenge=$challenge&code_challenge_method=S256"

# 3. Troca o código pelo token (-k apenas em desenvolvimento)
$code = (Read-Host "Cole o valor de 'code' da barra de endereco").Trim()
$response = curl.exe -k -s -X POST "$base/oauth2/token" `
    -d "grant_type=authorization_code" `
    -d "client_id=saac-frontend" `
    --data-urlencode "redirect_uri=$redirectUri" `
    --data-urlencode "code=$code" `
    -d "code_verifier=$verifier" | ConvertFrom-Json

if (-not $response.access_token) {
    Write-Host "Falha ao obter token: $($response.error)" -ForegroundColor Red
    return
}
Write-Host "Token obtido (expira em $($response.expires_in)s)" -ForegroundColor Green

# 4. Testa o endpoint protegido
Write-Host "`nSem token (esperado 401 ou 302):"
curl.exe -k -s -o NUL -w "%{http_code}`n" -H "Accept: application/json" "$base/userinfo"

Write-Host "`nCom token (esperado 200):"
curl.exe -k -s -o NUL -w "%{http_code}`n" -H "Authorization: Bearer $($response.access_token)" "$base/userinfo"
