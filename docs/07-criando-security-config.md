# SecurityConfig

## Objetivo
Definir as regras de segurança da aplicação: endpoints OAuth2/OIDC, tela de login,
cliente autorizado, validação de JWT e CORS.

**Arquivo:** `src/main/java/br/com/adbc/saac_muralha/config/SecurityConfig.java`

`@Configuration` indica que a classe declara componentes, e cada `@Bean` registra
um objeto gerenciado pelo Spring.

## 1. Cadeia do Authorization Server

```java
@Bean
@Order(1)
SecurityFilterChain authorizationServerChain(HttpSecurity http) throws Exception {
    http
        .oauth2AuthorizationServer(server -> {
            http.securityMatcher(server.getEndpointsMatcher());
            server.oidc(Customizer.withDefaults());
        })
        .cors(Customizer.withDefaults())
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                new LoginUrlAuthenticationEntryPoint("/login"),
                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
    return http.build();
}
```

- `@Order(1)`: esta cadeia é avaliada primeiro.
- `securityMatcher`: limita a cadeia aos endpoints do servidor de autorização (`/oauth2/*`, `/.well-known/*` etc.).
- `oidc`: ativa o OpenID Connect (ID token, `/userinfo`, logout).
- `cors`: aplica a política definida na seção 6.
- `authenticated`: exige autenticação; os endpoints públicos do protocolo são tratados pelos próprios filtros.
- `exceptionHandling`: redireciona o navegador não autenticado para `/login`.

## 2. Cadeia padrão

```java
@Bean
@Order(2)
SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
    http
        .cors(Customizer.withDefaults())
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .formLogin(Customizer.withDefaults());
    return http.build();
}
```

Protege todas as demais rotas e fornece a tela de login padrão (`formLogin`).

## 3. Cliente OAuth2 (`registeredClientRepository`)

| Configuração | Função |
|---|---|
| `withId(UUID...)` | Identificador interno do registro. |
| `clientId("saac-frontend")` | Identificador público do frontend. |
| `ClientAuthenticationMethod.NONE` | Cliente público, sem segredo. |
| `AUTHORIZATION_CODE` | Fluxo de login por código de autorização. |
| `redirectUri` | Único destino de retorno aceito (`https://localhost:4200/callback`). |
| `OPENID`, `PROFILE` | Dados de identidade que o cliente pode pedir. |
| `requireProofKey(true)` | Exige PKCE, que protege contra o roubo do código. |
| `accessTokenTimeToLive` | Validade do token, vinda de `jwt.expiration-ms` (15 min por padrão). |
| `InMemoryRegisteredClientRepository` | Guarda o cliente em memória. |

## 4. `authorizationServerSettings`
Define o `issuer`, o endereço que identifica o emissor dos tokens, lido de
`spring.security.oauth2.authorizationserver.issuer` (variável `AUTH_ISSUER_URL`).

## 5. `jwtDecoder`
Valida a assinatura dos JWTs com as chaves do `JwtConfig`. Atende endpoints como
`/userinfo`; a proteção das APIs próprias por token ainda não foi configurada.

## 6. `corsConfigurationSource`
Permite chamadas do navegador vindas das origens em `cors.allowed-origins`, com os
métodos `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS` e os cabeçalhos `Authorization`
e `Content-Type`, em todas as rotas (`/**`).

## 7. Usuário de teste (`userDetailsService`)

```java
@Bean
UserDetailsService userDetailsService(@Value("${DEV_USER_PASSWORD}") String password) {
    return new InMemoryUserDetailsManager(
            User.withUsername("user")
                    .password("{noop}" + password) // somente para teste
                    .roles("USER")
                    .build());
}
```

| Trecho | Função |
|---|---|
| `UserDetailsService` | Interface que o Spring Security usa para buscar o usuário no login. |
| `@Value("${DEV_USER_PASSWORD}")` | Lê a senha do `.env`, fora do código versionado. |
| `InMemoryUserDetailsManager` | Mantém o usuário em memória. |
| `withUsername("user")` | Define o login. |
| `{noop}` | Indica senha sem hash, aceitável apenas em teste. |
| `roles("USER")` | Atribui o papel `ROLE_USER`. |

Sem `DEV_USER_PASSWORD` definida, a aplicação não inicia. Em produção, substituir por usuários no banco com senha em hash (BCrypt).


## Limitações atuais
- - Usuário de teste `user` em memória, com senha definida em `DEV_USER_PASSWORD`.
- Cliente fixo no código e autorizações perdidas ao reiniciar.
- Clientes públicos não recebem refresh token, então `jwt.refresh-token.expiration-days` ainda não é usado.
