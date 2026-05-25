package com.cloudgate.apisecurity.controller;

import com.cloudgate.apisecurity.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    // LOGIN endpoint - returns JWT token
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        // Check admin credentials
        if ("admin".equals(username) && "admin123".equals(password)) {
            String token = jwtUtil.generateToken(username, "ADMIN");
            return ResponseEntity.ok(Map.of(
                "status", "Login Successful ✅",
                "username", username,
                "role", "ADMIN",
                "token", token,
                "token_type", "Bearer",
                "expires_in", "1 hour",
                "gateway", "CloudGate AWS API Gateway",
                "message", "Use this token in Authorization header for protected endpoints"
            ));
        }

        // Check user credentials
        if ("user".equals(username) && "user123".equals(password)) {
            String token = jwtUtil.generateToken(username, "USER");
            return ResponseEntity.ok(Map.of(
                "status", "Login Successful ✅",
                "username", username,
                "role", "USER",
                "token", token,
                "token_type", "Bearer",
                "expires_in", "1 hour",
                "gateway", "CloudGate AWS API Gateway",
                "message", "Use this token in Authorization header for protected endpoints"
            ));
        }

        // Wrong credentials
        return ResponseEntity.status(401).body(Map.of(
            "error", "UNAUTHORIZED",
            "message", "Invalid username or password ❌",
            "gateway_check", "Authentication Failed at CloudGate",
            "hint", "Use admin/admin123 or user/user123"
        ));
    }

    // VALIDATE token endpoint
    @PostMapping("/validate")
    public ResponseEntity<?> validate(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        if (token == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Token is required"
            ));
        }

        boolean isValid = jwtUtil.validateToken(token);
        if (isValid) {
            String username = jwtUtil.getUsername(token);
            String role = jwtUtil.getRole(token);
            return ResponseEntity.ok(Map.of(
                "valid", true,
                "username", username,
                "role", role,
                "status", "Token is valid ✅",
                "gateway", "CloudGate Token Validator"
            ));
        }

        return ResponseEntity.status(401).body(Map.of(
            "valid", false,
            "error", "Token is invalid or expired ❌",
            "gateway", "CloudGate Token Validator"
        ));
    }
}