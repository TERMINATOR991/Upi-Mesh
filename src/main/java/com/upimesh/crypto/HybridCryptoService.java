package com.upimesh.crypto;

import com.upimesh.model.PaymentInstruction;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.security.SecureRandom;
import java.util.Base64;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upimesh.model.MeshPacket;

import java.time.Instant;
import java.util.UUID;

@Service
public class HybridCryptoService {

    private final ServerKeyHolder serverKeyHolder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public HybridCryptoService(ServerKeyHolder serverKeyHolder) {
        this.serverKeyHolder = serverKeyHolder;
    }

    public String hash(String ciphertext) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
                ciphertext.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder result = new StringBuilder();

        for (byte b : hash) {
            result.append(String.format("%02x", b));
        }

        return result.toString();
    }

    public String encrypt(String plaintext) throws Exception {

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256);

        SecretKey aesKey = keyGenerator.generateKey();

        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);

        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");

        aesCipher.init(
                Cipher.ENCRYPT_MODE,
                aesKey,
                new GCMParameterSpec(128, iv)
        );

        byte[] encryptedData =
                aesCipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");

        rsaCipher.init(
                Cipher.ENCRYPT_MODE,
                serverKeyHolder.getPublicKey()
        );

        byte[] encryptedKey = rsaCipher.doFinal(aesKey.getEncoded());

        return Base64.getEncoder().encodeToString(encryptedKey)
                + ":"
                + Base64.getEncoder().encodeToString(iv)
                + ":"
                + Base64.getEncoder().encodeToString(encryptedData);
    }

    public String decrypt(String ciphertext) throws Exception {

        String[] parts = ciphertext.split(":");

        byte[] encryptedKey = Base64.getDecoder().decode(parts[0]);
        byte[] iv = Base64.getDecoder().decode(parts[1]);
        byte[] encryptedData = Base64.getDecoder().decode(parts[2]);

        Cipher rsaCipher =
                Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");

        rsaCipher.init(
                Cipher.DECRYPT_MODE,
                serverKeyHolder.getPrivateKey()
        );

        byte[] aesKeyBytes = rsaCipher.doFinal(encryptedKey);

        SecretKey aesKey =
                new SecretKeySpec(aesKeyBytes, "AES");

        Cipher aesCipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        aesCipher.init(
                Cipher.DECRYPT_MODE,
                aesKey,
                new GCMParameterSpec(128, iv)
        );

        byte[] decryptedData =
                aesCipher.doFinal(encryptedData);

        return new String(
                decryptedData,
                StandardCharsets.UTF_8
        );
    }

    public MeshPacket createPacket(
            String senderId,
            String receiverId,
            double amount
    ) throws Exception {

        PaymentInstruction instruction =
                new PaymentInstruction(
                        senderId,
                        receiverId,
                        amount,
                        System.currentTimeMillis()
                );

        String json = objectMapper.writeValueAsString(instruction);

        String ciphertext = encrypt(json);

        return new MeshPacket(
                UUID.randomUUID().toString(),
                5,
                Instant.now(),
                ciphertext
        );
    }
}