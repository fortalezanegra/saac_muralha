# Modelo de configuração: copie para .env e preencha.
# Este arquivo é versionado: NUNCA coloque senhas reais.

# Servidor
SERVER_ADDRESS=0.0.0.0
SERVER_PORT=8084

# Authorization Server (sem barra no final)
AUTH_ISSUER_URL=http://10.0.0.76:8084

# Banco de dados (host:porta)
DB_SERVER=10.0.1.10:3306
DB_NAME=saac_auth
DB_USERNAME=seu_usuario
DB_PASSWORD=sua_senha

# Chaves RSA (assinatura dos tokens)
JWT_PRIVATE_KEY_PATH=keys/private.pem
JWT_PUBLIC_KEY_PATH=keys/public.pem

# Origens permitidas no CORS, separadas por vírgula
CORS_ALLOWED_ORIGINS=http://127.0.0.1:4200,http://10.0.0.76:4200
