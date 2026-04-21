package com.gymconnect.service;

import com.gymconnect.dto.request.SubscriptionRequest;
import com.gymconnect.dto.response.DashboardDTO;
import com.gymconnect.dto.response.SubscriptionDTO;
import com.gymconnect.model.Payment;
import com.gymconnect.model.Subscription;
import com.gymconnect.model.User;
import com.gymconnect.repository.PaymentRepository;
import com.gymconnect.repository.SubscriptionRepository;
import com.gymconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository, UserRepository userRepository,
                               PaymentRepository paymentRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<SubscriptionDTO> getAllSubscriptions(String status) {
        List<Subscription> subscriptions;
        if (status != null) {
            subscriptions = subscriptionRepository.findByStatus(Subscription.SubscriptionStatus.valueOf(status));
        } else {
            subscriptions = subscriptionRepository.findAll();
        }
        return subscriptions.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public SubscriptionDTO getSubscriptionById(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
        return toDTO(subscription);
    }

    @Transactional
    public SubscriptionDTO createSubscription(SubscriptionRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Subscription subscription = Subscription.builder()
                .user(user)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(Subscription.SubscriptionStatus.ACTIVE)
                .price(request.getPrice())
                .build();

        subscription = subscriptionRepository.save(subscription);
        return toDTO(subscription);
    }

    @Transactional
    public SubscriptionDTO renewSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        LocalDate today = LocalDate.now();
        subscription.setStartDate(today);
        subscription.setEndDate(today.plusMonths(1));
        subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);

        subscription = subscriptionRepository.save(subscription);
        return toDTO(subscription);
    }

    public DashboardDTO getDashboard() {
        Long totalMembers = subscriptionRepository.countActiveSubscriptions();
        LocalDateTime monthStart = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
        BigDecimal monthlyRevenue = paymentRepository.sumAmountSince(monthStart);
        
        LocalDate weekFrom = LocalDate.now();
        LocalDate weekTo = LocalDate.now().plusDays(7);
        List<Subscription> expiring = subscriptionRepository.findExpiringBetween(weekFrom, weekTo);

        return DashboardDTO.builder()
                .totalMembers(totalMembers)
                .monthlyRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO)
                .expiringThisWeek((long) expiring.size())
                .build();
    }

    private SubscriptionDTO toDTO(Subscription subscription) {
        return SubscriptionDTO.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .userName(subscription.getUser().getName())
                .startDate(subscription.getStartDate())
                .endDate(subscription.getEndDate())
                .status(subscription.getStatus().name())
                .price(subscription.getPrice())
                .build();
    }
}