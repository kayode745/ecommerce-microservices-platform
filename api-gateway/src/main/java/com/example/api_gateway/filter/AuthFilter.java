package com.example.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Edge-level auth check applied to every routed request before it reaches
 * a downstream service. This uses a single shared bearer token, which is
 * a deliberately simple stand-in — the natural next step is to swap this
 * for real JWT validation (issuer/expiry/signature) without touching any
 * downstream service, since auth is centralized here at the gateway.
 */
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    private static final String EXPECTED_TOKEN = "Bearer xyz";

    // Health checks, docs, and fallback responses shouldn't require a token.
    private static final List<String> EXCLUDED_PREFIXES = List.of(
            "/fallback", "/actuator", "/swagger-ui", "/v3/api-docs"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (EXCLUDED_PREFIXES.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.equals(EXPECTED_TOKEN)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
