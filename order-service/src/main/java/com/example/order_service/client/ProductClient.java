package com.example.order_service.client;

import com.example.order_service.dto.ProductDto;
import com.example.order_service.exception.ProductUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Talks to product-service to validate a product exists and fetch its
 * current price before an order is created. Wrapped with Resilience4j
 * retry + circuit breaker so a slow/down product-service can't cascade
 * into order-service hanging or falling over.
 */
@Component
public class ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductClient.class);

    @Autowired
    private WebClient.Builder webClientBuilder;

    @CircuitBreaker(name = "productService", fallbackMethod = "fallback")
    @Retry(name = "productService")
    public ProductDto getProduct(Long productId) {
        return webClientBuilder.build()
                .get()
                .uri("http://product-service/product/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDto.class)
                .block();
    }

    private ProductDto fallback(Long productId, Throwable throwable) {
        log.error("product-service unavailable while validating productId={}: {}", productId, throwable.toString());
        throw new ProductUnavailableException(
                "Could not validate product " + productId + " — product-service is unavailable");
    }
}
