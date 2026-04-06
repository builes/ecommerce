package com.example.app.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        LocalDateTime timestamp,
        Map<String, String> errors
) {

    public ErrorResponse(String type, String title, int status, String detail, String instance) {
        this(type, title, status, detail, instance, LocalDateTime.now(), null);
    }

    public ErrorResponse(String type, String title, int status, String detail, String instance, Map<String, String> errors) {
        this(type, title, status, detail, instance, LocalDateTime.now(), errors);
    }
}
