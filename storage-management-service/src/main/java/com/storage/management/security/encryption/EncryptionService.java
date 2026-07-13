package com.storage.management.security.encryption;

public interface EncryptionService {

    byte[] encrypt(byte[] data);

    byte[] decrypt(byte[] encryptedData);

}