package br.com.bkd.apiprinterapp.security;

import br.com.bkd.apiprinterapp.exception.InvalidRefreshTokenException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final StringRedisTemplate redisTemplate;
    private final Duration ttl;

    public RefreshTokenService(StringRedisTemplate redisTemplate, @Value("${app.jwt.refresh-ttl:P7D}") Duration ttl) {
        this.redisTemplate = redisTemplate;
        this.ttl = ttl;
    }

    public String issue(String email) {
        String rawToken = UUID.randomUUID().toString();
        String key = "refresh:" + sha256(rawToken);
        redisTemplate.opsForValue().set(key, email, ttl); // SET command to save key, email and ttl

        return rawToken;
    }

    public String consumeAndRotate(String rawToken) {
        String key = "refresh:" + sha256(rawToken);
        String email = redisTemplate.opsForValue().getAndDelete(key);
        if (email == null) {
            throw new InvalidRefreshTokenException("Refresh token inválido, expirado ou já foi utilizado"); // 401 (Unauthorized)
        }
        return email;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

}