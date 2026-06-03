package com.saicodes.chat_server.controllers;

import com.saicodes.chat_server.dto.AuthTokens;
import com.saicodes.chat_server.dto.command.AuthUserCommand;
import com.saicodes.chat_server.dto.request.LoginRequest;
import com.saicodes.chat_server.dto.request.RegistrationRequest;
import com.saicodes.chat_server.dto.response.AuthResponse;
import com.saicodes.chat_server.dto.response.SuccessResponse;
import com.saicodes.chat_server.exceptions.InvalidRefreshTokenException;
import com.saicodes.chat_server.services.AuthenticationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @Value("${refreshtoken.expiration.seconds}")
    private long refreshTokenExpiration;

    @PostMapping("/register")
    public ResponseEntity<SuccessResponse<AuthResponse>> register(@Valid @RequestBody RegistrationRequest registrationRequest, HttpServletRequest request, HttpServletResponse response) {

        AuthUserCommand command = buildAuthCommand(registrationRequest.email(), registrationRequest.password(), registrationRequest.role(), request);

        AuthTokens tokens = authenticationService.register(command);

        //setting refresh token as httpOnly cookie
        setRefreshTokenCookie(response, tokens.REFRESH_TOKEN(), refreshTokenExpiration);

        //  sending access token in response body
        return buildSuccessResponse(HttpStatus.CREATED, "User registered successfully", new AuthResponse(tokens.ACCESS_TOKEN()));
    }

    @PostMapping("/login")
    public ResponseEntity<SuccessResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response) {

        AuthUserCommand command = buildAuthCommand(loginRequest.email(), loginRequest.password(), null, request);

        AuthTokens tokens = authenticationService.login(command);
        setRefreshTokenCookie(response, tokens.REFRESH_TOKEN(), refreshTokenExpiration);

        return buildSuccessResponse(HttpStatus.OK, "User logged in successfully", new AuthResponse(tokens.ACCESS_TOKEN()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<SuccessResponse<AuthResponse>> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = getRefreshTokenCookie(request);

        if (refreshToken == null) {
            throw new InvalidRefreshTokenException("Refresh token missing");
        }

        AuthTokens authTokens = authenticationService.refreshToken(refreshToken,request.getHeader("User-Agent"),request.getRemoteAddr());
        setRefreshTokenCookie(response, authTokens.REFRESH_TOKEN(), refreshTokenExpiration);
        return buildSuccessResponse(HttpStatus.OK,"Token refreshed successfully",new AuthResponse(authTokens.ACCESS_TOKEN()));
    }

    @PostMapping("/logout")
    public ResponseEntity<SuccessResponse<Void>> logout(HttpServletRequest request, HttpServletResponse response) {

        String refreshToken = getRefreshTokenCookie(request);

        if(refreshToken != null) {
            authenticationService.invalidateToken(refreshToken);
        }

        setRefreshTokenCookie(response, "", 0);

        return buildSuccessResponse(HttpStatus.OK, "User logged out successfully", null);
    }

    // helper methods
    private AuthUserCommand buildAuthCommand(String email, String password, String role, HttpServletRequest request) {
        return AuthUserCommand.builder()
                .email(email)
                .password(password)
                .role(role)
                .userAgent(request.getHeader("User-Agent"))
                .ipAddress(request.getRemoteAddr())
                .build();
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken, long expiration) {
        ResponseCookie refreshTokenCookie = ResponseCookie.from("REFRESH_TOKEN", refreshToken)
                .httpOnly(true)
                .sameSite("Lax")
                .secure(false)
                .path("/api/auth")
                .maxAge(expiration)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
    }

    private String getRefreshTokenCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        String refreshToken = null;

        if (cookies != null) {
           refreshToken =  Arrays.stream(cookies)
                    .filter(cookie -> cookie.getName().equals("REFRESH_TOKEN"))
                    .findFirst()
                    .map(Cookie::getValue)
                    .orElse(null);
        }

        return refreshToken;
    }

    private <T> ResponseEntity<SuccessResponse<T>> buildSuccessResponse(
            HttpStatus status, String message, T data) {
        return ResponseEntity
                .status(status)
                .body(
                        SuccessResponse.of(message, data)
                );
    }
}
