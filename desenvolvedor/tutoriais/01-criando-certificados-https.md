# Etapa 1: Certificados HTTPS (desenvolvimento local)

## Objetivo
Criar a CA interna `ADBC Internal CA` e o certificado do servidor para
`https://10.0.0.76:8084`.

## Pré-requisitos
- Windows com PowerShell 5.1 ou superior
- Git for Windows (fornece o OpenSSL)
- `keys/` e `.env` listados no `.gitignore`

## Script gerador: `scripts/gerar-certificados.ps1`

```powershell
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
```

## Passo a passo (na raiz do projeto)

### 1. Gerar os certificados
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\gerar-certificados.ps1
```
- Na primeira execução, crie e confirme a senha da CA (nada aparece ao digitar).
- Informe a mesma senha para assinar o certificado do servidor.
- Resultado esperado: `server.crt: OK`.

### 2. Confiar na CA
```powershell
certutil -user -addstore Root "$HOME\saac-ca\ca.crt"
```
Clique em **Sim** no aviso (ele pode ficar atrás de outras janelas).

### 3. Confirmar a instalação
```powershell
Get-ChildItem Cert:\CurrentUser\Root | Where-Object Subject -eq "CN=ADBC Internal CA"
```

### 4. Confirmar que nada sensível irá para o Git
```powershell
git status --ignored
```
`keys/` deve aparecer em **Ignored files**.

## Arquivos gerados

| Arquivo | Uso | Sigiloso |
|---|---|---|
| `$HOME\saac-ca\ca.key` | Assina certificados | **Sim** |
| `$HOME\saac-ca\ca.crt` | Instalado nos clientes | Não |
| `keys/tls/server.key` | TLS do servidor (sem senha) | **Sim** |
| `keys/tls/server.crt` | TLS do servidor | Não |

## Manutenção
- O certificado do servidor vale **397 dias** e a CA, **10 anos**.
- Para renovar ou trocar o IP (`$ip`), execute o script novamente e reinicie a aplicação.
- Guarde a senha da CA em um gerenciador de senhas.
