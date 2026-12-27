# PasswordConfig

## Objetivo
Definir como as senhas são codificadas e conferidas.

**Arquivo:** `src/main/java/br/com/adbc/saac_muralha/config/PasswordConfig.java`

```java
package br.com.adbc.saac_muralha.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        DelegatingPasswordEncoder encoder =
                (DelegatingPasswordEncoder) PasswordEncoderFactories.createDelegatingPasswordEncoder();
        // Aceita também hashes BCrypt antigos, sem o prefixo {bcrypt}
        encoder.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
        return encoder;
    }
}
```

## Funcionamento
- Novas senhas são gravadas como `{bcrypt}$2a$10$...`.
- O prefixo indica o algoritmo, o que permite migrar para outro no futuro.
- Hashes sem prefixo são conferidos como BCrypt.
- `{noop}` (texto puro) também é aceito: use somente no usuário de teste e nunca grave no banco.
