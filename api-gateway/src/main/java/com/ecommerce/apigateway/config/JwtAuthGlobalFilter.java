package com.ecommerce.apigateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path=request.getURI().getPath();
        HttpMethod method=request.getMethod();

        if (isPublicEndpoint(path,method)){
            return chain.filter(exchange);
        }
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, HttpStatus.UNAUTHORIZED);
        }
        String token= authHeader.substring(7);
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (!"ACCESS".equals(claims.get("token_type", String.class))) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            String role = claims.get("role", String.class);
            if (isAdminOnlyEndpoint(path, method) && !"ROLE_ADMIN".equals(role)) {
                return onError(exchange, HttpStatus.FORBIDDEN);
            }

            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id", claims.get("userId", String.class))
                    .header("X-User-Email", claims.getSubject())
                    .header("X-User-Role", claims.get("role", String.class))
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            return onError(exchange, HttpStatus.UNAUTHORIZED);
        }
    }
    @Override
    public int getOrder() {
        return -1;
    }

    private boolean isPublicEndpoint(String path, HttpMethod method) {
        if (method == HttpMethod.OPTIONS || path.startsWith("/api/v1/auth/")){
            return true;
        }return method == HttpMethod.GET
                && (path.startsWith("/api/products") || path.startsWith("/api/categories"));
    }
    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
    private boolean isAdminOnlyEndpoint(String path, HttpMethod method) {
        boolean isWriteMethod = method == HttpMethod.POST
                || method == HttpMethod.PUT
                || method == HttpMethod.DELETE;
        return isWriteMethod && (path.startsWith("/api/products") || path.startsWith("/api/categories"));
    }

}
