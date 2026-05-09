package com.auth.services;
import com.auth.dto.*;
import com.auth.entity.User;
import com.auth.exception.UserAlreadyExistsException;
import com.auth.repository.UserRepository;

import com.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public ApiResponse register(RegisterRequest request) {

        Optional<User> existingUser =
                repository.findByUsername(request.getUsername());

        if (existingUser.isPresent()) {

            throw new UserAlreadyExistsException(
                    "Username already exists"
            );
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("CUSTOMER")
                .build();

        repository.save(user);

        return new ApiResponse(
                true,
                "User registered successfully"
        );
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        String token = jwtUtil.generateToken(request.getUsername());

        return new AuthResponse(token);
    }
}
