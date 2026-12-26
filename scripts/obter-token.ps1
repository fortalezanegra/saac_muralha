# Testa o fluxo Authorization Code + PKCE do saac_muralha
$base        = "https://10.0.0.76:8084"
$redirectUri = "https://localhost:4200/callback"

# 1. Gera o par PKCE
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$verifier = [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+','-').Replace('/','_')
$hash = [Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::ASCII.GetBytes($verifier))
$challenge = [Convert]::ToBase64String($hash).TrimEnd('=').Replace('+','-').Replace('/','_')

# 2. Abre o login no navegador
Start-Process "$base/oauth2/authorize?response_type=code&client_id=saac-frontend&redirect_uri=$redirectUri&scope=openid%20profile&code_challenge=$challenge&code_challenge_method=S256"

# 3. Troca o código pelo token
$code = Read-Host "Cole o valor de 'code' da barra de endereco"
curl.exe -k -X POST "$base/oauth2/token" `
    -d "grant_type=authorization_code" `
    -d "client_id=saac-frontend" `
    -d "redirect_uri=$redirectUri" `
    -d "code=$code" `
    -d "code_verifier=$verifier"
