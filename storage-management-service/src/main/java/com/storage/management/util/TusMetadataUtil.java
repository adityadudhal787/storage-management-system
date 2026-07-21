package com.storage.management.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class TusMetadataUtil {

    private TusMetadataUtil() {
    }

    public static Map<String, String> parse(String metadata) {

        Map<String, String> values = new HashMap<>();

        if (metadata == null || metadata.isBlank()) {
            return values;
        }

        String[] pairs = metadata.split(",");

        for (String pair : pairs) {

            String[] keyValue = pair.trim().split(" ", 2);

            if (keyValue.length == 2) {

                values.put(
                        keyValue[0],
                        new String(
                                Base64.getDecoder().decode(keyValue[1]),
                                StandardCharsets.UTF_8
                        )
                );
            }
        }

        return values;
    }
}