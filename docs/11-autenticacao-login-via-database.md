# Autenticação e Login: saac_muralha
Atualizado em 27/12/2026

## 1. Visão geral
Authorization Server próprio (OAuth2/OIDC), Authorization Code + PKCE, usuários no MariaDB e JWT assinado com RSA. HTTPS na porta 8084 (TLS 1.2 e 1.3).

```mermaid
sequenceDiagram
    participant C as Cliente
    participant A as saac_muralha
    participant D as MariaDB
    C->>A: GET /oauth2/authorize (code_challenge)
    A-->>C: Redireciona para /login
    C->>A: POST /login (e-mail e senha)
    A->>D: Busca usuário e permissões
    A-->>C: redirect_uri?code=...
    C->>A: POST /oauth2/token (code_verifier)
    A-->>C: access_token e id_token
```

## 2. Classes
| Classe | Responsabilidade |
|---|---|
| `SecurityConfig` | Filtros, cliente OAuth, CORS e issuer |
| `JwtConfig` | Chaves RSA; `kid` derivado da chave |
| `PasswordConfig` | BCrypt (aceita hashes sem prefixo) |
| `DatabaseUserDetailsService` | Carrega usuário e permissões |
| `LoginAttemptListener` | Falhas e bloqueio |
| `UserRepository`, `UserPermissionRepository` | Consultas |

## 3. Banco de dados (`saac_security`)
Script: `script_database_saac_muralha.sql`. O Hibernate apenas valida o schema (`ddl-auto=validate`).

| Tabela | Conteúdo |
|---|---|
| `EntityUser` | Usuário, hash da senha, unidade, estado da conta e soft delete |
| `EntityGroup` | Grupo e escopo (`GLOBAL` ou `LOCAL`) |
| `Permission` | Código `PERMISSION_<RECURSO>_<ACAO>` |
| `UserGroup` | Usuário x grupo |
| `GroupPermission` | Grupo x permissão |
| `GroupSubgroup` | Hierarquia de grupos (cada filho tem um só pai) |

`unityId` referencia o módulo Secretaria, sem FK física. A aplicação deve validá-lo.

### Permissões efetivas
- O grupo pai herda as permissões dos filhos, recursivamente.
- O escopo é o do grupo ao qual o usuário está vinculado.
- Havendo os dois escopos, prevalece `GLOBAL`.
- Authority: `<code>_<escopo>`.

## 4. Regras de login
- O login é o e-mail; usuários excluídos logicamente não são encontrados.
- Usuários inativos, bloqueados ou expirados são recusados.
- 5 senhas erradas bloqueiam por 15 minutos.
- Login bem-sucedido zera o contador e remove `lockedUntil`.
- `accountNonLocked = false` bloqueia sem prazo.

## 5. Cliente OAuth
- `saac-frontend`: público, PKCE obrigatório, escopos `openid profile`.
- Registrado em memória.
- Access token: 15 min (`auth.access-token-ttl`).
- Redirect: `${app.frontend-url}/callback`.

## 6. Configuração (`.env`)
| Variável | Padrão |
|---|---|
| `AUTH_ISSUER_URL` | obrigatória |
| `DB_SERVER`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | obrigatórias |
| `DB_SSL_MODE` | `disable` |
| `SERVER_ADDRESS` / `SERVER_PORT` | `127.0.0.1` / `8084` |
| `SSL_CERTIFICATE_PATH` | `keys/tls/server.crt` |
| `SSL_CERTIFICATE_KEY_PATH` | `keys/tls/server.key` |
| `JWT_PRIVATE_KEY_PATH` | `keys/private.pem` |
| `JWT_PUBLIC_KEY_PATH` | `keys/public.pem` |
| `APP_FRONTEND_URL`, `CORS_ALLOWED_ORIGINS` | `https://127.0.0.1:4200` |

## 7. Teste
Executar `obter-token.ps1`, autenticar e colar o `code` no terminal.

## 8. Problemas resolvidos
| Problema | Solução |
|---|---|
| `mkcert` não reconhecido | Ajustar o `PATH` |
| `invalid_request: redirect_uri` | Usar `https` e `127.0.0.1` no `.env` |

## 9. Pendências
- [ ] Incluir permissões e `unityId` no JWT (`SecurityConfig` não tem customizador).
- [ ] Configurar Resource Server para Bearer.
- [ ] Persistir clientes e autorizações no banco.
- [ ] Limitar tentativas por IP.
- [ ] Auditar logins e bloqueios.
- [ ] Ativar TLS com o banco em produção.
- [ ] Tratar e-mail de usuário excluído: o `UNIQUE` impede recadastro.
- [ ] Remover `idx_group_subgroup_child` (índice duplicado).
- [ ] Documentar a carga inicial de usuário, grupos e permissões.
- [ ] Adotar migrations (Flyway).
