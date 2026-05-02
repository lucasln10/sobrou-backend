package com.projeto.config.security.controller;

import com.projeto.config.security.JwtTokenProvider;
import com.projeto.config.security.dto.AuthResponse;
import com.projeto.config.security.dto.LoginRequest;
import com.projeto.domain.user.dto.UserDTO;
import com.projeto.config.security.entity.RefreshToken;
import com.projeto.domain.user.entity.User;
import com.projeto.config.security.service.RefreshTokenService;
import com.projeto.domain.user.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.userdetails.UserDetailsService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;
    private final UserService userService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtTokenProvider tokenProvider,
            RefreshTokenService refreshTokenService,
            UserDetailsService userDetailsService,
            UserService userService
    ) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
    }


    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(), request.password()
                )
        );

        UserDetails user = (UserDetails) auth.getPrincipal();

        String accessToken = tokenProvider.generateToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user.getUsername());

        ResponseCookie cookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(false) // true em produção (https)
                .sameSite("Lax")
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        return new AuthResponse(accessToken);
    }


    @GetMapping("/refresh")
    public AuthResponse refresh(
            @CookieValue(name = "refreshToken", required = true) String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new RuntimeException("Refresh token ausente");
        }

        RefreshToken token = refreshTokenService.verifyExpiration(refreshToken);

        User user = token.getUser();

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(user.getEmail());

        String newAccessToken =
                tokenProvider.generateToken(userDetails);

        return new AuthResponse(newAccessToken);
    }

    @PostMapping("/logout")
    public void logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response
    ) {
        if (refreshToken != null) {
            refreshTokenService.deleteByToken(refreshToken);
        }

        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(false) // true em produção
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    @GetMapping("/me")
    public ResponseEntity<Void> me(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/register")
    public ResponseEntity<Void> registerUser(@RequestParam UserDTO user) {
        userService.createUser(user);
        return ResponseEntity.ok().build();
    }

}
