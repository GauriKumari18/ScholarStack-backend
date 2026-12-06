package com.gaurikumari.marketplace.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private boolean success;

    private String message;

    private List<String> errors;

    private LocalDateTime timestamp;

    private String path;

    private int statusCode;

    public static ErrorResponse of(String message, List<String> errors, String path, int statusCode) {
        return new ErrorResponse(false, message, errors, LocalDateTime.now(), path, statusCode);
    }

    public static ErrorResponse of(String message, String path, int statusCode) {
        return of(message, List.of(message), path, statusCode);
    }

}