package com.mhmstore.api.dto;

import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.http.HttpStatus;

public record ApiErrorResponse(OffsetDateTime timestamp, int status, String error,
                               String message, String path, Map<String, String> fieldErrors) {

    public static ApiErrorResponse of(HttpStatus status, String message, String path,
                                      Map<String, String> fields) {
        return new ApiErrorResponse(OffsetDateTime.now(), status.value(), status.getReasonPhrase(),
                message, path, fields);
    }
}
