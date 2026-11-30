package br.com.bkd.apiprinterapp.dto.login.response;

public record TokenResponse(
        String accessToken, String refreshToken,
        String type, long expiresIn
) {}