package com.gymconnect.controller;

import com.gymconnect.dto.response.PaymentDTO;
import com.gymconnect.repository.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentRepository paymentRepository;

    public AdminPaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll().stream()
                .map(p -> PaymentDTO.builder()
                        .id(p.getId())
                        .subscriptionId(p.getSubscription() != null ? p.getSubscription().getId() : null)
                        .amount(p.getAmount())
                        .paidAt(p.getPaidAt())
                        .method(p.getMethod())
                        .build())
                .collect(Collectors.toList()));
    }
}