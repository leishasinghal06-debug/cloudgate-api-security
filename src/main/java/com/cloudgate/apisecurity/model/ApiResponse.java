package com.cloudgate.apisecurity.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {

    private int statusCode;
    private String status;
    private String message;
    private Object data;
    private LocalDateTime timestamp;
    private String gateway;

    // Success response
    public static ApiResponse success(String message, Object data) {
        return new ApiResponse(
            200,
            "SUCCESS",
            message,
            data,
            LocalDateTime.now(),
            "CloudGate AWS API Gateway"
        );
    }

    // Error response
    public static ApiResponse error(int statusCode, String message) {
        return new ApiResponse(
            statusCode,
            "ERROR",
            message,
            null,
            LocalDateTime.now(),
            "CloudGate AWS API Gateway"
        );
    }

    // Unauthorized response
    public static ApiResponse unauthorized() {
        return new ApiResponse(
            401,
            "UNAUTHORIZED",
            "Authentication required. Please provide valid credentials.",
            null,
            LocalDateTime.now(),
            "CloudGate AWS API Gateway"
        );
    }

    // Forbidden response
    public static ApiResponse forbidden() {
        return new ApiResponse(
            403,
            "FORBIDDEN",
            "Access denied. You don't have permission for this resource.",
            null,
            LocalDateTime.now(),
            "CloudGate AWS API Gateway"
        );
    }
}