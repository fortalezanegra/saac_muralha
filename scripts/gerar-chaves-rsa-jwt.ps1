$ErrorActionPreference = "Stop"

$openssl = "C:\Program Files\Git\usr\bin\openssl.exe"
$root    = Split-Path $PSScriptRoot -Parent
$keys    = Join-Path $root "keys"
$private = Join-Path $keys "private.pem"
$public  = Join-Path $keys "public.pem"

function Invoke-OpenSsl {
    & $openssl @args
    if ($LASTEXITCODE -ne 0) { throw "Falha no OpenSSL" }
}

# Só gera se o Git estiver ignorando as chaves
git -C $root check-ignore -q keys/private.pem
if ($LASTEXITCODE -ne 0) { throw "Adicione keys/ ao .gitignore antes de continuar." }

New-Item -ItemType Directory -Force $keys | Out-Null

# Chave privada (nunca sobrescreve)
if (Test-Path $private) {
    Write-Warning "private.pem já existe e foi mantida."
} else {
    Invoke-OpenSsl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out $private
}

# Chave pública (sempre derivada da privada atual)
Invoke-OpenSsl pkey -in $private -pubout -out $public

Get-Content $private -TotalCount 1
Get-Content $public -TotalCount 1
Write-Host "Chaves prontas em $keys" -ForegroundColor Green
