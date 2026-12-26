package br.com.adbc.saac_muralha.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.converter.RsaKeyConverters;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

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

            // O "kid" derivado da chave continua igual após reiniciar
            RSAKey rsaKey = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyIDFromThumbprint()
                    .build();

            return new ImmutableJWKSet<>(new JWKSet(rsaKey));
        }
    }
}
