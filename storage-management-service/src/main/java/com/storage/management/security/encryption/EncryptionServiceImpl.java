package com.storage.management.security.encryption;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class EncryptionServiceImpl implements EncryptionService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final EncryptionConfig encryptionConfig;

    @Override
    public byte[] encrypt(byte[] data) {

        try {

            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            SecretKeySpec keySpec =
                    new SecretKeySpec(
                            encryptionConfig.getSecretKey()
                                    .getBytes(StandardCharsets.UTF_8),
                            ALGORITHM
                    );

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    keySpec,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] encryptedData = cipher.doFinal(data);

            ByteBuffer buffer =
                    ByteBuffer.allocate(iv.length + encryptedData.length);

            buffer.put(iv);
            buffer.put(encryptedData);

            return buffer.array();

        } catch (Exception ex) {
            throw new RuntimeException("Error while encrypting file.", ex);
        }
    }

    @Override
    public byte[] decrypt(byte[] encryptedData) {

        try {

            ByteBuffer buffer = ByteBuffer.wrap(encryptedData);

            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);

            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);

            SecretKeySpec keySpec =
                    new SecretKeySpec(
                            encryptionConfig.getSecretKey()
                                    .getBytes(StandardCharsets.UTF_8),
                            ALGORITHM
                    );

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    keySpec,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            return cipher.doFinal(cipherText);

        } catch (Exception ex) {
            throw new RuntimeException("Error while decrypting file.", ex);
        }
    }
}