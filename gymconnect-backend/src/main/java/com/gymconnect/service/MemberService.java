package com.gymconnect.service;

import com.gymconnect.dto.request.MemberRequest;
import com.gymconnect.dto.request.ProfileRequest;
import com.gymconnect.dto.response.MemberDTO;
import com.gymconnect.model.Subscription;
import com.gymconnect.model.User;
import com.gymconnect.repository.SubscriptionRepository;
import com.gymconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MemberService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(UserRepository userRepository, SubscriptionRepository subscriptionRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<MemberDTO> getAllMembers() {
        return userRepository.findByRole(User.Role.MEMBER).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public MemberDTO getMemberById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        return toDTO(user);
    }

    @Transactional
    public MemberDTO createMember(MemberRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User.Role role = User.Role.MEMBER;
        if (request.getRole() != null && request.getRole().equals("ADMIN")) {
            role = User.Role.ADMIN;
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .active(true)
                .build();

        user = userRepository.save(user);
        return toDTO(user);
    }

    @Transactional
    public MemberDTO updateMember(Long id, MemberRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getRole() != null) {
            user.setRole(User.Role.valueOf(request.getRole()));
        }

        user = userRepository.save(user);
        return toDTO(user);
    }

    @Transactional
    public void deleteMember(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        user.setActive(false);
        userRepository.save(user);
    }

    public MemberDTO getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toDTO(user);
    }

    @Transactional
    public MemberDTO updateProfile(Long userId, ProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (request.getName() != null) {
            user.setName(request.getName());
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        user = userRepository.save(user);
        return toDTO(user);
    }

    private MemberDTO toDTO(User user) {
        return MemberDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .active(user.getActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}