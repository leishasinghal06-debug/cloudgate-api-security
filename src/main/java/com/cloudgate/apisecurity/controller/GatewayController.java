package com.cloudgate.apisecurity.controller;

import com.cloudgate.apisecurity.service.LoadBalancerService;
import com.cloudgate.apisecurity.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
public class GatewayController {

    @Autowired
    private LoadBalancerService loadBalancerService;

    @Autowired
    private JwtUtil jwtUtil;

    // Cluster status
    @GetMapping("/cluster")
    public ResponseEntity<?> clusterStatus() {
        return ResponseEntity.ok(loadBalancerService.getClusterStatus());
    }

    // Traffic status
    @GetMapping("/traffic")
    public ResponseEntity<?> trafficStatus() {
        return ResponseEntity.ok(loadBalancerService.getTrafficStatus());
    }

    // Health report
    @GetMapping("/health-report")
    public ResponseEntity<?> healthReport() {
        return ResponseEntity.ok(loadBalancerService.getHealthReport());
    }

    // ALGORITHM 1: Round Robin
    @GetMapping("/route/round-robin")
    public ResponseEntity<?> routeRoundRobin() {
        return ResponseEntity.ok(loadBalancerService.roundRobin());
    }

    // ALGORITHM 2: Least Connections
    @GetMapping("/route/least-connections")
    public ResponseEntity<?> routeLeastConnections() {
        return ResponseEntity.ok(loadBalancerService.leastConnections());
    }

    // ALGORITHM 3: Health Check Based
    @GetMapping("/route/health-check")
    public ResponseEntity<?> routeHealthCheck() {
        return ResponseEntity.ok(loadBalancerService.healthCheckRoute());
    }

    // Toggle server
    @GetMapping("/server/{serverId}/toggle")
    public ResponseEntity<?> toggleServer(@PathVariable String serverId) {
        return ResponseEntity.ok(loadBalancerService.toggleServer(serverId));
    }

    // Release connection
    @GetMapping("/server/{serverId}/release")
    public ResponseEntity<?> releaseConnection(@PathVariable String serverId) {
        loadBalancerService.releaseConnection(serverId);
        return ResponseEntity.ok(Map.of(
            "message", "Connection released from " + serverId,
            "status", "OK ✅"
        ));
    }
}