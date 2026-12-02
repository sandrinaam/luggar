package com.example.luggar.auth;

import com.example.luggar.auth.dto.LoginRequest;
import com.example.luggar.auth.dto.LoginResponse;
import com.example.luggar.common.Command;
import com.example.luggar.common.exception.UnauthorizedException;
import com.example.luggar.security.JwtService;
import com.example.luggar.user.User;
import com.example.luggar.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService implements Command<LoginRequest, LoginResponse> {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginService(JwtService jwtService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ResponseEntity<LoginResponse> execute(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        return ResponseEntity.ok(new LoginResponse(jwtService.generateToken(user)));
    }
}
