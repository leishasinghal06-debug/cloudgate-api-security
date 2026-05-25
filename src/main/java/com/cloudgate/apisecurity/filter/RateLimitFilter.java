package com.cloudgate.apisecurity.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    // Max 100 requests per minute per IP
    private static final int MAX_REQUESTS = 100;
    private static final long TIME_WINDOW = 60 * 1000; // 1 minute

    private final Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, Long> windowStart = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String clientIP = request.getRemoteAddr();
        long currentTime = System.currentTimeMillis();

        // Reset window if time expired
        windowStart.putIfAbsent(clientIP, currentTime);
        requestCounts.putIfAbsent(clientIP, new AtomicInteger(0));

        if (currentTime - windowStart.get(clientIP) > TIME_WINDOW) {
            windowStart.put(clientIP, currentTime);
            requestCounts.get(clientIP).set(0);
        }

        int requests = requestCounts.get(clientIP).incrementAndGet();

        // Add headers to show rate limit info
        response.addHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS));
        response.addHeader("X-RateLimit-Remaining", String.valueOf(MAX_REQUESTS - requests));
        response.addHeader("X-Gateway", "CloudGate-AWS");
        response.addHeader("X-Project", "NTCC-API-Security");

        if (requests > MAX_REQUESTS) {
            // Block request - too many requests
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("""
                {
                    "error": "RATE_LIMIT_EXCEEDED",
                    "message": "Too many requests. Max 100 requests per minute.",
                    "retry_after": "60 seconds",
                    "gateway": "CloudGate AWS API Gateway"
                }
                """);
            return;
        }

        filterChain.doFilter(request, response);
    }
}