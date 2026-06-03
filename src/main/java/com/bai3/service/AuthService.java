package com.bai3.service;

import com.bai3.dto.*;
import com.bai3.entity.User;
import com.bai3.repository.UserRepository;
import com.bai3.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtTokenProvider jwtTokenProvider;

    public String register(RegisterRequest request) {

        if (userRepository.existsByEmail(
                request.getEmail())) {

            return "Email đã tồn tại";
        }

        User user = User.builder()
                .phone(request.getPhone())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

        return "Đăng ký thành công";
    }

    public AuthResponse login(
            LoginRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(
                        () -> new RuntimeException(
                                "Sai email"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException(
                    "Sai mật khẩu"
            );
        }

        String accessToken =
                jwtTokenProvider.generateToken(
                        user.getEmail());

        String refreshToken =
                jwtTokenProvider.generateToken(
                        user.getEmail());

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }
}
