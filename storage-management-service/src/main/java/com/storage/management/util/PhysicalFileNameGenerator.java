package com.storage.management.util;

import java.util.UUID;

public class PhysicalFileNameGenerator {

    private PhysicalFileNameGenerator() {
    }

    public static String generate() {

        return UUID.randomUUID().toString() + ".enc";

    }

}