package com.edusphere.service;

import com.edusphere.dto.AuthResponse;
import com.edusphere.dto.LoginRequest;
import com.edusphere.dto.RegisterRequest;
import com.edusphere.dto.UserMapper;
import com.edusphere.entity.Role;
import com.edusphere.entity.User;
import com.edusphere.exception.ConflictException;
import com.edusphere.repository.UserRepository;
import com.edusphere.security.JwtService;
import com.edusphere.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() == null ? Role.STUDENT : request.getRole())
                .build();
        user = userRepository.save(user);

        String token = jwtService.generateToken(new UserPrincipal(user));
        return AuthResponse.builder().token(token).user(UserMapper.toDto(user)).build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("Authenticated user vanished mid-request"));

        String token = jwtService.generateToken(new UserPrincipal(user));
        return AuthResponse.builder().token(token).user(UserMapper.toDto(user)).build();
    }
}
