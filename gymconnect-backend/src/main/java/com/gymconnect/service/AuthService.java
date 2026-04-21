package com.gymconnect.service;

import com.gymconnect.config.JwtConfig;
import com.gymconnect.dto.request.LoginRequest;
import com.gymconnect.dto.request.RegisterRequest;
import com.gymconnect.dto.response.JwtResponse;
import com.gymconnect.model.User;
import com.gymconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtConfig jwtConfig) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtConfig = jwtConfig;
    }

    public JwtResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.MEMBER)
                .active(true)
                .build();

        user = userRepository.save(user);

        String token = jwtConfig.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new JwtResponse(token, user.getId(), user.getEmail(), user.getRole().name());
    }

    public JwtResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (!user.getActive()) {
            throw new IllegalArgumentException("Account is disabled");
        }

        String token = jwtConfig.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new JwtResponse(token, user.getId(), user.getEmail(), user.getRole().name());
    }
}