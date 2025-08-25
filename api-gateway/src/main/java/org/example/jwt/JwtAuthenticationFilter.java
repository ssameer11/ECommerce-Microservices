package org.example.jwt;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethod().name();

        // Allow access to auth endpoints and static resources
        if (path.startsWith("/login") ||
                path.startsWith("/signup") || path.startsWith("/h2-console") ||
                path.endsWith(".css") || path.endsWith(".js") || path.endsWith(".ico") ||
                path.startsWith("/api/auth/")) {
            return chain.filter(exchange);
        }

        // Check for JWT token in cookie or Authorization header
        String token = extractToken(request);

        if (token != null && jwtUtil.validateToken(token)) {
            // Check if the request requires admin privileges
            if (requiresAdminRole(path, method)) {
                List<String> roles = jwtUtil.getRolesFromToken(token);
                if (roles == null || !roles.contains("ADMIN")) {
                    return forbiddenResponse(exchange, "Admin role required");
                }
            }

            // Add token to request header for downstream services
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("Authorization", "Bearer " + token)
                    .header("X-User-Roles", String.join(",", jwtUtil.getRolesFromToken(token)))
                    .build();
            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        } else {
            return redirectToLogin(exchange, request);
        }
    }

    private boolean requiresAdminRole(String path, String method) {
        // POST endpoints on product service require admin
        if (path.startsWith("/products") && "POST".equals(method)) {
            return true;
        }

        // All endpoints on inventory service require admin
        if (path.startsWith("/inventory/")) {
            return true;
        }

        return false;
    }

    private String extractToken(ServerHttpRequest request) {
        // Check Authorization header
        List<String> authHeaders = request.getHeaders().get("Authorization");
        if (authHeaders != null && !authHeaders.isEmpty()) {
            String authHeader = authHeaders.get(0);
            if (authHeader.startsWith("Bearer ")) {
                return authHeader.substring(7);
            }
        }

        // Check cookie
        HttpCookie jwtCookie = request.getCookies().getFirst("jwt");
        if (jwtCookie != null) {
            return jwtCookie.getValue();
        }

        return null;
    }

    private Mono<Void> redirectToLogin(ServerWebExchange exchange, ServerHttpRequest request) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.SEE_OTHER);

        String redirectUrl = request.getURI().toString();
        String loginUrl = "/api/auth/login?redirect=" + URLEncoder.encode(redirectUrl, StandardCharsets.UTF_8);
        response.getHeaders().setLocation(URI.create(loginUrl));

        return response.setComplete();
    }

    private Mono<Void> forbiddenResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().add("Content-Type", "application/json");

        String responseBody = "{\"error\": \"" + message + "\", \"code\": \"FORBIDDEN\"}";
        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(responseBody.getBytes()))
        );
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}