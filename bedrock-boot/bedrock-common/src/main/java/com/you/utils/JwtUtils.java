package com.you.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Jwt 工具类
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtUtils {

    // Token 过期时间（单位：秒）
    private long expire;

    // JWT 签名密钥，用于生成和验证签名，确保 token 未被篡改
    private String secret;

    // Token 存放的 HTTP 请求头名称
    private String header;

    /**
     * 生成 JWT Token
     * @param username
     * @return
     */
    public String generateToken(String username) {

        // 获取当前时间（签发时间）
        Date nowDate = new Date();

        // 计算过期时间
        Date expireDate = new Date(nowDate.getTime() + 1000 * expire);

        return
                // 使用 JJWT 库构建 JWT
                Jwts.builder()
                // 设置 JWT 头部参数
                .setHeaderParam("typ", "JWT")
                // 设置 JWT 主体
                .setSubject(username)
                // 设置签发时间
                .setIssuedAt(nowDate)
                // 设置过期时间
                .setExpiration(expireDate)
                // 设置签名算法和密钥
                .signWith(SignatureAlgorithm.HS512, secret)
                // 生成 compact 格式的 token
                .compact();
    }

    /**
     * 解析 JWT Token，获取 Claims（声明信息）
     * @param jwt
     * @return
     */
    public Claims getClaimByToken(String jwt) {
        try {
            return
                    // 使用 JJWT 解析器
                    Jwts.parser()
                    // 设置签名密钥
                    .setSigningKey(secret)
                    // 解析 JWT 字符串
                    .parseClaimsJws(jwt)
                    // 获取 Claims（载荷部分）
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 判断 JWT Token 是否已过期
     * @param claims
     * @return
     */
    public boolean isTokenExpired(Claims claims) {
        // 比较过期时间与当前时间，如果过期时间在当前时间之前，则表示 token 已过期
        return claims.getExpiration().before(new Date());
    }

}
