package com.saicodes.chat_server.services;

import com.saicodes.chat_server.entities.RefreshToken;
import com.saicodes.chat_server.entities.User;
import com.saicodes.chat_server.exceptions.InvalidRefreshTokenException;
import com.saicodes.chat_server.repositories.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${refreshtoken.expiration.seconds}")
    private Long refreshTokenExpiration;

    public RefreshToken generateRefreshToken(User user, String userAgent, String ipAddress) {
        String opaqueToken = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(opaqueToken)
                .userAgent(userAgent)
                .ipAddress(ipAddress)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(refreshTokenExpiration))
                .build();

        refreshTokenRepository.save(refreshToken);

        return refreshToken;
    }

    public RefreshToken getRefreshToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(
                        () -> new InvalidRefreshTokenException("Invalid Refresh Token")
                );
    }


    public void revokeToken(String token) {
        refreshTokenRepository.findByToken(token)
                .ifPresent(refreshToken -> {
                    refreshToken.setRevoked(true);
                    refreshTokenRepository.save(refreshToken);
                });
    }

    public void deleteRefreshToken(RefreshToken refreshToken) {
        refreshTokenRepository.delete(refreshToken);
    }
}
