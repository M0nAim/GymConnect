package com.gymconnect.middleware;

import com.gymconnect.config.SecurityConfig.UserPrincipal;
import com.gymconnect.repository.SubscriptionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

@Component
public class SubscriptionCheckFilter extends OncePerRequestFilter {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionCheckFilter(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        if (!request.getRequestURI().startsWith("/api/member/")) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof UserPrincipal userPrincipal) {
            Optional<?> subscriptionOpt = subscriptionRepository.findLatestByUserId(userPrincipal.userId());
            
            if (subscriptionOpt.isEmpty()) {
                sendForbidden(response, "No subscription found");
                return;
            }

            var subscription = (com.gymconnect.model.Subscription) subscriptionOpt.get();
            boolean isActive = subscription.getStatus() == com.gymconnect.model.Subscription.SubscriptionStatus.ACTIVE;
            boolean notExpired = !subscription.getEndDate().isBefore(LocalDate.now());

            if (!isActive || !notExpired) {
                sendForbidden(response, "Subscription inactive");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void sendForbidden(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}