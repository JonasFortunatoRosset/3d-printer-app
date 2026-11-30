package br.com.bkd.apiprinterapp.controller;

import br.com.bkd.apiprinterapp.dto.login.request.LoginRequest;
import br.com.bkd.apiprinterapp.dto.login.request.RefreshRequest;
import br.com.bkd.apiprinterapp.dto.login.response.TokenResponse;
import br.com.bkd.apiprinterapp.security.JwtService;
import br.com.bkd.apiprinterapp.security.RefreshTokenService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;
    private final UserDetailsService userDetailsService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          RefreshTokenService refreshTokens, UserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public TokenResponse userLogin(@RequestBody @Valid LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(), request.password()));

        if (!(auth.getPrincipal() instanceof UserDetails user)) {
            throw new IllegalStateException("Principal inválido na autenticação");
        }

        return new TokenResponse(
                jwtService.generate(user),
                refreshTokens.issue(user.getUsername()),
                "Bearer",
                900
        );
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody @Valid RefreshRequest request) {
        String username = refreshTokens.consumeAndRotate(request.refreshToken());
        UserDetails user = userDetailsService.loadUserByUsername(username);
        return new TokenResponse(
                jwtService.generate(user),
                refreshTokens.issue(username),
                "Bearer",
                900);
    }
}