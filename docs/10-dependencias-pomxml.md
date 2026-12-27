# Dependências do pom.xml

- **Projeto:** `br.com.adbc:saac_muralha:0.0.1-SNAPSHOT`
- **Java:** 21
- **Spring Boot:** 4.2.1 (`spring-boot-starter-parent` controla as versões)

## Aplicação

| Artefato | Função |
|---|---|
| `spring-boot-starter-webmvc` | API web e Tomcat |
| `spring-boot-starter-security` | Autenticação e autorização |
| `spring-boot-starter-security-oauth2-authorization-server` | OAuth2/OIDC e JWT |
| `spring-boot-starter-data-jpa` | Persistência |
| `spring-boot-starter-validation` | Validação de dados |
| `mariadb-java-client` (`runtime`) | Driver do MariaDB |

## Testes (`test`)
- `spring-boot-starter-data-jpa-test`
- `spring-boot-starter-security-oauth2-authorization-server-test`
- `spring-boot-starter-security-test`
- `spring-boot-starter-validation-test`
- `spring-boot-starter-webmvc-test`

## Build
`spring-boot-maven-plugin`: empacota e executa a aplicação.
