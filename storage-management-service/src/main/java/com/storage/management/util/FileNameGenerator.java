package com.storage.management.util;

import java.util.Set;

public class FileNameGenerator {

    private FileNameGenerator() {
    }

    public static String generate(String originalFileName, Set<String> existingNames) {

        if (!existingNames.contains(originalFileName)) {
            return originalFileName;
        }

        int dotIndex = originalFileName.lastIndexOf('.');

        String fileName;
        String extension;

        if (dotIndex == -1) {
            fileName = originalFileName;
            extension = "";
        } else {
            fileName = originalFileName.substring(0, dotIndex);
            extension = originalFileName.substring(dotIndex);
        }

        int version = 1;

        while (true) {

            String candidate = fileName + "_v" + version + extension;

            if (!existingNames.contains(candidate)) {
                return candidate;
            }

            version++;
        }
    }
}