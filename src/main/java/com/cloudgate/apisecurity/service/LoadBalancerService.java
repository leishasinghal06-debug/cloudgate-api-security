package com.cloudgate.apisecurity.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LoadBalancerService {

    // Server model with all properties
    public static class Server {
        public String id;
        public String host;
        public int port;
        public String status;
        public String region;
        public int requests;
        public int activeConnections;
        public long responseTime;
        public long lastHealthCheck;
        public int weight;

        public Server(String id, String host, int port, String region, int weight) {
            this.id = id;
            this.host = host;
            this.port = port;
            this.region = region;
            this.status = "HEALTHY";
            this.requests = 0;
            this.activeConnections = 0;
            this.responseTime = 0;
            this.lastHealthCheck = System.currentTimeMillis();
            this.weight = weight;
        }

        public Map<String, Object> toMap() {
            return new HashMap<>(Map.of(
                "id", id,
                "host", host,
                "port", port,
                "status", status,
                "region", region,
                "requests", requests,
                "active_connections", activeConnections,
                "avg_response_time_ms", responseTime,
                "weight", weight,
                "last_health_check", new Date(lastHealthCheck).toString()
            ));
        }
    }

    // 3 servers with different weights
    private final List<Server> servers = new ArrayList<>(List.of(
        new Server("server-1", "backend-1.cloudgate.aws", 8081, "ap-south-1a", 3),
        new Server("server-2", "backend-2.cloudgate.aws", 8082, "ap-south-1b", 2),
        new Server("server-3", "backend-3.cloudgate.aws", 8083, "ap-south-1c", 1)
    ));

    private final AtomicInteger rrCounter = new AtomicInteger(0);

    // ── ALGORITHM 1: ROUND ROBIN ──
    public Map<String, Object> roundRobin() {
        List<Server> healthy = getHealthyServers();
        if (healthy.isEmpty()) return noServerAvailable();

        Server server = healthy.get(rrCounter.getAndIncrement() % healthy.size());
        server.requests++;
        server.activeConnections++;
        simulateResponse(server);

        return Map.of(
            "algorithm", "Round Robin",
            "selected_server", server.toMap(),
            "reason", "Selected by turn-based rotation",
            "status", "Request Routed ✅"
        );
    }

    // ── ALGORITHM 2: LEAST CONNECTIONS ──
    public Map<String, Object> leastConnections() {
        List<Server> healthy = getHealthyServers();
        if (healthy.isEmpty()) return noServerAvailable();

        // Find server with least active connections
        Server selected = healthy.stream()
            .min(Comparator.comparingInt(s -> s.activeConnections))
            .orElse(healthy.get(0));

        selected.requests++;
        selected.activeConnections++;
        simulateResponse(selected);

        return Map.of(
            "algorithm", "Least Connections",
            "selected_server", selected.toMap(),
            "reason", "Server has fewest active connections: " + selected.activeConnections,
            "all_connections", getConnectionStats(),
            "status", "Request Routed ✅"
        );
    }

    // ── ALGORITHM 3: HEALTH CHECK BASED ──
    public Map<String, Object> healthCheckRoute() {
        // Run health check first
        performHealthCheck();

        List<Server> healthy = getHealthyServers();
        if (healthy.isEmpty()) return noServerAvailable();

        // Route to healthiest server (best response time)
        Server selected = healthy.stream()
            .min(Comparator.comparingLong(s -> s.responseTime))
            .orElse(healthy.get(0));

        selected.requests++;
        selected.activeConnections++;

        return Map.of(
            "algorithm", "Health Check Based",
            "selected_server", selected.toMap(),
            "reason", "Best response time: " + selected.responseTime + "ms",
            "health_report", getHealthReport(),
            "status", "Request Routed ✅"
        );
    }

    // ── HEALTH CHECK ──
    public void performHealthCheck() {
        for (Server server : servers) {
            // Simulate health check
            server.lastHealthCheck = System.currentTimeMillis();
            // Simulate response time (random between 10-200ms)
            server.responseTime = (long)(Math.random() * 190 + 10);
            // Randomly simulate server issues (5% chance)
            if (Math.random() < 0.05 && server.status.equals("HEALTHY")) {
                server.status = "DEGRADED";
            } else if (server.status.equals("DEGRADED") && Math.random() < 0.5) {
                server.status = "HEALTHY";
            }
        }
    }

    // ── GET HEALTH REPORT ──
    public Map<String, Object> getHealthReport() {
        performHealthCheck();
        List<Map<String, Object>> report = new ArrayList<>();
        for (Server s : servers) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("server", s.id);
            entry.put("status", s.status);
            entry.put("response_time_ms", s.responseTime);
            entry.put("active_connections", s.activeConnections);
            entry.put("last_checked", new Date(s.lastHealthCheck).toString());
            entry.put("health_score", getHealthScore(s));
            report.add(entry);
        }
        return Map.of(
            "health_report", report,
            "total_servers", servers.size(),
            "healthy", getHealthyServers().size(),
            "unhealthy", servers.size() - getHealthyServers().size(),
            "timestamp", new Date().toString()
        );
    }

    // ── GET CLUSTER STATUS ──
    public Map<String, Object> getClusterStatus() {
        long healthy = servers.stream().filter(s -> s.status.equals("HEALTHY")).count();
        int totalRequests = servers.stream().mapToInt(s -> s.requests).sum();
        int totalConnections = servers.stream().mapToInt(s -> s.activeConnections).sum();

        return Map.of(
            "cluster_name", "CloudGate-AWS-Mumbai",
            "region", "ap-south-1",
            "total_servers", servers.size(),
            "healthy_servers", healthy,
            "total_requests_routed", totalRequests,
            "total_active_connections", totalConnections,
            "algorithms_available", new String[]{
                "Round Robin",
                "Least Connections",
                "Health Check Based"
            },
            "servers", servers.stream().map(Server::toMap).toList()
        );
    }

    // ── TRAFFIC STATUS ──
    public Map<String, Object> getTrafficStatus() {
        int totalRequests = servers.stream().mapToInt(s -> s.requests).sum();
        int totalConnections = servers.stream().mapToInt(s -> s.activeConnections).sum();

        String trafficLevel;
        String circuitBreaker;

        if (totalRequests < 100) { trafficLevel = "LOW"; circuitBreaker = "CLOSED (Normal)"; }
        else if (totalRequests < 500) { trafficLevel = "MEDIUM"; circuitBreaker = "CLOSED (Normal)"; }
        else if (totalRequests < 900) { trafficLevel = "HIGH"; circuitBreaker = "HALF-OPEN (Monitoring)"; }
        else { trafficLevel = "CRITICAL"; circuitBreaker = "OPEN (Blocking requests)"; }

        return Map.of(
            "traffic_level", trafficLevel,
            "total_requests", totalRequests,
            "active_connections", totalConnections,
            "circuit_breaker", circuitBreaker,
            "rate_limit", "100 requests/minute",
            "throttling", totalRequests > 500 ? "ACTIVE" : "INACTIVE",
            "gateway_status", "OPERATIONAL ✅",
            "timestamp", new Date().toString()
        );
    }

    // ── TOGGLE SERVER ──
    public Map<String, Object> toggleServer(String serverId) {
        for (Server server : servers) {
            if (serverId.equals(server.id)) {
                String oldStatus = server.status;
                server.status = server.status.equals("HEALTHY") ? "UNHEALTHY" : "HEALTHY";
                if (server.status.equals("HEALTHY")) {
                    server.activeConnections = 0;
                }
                return Map.of(
                    "server_id", serverId,
                    "old_status", oldStatus,
                    "new_status", server.status,
                    "message", server.status.equals("HEALTHY") ?
                        "Server back online ✅ Load balancer routing traffic again!" :
                        "Server taken offline ❌ Load balancer rerouting to other servers!"
                );
            }
        }
        return Map.of("error", "Server not found");
    }

    // ── RELEASE CONNECTION ──
    public void releaseConnection(String serverId) {
        servers.stream()
            .filter(s -> s.id.equals(serverId))
            .findFirst()
            .ifPresent(s -> { if (s.activeConnections > 0) s.activeConnections--; });
    }

    // ── HELPER METHODS ──
    private List<Server> getHealthyServers() {
        return servers.stream()
            .filter(s -> s.status.equals("HEALTHY"))
            .toList();
    }

    private Map<String, Object> noServerAvailable() {
        return Map.of(
            "error", "NO_SERVERS_AVAILABLE",
            "message", "All servers are unhealthy! ❌",
            "suggestion", "Check server health status"
        );
    }

    private void simulateResponse(Server server) {
        server.responseTime = (long)(Math.random() * 50 + 10);
    }

    private String getHealthScore(Server s) {
        if (s.status.equals("UNHEALTHY")) return "0/10 ❌";
        if (s.responseTime < 50) return "10/10 ✅";
        if (s.responseTime < 100) return "8/10 ✅";
        if (s.responseTime < 150) return "6/10 ⚠️";
        return "4/10 ⚠️";
    }

    private List<Map<String, Object>> getConnectionStats() {
        return servers.stream().map(s -> Map.of(
            "server", s.id,
            "active_connections", (Object)s.activeConnections,
            "status", s.status
        )).toList();
    }
}