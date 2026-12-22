package com.minibank.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Lớp tiện ích hỗ trợ tạo và giải mã JSON Web Token (JWT) cho xác thực người dùng.
 */
@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expirationMs;

    /**
     * Khởi tạo {@link JwtUtil} với khóa bí mật HMAC và thời gian hết hạn của token.
     *
     * @param secret chuỗi khóa bí mật dùng để ký và xác minh JWT
     * @param expirationMs thời gian sống của token tính bằng mili-giây
     */
    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Tạo chuỗi JWT chứa tên đăng nhập và vai trò của người dùng.
     *
     * @param username tên đăng nhập của người dùng
     * @param role vai trò của người dùng trong hệ thống
     * @return chuỗi JWT đã được ký
     */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Xác minh chữ ký và giải mã chuỗi JWT để lấy các thông tin (claims) bên trong.
     *
     * @param token chuỗi JWT cần giải mã
     * @return đối tượng {@link Claims} chứa dữ liệu payload của token
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
