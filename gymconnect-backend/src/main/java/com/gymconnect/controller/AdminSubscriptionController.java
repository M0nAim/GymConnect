package com.gymconnect.controller;

import com.gymconnect.dto.request.SubscriptionRequest;
import com.gymconnect.dto.response.DashboardDTO;
import com.gymconnect.dto.response.PaymentDTO;
import com.gymconnect.dto.response.SubscriptionDTO;
import com.gymconnect.repository.PaymentRepository;
import com.gymconnect.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/subscriptions")
public class AdminSubscriptionController {

    private final SubscriptionService subscriptionService;
    private final PaymentRepository paymentRepository;

    public AdminSubscriptionController(SubscriptionService subscriptionService, PaymentRepository paymentRepository) {
        this.subscriptionService = subscriptionService;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionDTO>> getAllSubscriptions(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionDTO> getSubscriptionById(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionById(id));
    }

    @PostMapping
    public ResponseEntity<SubscriptionDTO> createSubscription(@Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionService.createSubscription(request));
    }

    @PutMapping("/{id}/renew")
    public ResponseEntity<SubscriptionDTO> renewSubscription(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.renewSubscription(id));
    }
}