package com.example.paymentService.controller;

import com.example.paymentService.dto.PaymentResponse;
import com.example.paymentService.entity.Payment;
import com.example.paymentService.exception.PaymentNotFoundException;
import com.example.paymentService.repository.PaymentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@Tag(name = "Payments", description = "Query payment records created by the async order → payment saga")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Operation(summary = "List all payments")
    @GetMapping
    public List<PaymentResponse> getAll() {
        return paymentRepository.findAll().stream().map(PaymentResponse::from).toList();
    }

    @Operation(summary = "Get payment status for a given order")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getByOrderId(@PathVariable Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("No payment found yet for orderId " + orderId));
        return ResponseEntity.ok(PaymentResponse.from(payment));
    }

    @Operation(summary = "Get a single payment by its own id")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(@PathVariable Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("No payment found with id " + id));
        return ResponseEntity.ok(PaymentResponse.from(payment));
    }
}
