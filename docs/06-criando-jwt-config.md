# JwtConfig

## Objetivo
Carregar o par de chaves RSA dos arquivos PEM e disponibilizá-lo ao Spring como um
`JWKSource`, usado para assinar e validar os JWTs. A classe **não gera tokens**:
quem os emite é o Spring Authorization Server.

- **Arquivo:** `src/main/java/br/com/adbc/saac_muralha/config/JwtConfig.java`
- **Chave privada:** assina os tokens e nunca deve sair do servidor.
- **Chave pública:** valida a assinatura e pode ser distribuída.

## Código

```java
@Configuration
public class JwtConfig {

    @Bean
    JWKSource<SecurityContext> jwkSource(
            @Value("${jwt.private-key-path}") Path privateKeyPath,
            @Value("${jwt.public-key-path}") Path publicKeyPath)
            throws IOException, JOSEException {

        try (InputStream privateStream = Files.newInputStream(privateKeyPath);
             InputStream publicStream = Files.newInputStream(publicKeyPath)) {

            RSAPrivateKey privateKey = RsaKeyConverters.pkcs8().convert(privateStream);
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(publicStream);

            RSAKey rsaKey = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyIDFromThumbprint()
                    .build();

            return new ImmutableJWKSet<>(new JWKSet(rsaKey));
        }
    }
}
```

## Explicação

| Trecho | Função |
|---|---|
| `@Configuration` | Indica que a classe declara componentes do Spring. |
| `@Bean` | Registra o retorno do método como objeto gerenciado, injetável em outras classes. |
| `JWKSource<SecurityContext>` | Fonte de chaves no formato JWK (JSON Web Key), da biblioteca Nimbus. |
| `@Value(...)` | Injeta os caminhos definidos no `application.properties`. |
| `throws IOException, JOSEException` | Falhas de leitura ou de montagem da chave interrompem a inicialização. |
| `try (...)` | Fecha os arquivos automaticamente, mesmo em caso de erro. |
| `RsaKeyConverters.pkcs8()` | Converte o PEM PKCS#8 (`BEGIN PRIVATE KEY`) em `RSAPrivateKey`. |
| `RsaKeyConverters.x509()` | Converte o PEM X.509 (`BEGIN PUBLIC KEY`) em `RSAPublicKey`. |
| `RSAKey.Builder` | Une as chaves pública e privada em um JWK. |
| `keyIDFromThumbprint()` | Gera o `kid` a partir de um hash da chave pública. Vai no cabeçalho do token e não muda ao reiniciar. |
| `ImmutableJWKSet` | Conjunto fixo de chaves, carregado uma vez na inicialização. |

## Configuração

```properties
jwt.private-key-path=${JWT_PRIVATE_KEY_PATH:keys/private.pem}
jwt.public-key-path=${JWT_PUBLIC_KEY_PATH:keys/public.pem}
```

A variável de ambiente (ou do `.env`) tem prioridade; sem ela, vale o caminho após `:`.

## Segurança e limitações
- A pasta `keys/` está no `.gitignore`.
- No servidor, apenas o usuário da aplicação deve ler a chave privada.
- Trocar as chaves exige reiniciar, e os tokens antigos deixam de ser válidos.
- Não há rotação com múltiplas chaves.
