$ErrorActionPreference = "Stop"

$openssl = "C:\Program Files\Git\usr\bin\openssl.exe"
$root    = Split-Path $PSScriptRoot -Parent
$tls     = Join-Path $root "keys\tls"
$key     = Join-Path $tls "server.key"
$crt     = Join-Path $tls "server.crt"
$ip      = "10.0.0.76"

New-Item -ItemType Directory -Force $tls | Out-Null

if ((Test-Path $key) -or (Test-Path $crt)) {
    Write-Warning "Já existe certificado ou chave em $tls. Nada foi alterado."
    return
}

# Certificado autoassinado (somente desenvolvimento)
& $openssl req -x509 -newkey rsa:2048 -nodes -days 365 `
    -keyout $key -out $crt `
    -subj "/CN=localhost" `
    -addext "subjectAltName=DNS:localhost,IP:127.0.0.1,IP:$ip"

if ($LASTEXITCODE -ne 0) { throw "Falha no OpenSSL" }

Write-Host "Certificado criado em $tls" -ForegroundColor Green
