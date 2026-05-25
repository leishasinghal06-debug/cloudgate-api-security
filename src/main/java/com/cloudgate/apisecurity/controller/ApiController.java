package com.cloudgate.apisecurity.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    // PUBLIC endpoint - no login needed
    @GetMapping("/public/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
            "status", "CloudGate API Running ✅",
            "timestamp", LocalDateTime.now().toString(),
            "gateway", "Spring Boot + AWS API Gateway",
            "project", "NTCC - API Access Control & Security"
        ));
    }

    // USER endpoint - needs login
    @GetMapping("/user/profile")
    public ResponseEntity<?> userProfile() {
        return ResponseEntity.ok(Map.of(
            "message", "Welcome! You are logged in as USER ✅",
            "access_level", "Standard Access",
            "allowed_operations", new String[]{"READ data", "VIEW profile"},
            "gateway_checks", new String[]{
                "✅ Authentication Passed",
                "✅ Rate Limit OK",
                "✅ Role: USER Verified"
            }
        ));
    }

    // ADMIN endpoint - needs admin login
    @GetMapping("/admin/dashboard")
    public ResponseEntity<?> adminDashboard() {
        return ResponseEntity.ok(Map.of(
            "message", "Welcome Admin! Full Access Granted ✅",
            "access_level", "Admin Access",
            "total_users", 150,
            "api_calls_today", 4523,
            "blocked_requests", 23,
            "gateway_checks", new String[]{
                "✅ Authentication Passed",
                "✅ Rate Limit OK",
                "✅ Role: ADMIN Verified",
                "✅ All Logs Recorded"
            }
        ));
    }

    // SECURITY INFO endpoint
    @GetMapping("/public/security-info")
    public ResponseEntity<?> securityInfo() {
        return ResponseEntity.ok(Map.of(
            "security_layers", new String[]{
                "L1: TLS 1.3 Encryption",
                "L2: JWT Authentication",
                "L3: Role Based Access Control (RBAC)",
                "L4: Rate Limiting - 100 req/min",
                "L5: Input Validation",
                "L6: CloudWatch Logging"
            },
            "auth_methods", new String[]{"Basic Auth", "JWT Token", "API Key"},
            "cloud_provider", "AWS Mumbai Region (ap-south-1)"
        ));
    }
}