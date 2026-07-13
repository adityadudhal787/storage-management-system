package com.storage.management.util;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ChecksumUtil {

    private ChecksumUtil() {
    }

    public static String generateChecksum(InputStream inputStream) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            byte[] hash = digest.digest();

            StringBuilder checksum = new StringBuilder();

            for (byte b : hash) {
                checksum.append(String.format("%02x", b));
            }

            return checksum.toString();

        } catch (NoSuchAlgorithmException | IOException e) {
            throw new RuntimeException("Unable to generate checksum.", e);
        }
    }
}