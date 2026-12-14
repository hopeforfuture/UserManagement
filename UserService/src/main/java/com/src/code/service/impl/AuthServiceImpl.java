
package com.src.code.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.src.code.dao.RevokedTokenRepository;
import com.src.code.dao.UserRepository;
import com.src.code.dto.LoginRequest;
import com.src.code.dto.LoginResponse;
import com.src.code.exception.user.InvalidUserDataException;
import com.src.code.mapper.UserMapper;
import com.src.code.model.RevokedToken;
import com.src.code.security.JwtService;
import com.src.code.service.AuthService;

import io.jsonwebtoken.Claims;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        // Authenticate email and password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().trim().toLowerCase(),
                        request.getPassword()
                )
        );

        // Load user after successful authentication
        com.src.code.model.User user = userRepository
                .findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() ->
                        new InvalidUserDataException(
                                "Invalid email or password"
                        )
                );

        String role = Integer.valueOf(1).equals(user.getRole())
                ? "ROLE_ADMIN"
                : "ROLE_USER";

        String token = jwtService.generateToken(
                user.getEmail(),
                role
        );

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs() / 1000,
                userMapper.toResponse(user)
        );
    }

    @Override
    @Transactional
    public void logout(String token) {

        if (token == null || token.isBlank()) {
            throw new InvalidUserDataException(
                    "Access token is required"
            );
        }

        Claims claims = jwtService.extractClaims(token);

        String tokenId = claims.getId();

        if (tokenId == null || claims.getExpiration() == null) {
            throw new InvalidUserDataException(
                    "Invalid access token"
            );
        }

        // Avoid duplicate revoked-token records
        if (!revokedTokenRepository.existsById(tokenId)) {

            revokedTokenRepository.save(
                    new RevokedToken(
                            tokenId,
                            claims.getExpiration().toInstant()
                    )
            );
        }
    }
}
