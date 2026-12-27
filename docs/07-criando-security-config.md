# SecurityConfig

## Objetivo
Definir os endpoints OAuth2/OIDC, o login, o cliente autorizado, a validação de JWT e o CORS.

**Arquivo:** `src/main/java/br/com/adbc/saac_muralha/config/SecurityConfig.java`

## Componentes

| Bean | Função |
|---|---|
| `authorizationServerChain` (`@Order(1)`) | Protege os endpoints OAuth2/OIDC e envia o navegador não autenticado para `/login`. |
| `defaultChain` (`@Order(2)`) | Exige autenticação nas demais rotas e fornece o `formLogin`. |
| `registeredClientRepository` | Registra o cliente Angular. |
| `authorizationServerSettings` | Define o `issuer` (`AUTH_ISSUER_URL`). |
| `jwtDecoder` | Valida os JWTs com as chaves do `JwtConfig`. |
| `corsConfigurationSource` | Libera as origens de `cors.allowed-origins`, com `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS` e os cabeçalhos `Authorization` e `Content-Type`. |
| `userDetailsService` | Usuário temporário de teste. |

## Cliente OAuth2

| Configuração | Valor |
|---|---|
| `clientId` | `saac-frontend` |
| Autenticação | `NONE` (cliente público, sem segredo) |
| Fluxo | `AUTHORIZATION_CODE` com PKCE obrigatório |
| `redirectUri` | `app.frontend-url` + `/callback` |
| `postLogoutRedirectUri` | `app.frontend-url` |
| Escopos | `openid`, `profile` |
| Validade do *access token* | `auth.access-token-ttl` (padrão `PT15M`) |
| Armazenamento | Em memória |

## Configuração
```properties
app.frontend-url=${APP_FRONTEND_URL:https://localhost:4200}
auth.access-token-ttl=${AUTH_ACCESS_TOKEN_TTL:PT15M}
```

## Usuário de teste
Login `user`, com a senha em `DEV_USER_PASSWORD`. O prefixo `{noop}` (sem hash) serve apenas para teste.

## Limitações atuais
- Usuário de teste em memória, a substituir pelos usuários do banco.
- Cliente fixo no código e autorizações perdidas ao reiniciar.
- Clientes públicos não recebem *refresh token*.
- A proteção das APIs por token ainda não foi configurada.
