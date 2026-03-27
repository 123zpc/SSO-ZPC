package com.zpc.sso.server.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.zpc.sso.server.service.SigningKeyService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
public class JwtConfig {

    @Bean
    public SigningKeyService.JwtKeyMaterial jwtKeyMaterial(SigningKeyService signingKeyService) {
        return signingKeyService.loadActiveKey();
    }

    @Bean
    public JwtEncoder jwtEncoder(SigningKeyService.JwtKeyMaterial keyMaterial) {
        RSAKey rsaKey = new RSAKey.Builder(keyMaterial.publicKey())
                .privateKey(keyMaterial.keyPair().getPrivate())
                .keyID(keyMaterial.keyId())
                .build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(rsaKey));
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtDecoder jwtDecoder(SigningKeyService.JwtKeyMaterial keyMaterial) {
        return NimbusJwtDecoder.withPublicKey(keyMaterial.publicKey()).build();
    }
}
