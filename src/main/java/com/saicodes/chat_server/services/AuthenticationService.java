package com.saicodes.chat_server.services;

import com.saicodes.chat_server.dto.AuthTokens;
import com.saicodes.chat_server.dto.command.AuthUserCommand;
import com.saicodes.chat_server.entities.RefreshToken;
import com.saicodes.chat_server.entities.User;
import com.saicodes.chat_server.enums.Role;
import com.saicodes.chat_server.exceptions.InvalidRefreshTokenException;
import com.saicodes.chat_server.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    private final AuthenticationManager authenticationManager;

    private final JwtUtil jwtUtil;

    @Transactional
    public AuthTokens register(AuthUserCommand command) {

        log.info("Registering user {}", command.email());

        User user = userService.saveUser(command.email(), command.password(), command.username(),Role.valueOf(command.role().toUpperCase()));
        log.info("User {} saved in database", user.getEmail());

        return generateTokens(user, command.userAgent(), command.ipAddress());
    }

    public AuthTokens login(AuthUserCommand command) {

        log.info("Logging user {}", command.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(command.email(), command.password()));

        User user = userService.getUserByEmail(command.email());

        return generateTokens(user, command.userAgent(), command.ipAddress());

    }

    public void invalidateToken(String token) {
        refreshTokenService.revokeToken(token);
    }

    @Transactional
    public AuthTokens refreshToken(String token, String userAgent, String ipAddress) {
        RefreshToken refreshToken = refreshTokenService.getRefreshToken(token);

        if (refreshToken.isRevoked()) {
            throw new InvalidRefreshTokenException("Refresh token revoked");
        }

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenService.deleteRefreshToken(refreshToken);
            throw new InvalidRefreshTokenException("Refresh token expired");
        }

        refreshTokenService.deleteRefreshToken(refreshToken);

        return generateTokens(refreshToken.getUser(), userAgent, ipAddress);
    }

    private AuthTokens generateTokens(User user, String userAgent, String ipAddress) {
        String accessToken = jwtUtil.generateAccessToken(user.getEmail(), user.getRole());
        log.debug("Access token generated for user {}", user.getEmail());

        String refreshToken = refreshTokenService.generateRefreshToken(user, userAgent, ipAddress).getToken();
        log.debug("Refresh token generated for user {}", user.getEmail());

        return new AuthTokens(accessToken, refreshToken);
    }

//    private final UserService userService;
//    private final RefreshTokenService refreshTokenService;
//    private final JwtUtil jwtUtil;
//
//    @Value("${refreshtoken.expiration.seconds}")
//    private Long refreshTokenExpiration;
//
//    public LoginResponse register(RegistrationRequest request, HttpServletResponse response) {
////        User user = userService.saveUser(request);
////        if(user.getRole() == Role.USER){
////            walletService.createWallet(user);
////        }
////        return issueTokens(user, response);
//        return null;
//    }
//
//    private LoginResponse issueTokens(User user, HttpServletResponse response) {
//        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole());
//        String refreshToken = createRefreshToken(user);
//        setRefreshTokenCookie(response, refreshToken);
//        return new LoginResponse(accessToken);
//    }
//
//    private String createRefreshToken(User user) {
//
//        String token = UUID.randomUUID().toString();
//
//        RefreshToken refreshToken = RefreshToken.builder()
//                .token((token))
//                .user(user)
//                .createdAt(Instant.now())
//                .expiresAt(Instant.now().plusSeconds(refreshTokenExpiration))
//                .build();
//
////        refreshTokenService.saveRefreshToken(refreshToken);
//
//        return token;
//    }
//
//    private void setRefreshTokenCookie(HttpServletResponse response, String token) {
//        ResponseCookie cookie = ResponseCookie.from("refreshToken", token)
//                .httpOnly(true)
//                .secure(false)
//                .sameSite("Lax")
//                .path("/api/v1/auth")
//                .maxAge(Duration.ofSeconds(refreshTokenExpiration))
//                .build();
//        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
//    }
//
//    private void clearRefreshTokenCookie(HttpServletResponse response) {
//        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
//                .httpOnly(true)
//                .secure(false)
//                .sameSite("Lax")
//                .path("/api/v1/auth")
//                .maxAge(0)
//                .build();
//        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
//    }
//
//    private LoginResponse issueTokens(User user, HttpServletResponse response) {
//        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole());
//        String refreshToken = createRefreshToken(user);
//        setRefreshTokenCookie(response, refreshToken);
//        return new LoginResponse(accessToken);
//    }
//
//    private String extractRefreshTokenFromCookie(HttpServletRequest request) {
//        Cookie[] cookies = request.getCookies();
//        if (cookies == null) {
////            throw new RefreshTokenException("Refresh token missing");
//        }
//        return Arrays.stream(cookies)
//                .filter(c -> c.getName().equals("refreshToken"))
//                .findFirst()
//                .orElseThrow(() -> new RefreshTokenException("Refresh token missing"))
//                .getValue();
//    }
}
