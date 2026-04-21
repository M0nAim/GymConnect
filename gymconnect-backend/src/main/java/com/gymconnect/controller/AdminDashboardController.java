package com.gymconnect.controller;

import com.gymconnect.dto.response.DashboardDTO;
import com.gymconnect.service.SubscriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final SubscriptionService subscriptionService;

    public AdminDashboardController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard() {
        return ResponseEntity.ok(subscriptionService.getDashboard());
    }
}