package com.example.app.util;

import java.util.UUID;

public class CorrelationIdUtil {

    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();

    private CorrelationIdUtil() {}

    public static String generate() {
        String id = UUID.randomUUID().toString();
        CORRELATION_ID.set(id);
        return id;
    }

    public static String get() {
        return CORRELATION_ID.get();
    }

    public static void remove() {
        CORRELATION_ID.remove();
    }
}
