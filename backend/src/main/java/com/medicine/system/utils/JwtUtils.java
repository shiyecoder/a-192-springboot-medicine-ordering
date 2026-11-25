package com.medicine.system.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT工具类 - 用于生成和验证Token
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 生成JWT Token
     * @param userId 用户ID
     * @param username 用户名
     * @param roleKey 角色标识
     * @return Token字符串
     */
    public String generateToken(Long userId, String username, String roleKey) {
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withClaim("roleKey", roleKey)
                .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
                .sign(Algorithm.HMAC256(secret));
    }

    /**
     * 验证并解析Token
     * @param token Token字符串
     * @return 解析后的JWT对象
     */
    public DecodedJWT verifyToken(String token) {
        return JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
    }

    /**
     * 从Token中获取用户ID
     */
    public Long getUserId(String token) {
        return verifyToken(token).getClaim("userId").asLong();
    }

    /**
     * 从Token中获取用户名
     */
    public String getUsername(String token) {
        return verifyToken(token).getClaim("username").asString();
    }

    /**
     * 从Token中获取角色标识
     */
    public String getRoleKey(String token) {
        return verifyToken(token).getClaim("roleKey").asString();
    }
}
