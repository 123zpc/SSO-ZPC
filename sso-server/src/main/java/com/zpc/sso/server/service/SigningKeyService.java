package com.zpc.sso.server.service;

import com.zpc.sso.server.domain.SigningKeyRecord;
import com.zpc.sso.server.repository.SigningKeyRepository;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SigningKeyService {

    private final SigningKeyRepository signingKeyRepository;

    public SigningKeyService(SigningKeyRepository signingKeyRepository) {
        this.signingKeyRepository = signingKeyRepository;
    }

    @Transactional
    public JwtKeyMaterial loadActiveKey() {
        SigningKeyRecord record = signingKeyRepository.findFirstByActiveTrueOrderByCreatedAtDesc()
                .orElseGet(this::createSigningKey);
        return new JwtKeyMaterial(record.getKeyId(), decodeKeyPair(record), toPublicPem(record));
    }

    private SigningKeyRecord createSigningKey() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();

            SigningKeyRecord record = new SigningKeyRecord();
            record.setKeyId("zpc-" + UUID.randomUUID());
            record.setPublicKeyBase64(Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
            record.setPrivateKeyBase64(Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()));
            record.setActive(true);
            return signingKeyRepository.save(record);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to create RSA signing key", exception);
        }
    }

    private KeyPair decodeKeyPair(SigningKeyRecord record) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(
                    new X509EncodedKeySpec(Base64.getDecoder().decode(record.getPublicKeyBase64())));
            PrivateKey privateKey = keyFactory.generatePrivate(
                    new PKCS8EncodedKeySpec(Base64.getDecoder().decode(record.getPrivateKeyBase64())));
            return new KeyPair(publicKey, privateKey);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load RSA signing key", exception);
        }
    }

    private String toPublicPem(SigningKeyRecord record) {
        String encoded = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8))
                .encodeToString(Base64.getDecoder().decode(record.getPublicKeyBase64()));
        return "-----BEGIN PUBLIC KEY-----\n" + encoded + "\n-----END PUBLIC KEY-----";
    }

    public record JwtKeyMaterial(String keyId, KeyPair keyPair, String publicKeyPem) {

        public RSAPublicKey publicKey() {
            return (RSAPublicKey) keyPair.getPublic();
        }
    }
}
