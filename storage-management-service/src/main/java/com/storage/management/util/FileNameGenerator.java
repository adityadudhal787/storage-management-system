package com.storage.management.util;

import java.util.Set;

public class FileNameGenerator {

    private FileNameGenerator() {
    }

    public static String generate(String originalFileName,
                                  Set<String> existingNames) {

        if (!existingNames.contains(originalFileName)) {
            return originalFileName;
        }

        int dot = originalFileName.lastIndexOf('.');

        String name;
        String extension;

        if (dot == -1) {
            name = originalFileName;
            extension = "";
        } else {
            name = originalFileName.substring(0, dot);
            extension = originalFileName.substring(dot);
        }

        int count = 1;

        while (true) {

            String candidate =
                    name + " (" + count + ")" + extension;

            if (!existingNames.contains(candidate)) {
                return candidate;
            }

            count++;
        }
    }
}