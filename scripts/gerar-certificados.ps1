$ErrorActionPreference = "Stop"

$openssl = "C:\Program Files\Git\usr\bin\openssl.exe"
$ip      = "10.0.0.76"
$caDir   = "$HOME\saac-ca"                  # CA fica FORA do projeto
$tlsDir  = "$PSScriptRoot\..\keys\tls"      # ignorado pelo Git

function Invoke-OpenSsl {
    & $openssl @args
    if ($LASTEXITCODE -ne 0) { throw "Falha no OpenSSL" }
}

New-Item -ItemType Directory -Force $caDir, $tlsDir | Out-Null

# 1. CA interna (criada uma unica vez; pede uma senha)
if (-not (Test-Path "$caDir\ca.key")) {
    Invoke-OpenSsl req -x509 -newkey rsa:4096 -sha256 -days 3650 `
        -keyout "$caDir\ca.key" -out "$caDir\ca.crt" `
        -subj "/CN=ADBC Internal CA" `
        -addext "basicConstraints=critical,CA:TRUE" `
        -addext "keyUsage=critical,keyCertSign,cRLSign"
}

# 2. Chave e requisicao do servidor
Invoke-OpenSsl req -newkey rsa:2048 -nodes `
    -keyout "$tlsDir\server.key" -out "$tlsDir\server.csr" -subj "/CN=$ip"

# 3. Extensoes (SAN = enderecos aceitos pelo certificado)
@"
basicConstraints=CA:FALSE
keyUsage=critical,digitalSignature,keyEncipherment
extendedKeyUsage=serverAuth
subjectAltName=IP:$ip,IP:127.0.0.1,DNS:localhost
"@ | Set-Content -Encoding ascii "$tlsDir\server.ext"

# 4. Assinatura pela CA
Invoke-OpenSsl x509 -req -in "$tlsDir\server.csr" `
    -CA "$caDir\ca.crt" -CAkey "$caDir\ca.key" -CAcreateserial `
    -out "$tlsDir\server.crt" -days 397 -sha256 -extfile "$tlsDir\server.ext"

Copy-Item "$caDir\ca.crt" "$tlsDir\ca.crt" -Force
Invoke-OpenSsl verify -CAfile "$tlsDir\ca.crt" "$tlsDir\server.crt"
