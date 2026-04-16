package com.example.earthquakewebapp.advice;

import java.time.OffsetDateTime;

public record ExceptionResponse(
        String status,
        String code,
        String message,
        OffsetDateTime timestamp
) {
}

