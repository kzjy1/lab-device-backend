package com.example.labdevicebackend.utils;

import com.example.labdevicebackend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责令牌的生成与解析
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    /** 令牌有效期（毫秒） */
    @Value("${jwt.expire}")
    private long expire;

    /** 根据密钥生成签名密钥（HS256 要求密钥 >= 256 位） */
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT 令牌
     *
     * @param user 登录用户
     * @return 令牌字符串
     */
    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getId())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expire))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析 JWT 令牌，失效/篡改时抛出异常
     *
     * @param token 令牌字符串
     * @return 载荷 Claims
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从令牌中获取用户ID
     */
    public Long getUserId(String token) {
        return parseToken(token).get("userId", Long.class);
    }

    /**
     * 从令牌中获取角色
     */
    public Integer getRole(String token) {
        return parseToken(token).get("role", Integer.class);
    }
}
