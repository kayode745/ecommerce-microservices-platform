package com.example.order_service.controller;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.entity.Order;
import com.example.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@Tag(name = "Orders", description = "Create orders and track their status through the async payment saga")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "Create a new order",
            description = "Validates the product against product-service, saves the order as CREATED, " +
                    "and writes an outbox event that will be published to payment-service asynchronously.")
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(order));
    }

    @Operation(summary = "Get an order's current status",
            description = "Poll this after creating an order to watch status move " +
                    "CREATED -> PAID/PAYMENT_FAILED once payment-service processes it.")
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(OrderResponse.from(orderService.getOrder(id)));
    }

    @Operation(summary = "List all orders")
    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAll().stream().map(OrderResponse::from).toList();
    }
}
