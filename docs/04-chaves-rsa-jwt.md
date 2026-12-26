# Etapa 3: Chaves RSA do JWT

## Objetivo
Gerar o par de chaves que assina e valida os tokens (não é o certificado HTTPS).

## Pré-requisitos
- Git para Windows (inclui o OpenSSL).
- `keys/` no `.gitignore`.

## Script `scripts/gerar-chaves-rsa-jwt.ps1`

```powershell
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
```

## Execução
Na raiz do projeto:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\gerar-chaves-rsa-jwt.ps1
```

## Resultado esperado

```text
-----BEGIN PRIVATE KEY-----
-----BEGIN PUBLIC KEY-----
Chaves prontas em <raiz do projeto>\keys
```

## Arquivos gerados

| Arquivo | Uso |
|---|---|
| `keys/private.pem` | Assina os tokens (secreta) |
| `keys/public.pem` | Valida os tokens |

## Cuidados
- Nunca versionar nem compartilhar a chave privada.
- Trocar a chave privada invalida os tokens já emitidos.
- Em produção, gerar um par próprio no servidor.

## Situação
Concluída: chaves geradas e cabeçalhos conferidos.
