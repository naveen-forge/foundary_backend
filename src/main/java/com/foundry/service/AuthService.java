package com.foundry.service;

import com.foundry.dto.AuthResponse;
import com.foundry.dto.LoginRequest;
import com.foundry.dto.SignupRequest;
import com.foundry.dto.UserResponse;
import com.foundry.exception.ApiException;
import com.foundry.model.User;
import com.foundry.repository.UserRepository;
import com.foundry.security.AuthUser;
import com.foundry.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with that email already exists.");
        }
        String phone = request.phone() == null ? "" : request.phone().trim();
        User user = userRepository.save(new User(
                request.name().trim(), email, passwordEncoder.encode(request.password()), phone));
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Same message for "no such user" and "wrong password" so the API doesn't reveal which emails exist.
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Email or password is incorrect."));
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(AuthUser principal) {
        return userRepository.findById(principal.id())
                .map(UserResponse::from)
                .orElseThrow(() -> ApiException.unauthorized("This account no longer exists."));
    }
}
