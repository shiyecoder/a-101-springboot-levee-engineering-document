package com.dike.doc.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT（JSON Web Token）工具类
 *
 * <p>该工具类用于处理JWT令牌的生成和验证操作，是系统身份认证机制的核心组件。</p>
 * <p>JWT令牌的工作流程：</p>
 * <ol>
 *     <li>用户登录成功后，服务端调用 generateToken 方法生成JWT令牌并返回给前端</li>
 *     <li>前端在后续请求中携带该令牌（放在Authorization请求头中）</li>
 *     <li>服务端拦截器通过 validateToken 方法验证令牌的有效性</li>
 *     <li>验证通过后，从令牌中提取用户信息（userId、username）</li>
 * </ol>
 *
 * @author dike
 * @version 1.0
 */
@Component
public class JwtUtil {

    /**
     * JWT签名密钥，从配置文件application.yml中读取
     * 用于对JWT令牌进行签名和验证，确保令牌未被篡改
     */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * JWT令牌有效期（毫秒），从配置文件application.yml中读取
     * 默认值为86400000毫秒（即24小时）
     */
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成JWT令牌
     *
     * <p>根据用户ID和用户名生成JWT令牌，令牌中包含以下信息：</p>
     * <ul>
     *     <li>userId - 用户ID，存储在Claims中</li>
     *     <li>username - 用户名，作为JWT的Subject</li>
     *     <li>创建时间和过期时间</li>
     * </ul>
     *
     * @param userId   用户ID
     * @param username 用户名
     * @return 生成的JWT令牌字符串
     */
    public String generateToken(Long userId, String username) {
        // 创建Claims（声明）Map，用于存储自定义信息
        Map<String, Object> claims = new HashMap<>(4);
        claims.put("userId", userId);       // 将用户ID放入声明中
        claims.put("username", username);   // 将用户名放入声明中

        // 获取当前时间，用于设置令牌的创建时间和过期时间
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);  // 过期时间 = 当前时间 + 有效期

        // 使用Jwts构建器创建JWT令牌
        return Jwts.builder()
                .setClaims(claims)                              // 设置自定义声明（包含userId和username）
                .setSubject(username)                           // 设置主题为用户名
                .setIssuedAt(now)                               // 设置令牌创建时间
                .setExpiration(expirationDate)                  // 设置令牌过期时间
                .signWith(SignatureAlgorithm.HS512, secret)     // 使用HS512算法和密钥进行签名
                .compact();                                     // 生成最终的JWT字符串
    }

    /**
     * 从JWT令牌中解析Claims（声明信息）
     *
     * <p>使用密钥对令牌进行解析和验证，如果令牌已过期或被篡改，将抛出异常。</p>
     *
     * @param token JWT令牌字符串
     * @return Claims对象，包含令牌中的所有声明信息
     */
    private Claims getClaimsFromToken(String token) {
        // 使用密钥解析JWT令牌，获取其中的声明信息
        return Jwts.parser()
                .setSigningKey(secret)      // 设置签名密钥（必须与生成时使用的密钥一致）
                .parseClaimsJws(token)      // 解析JWT令牌
                .getBody();                 // 获取Claims主体
    }

    /**
     * 从JWT令牌中获取用户ID
     *
     * @param token JWT令牌字符串
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        // 解析Claims，获取其中存储的userId字段
        Claims claims = getClaimsFromToken(token);
        // userId存储为Integer类型，需要转换为Long
        return Long.valueOf(claims.get("userId").toString());
    }

    /**
     * 从JWT令牌中获取用户名
     *
     * @param token JWT令牌字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        // 解析Claims，获取其中存储的username字段
        Claims claims = getClaimsFromToken(token);
        return claims.get("username").toString();
    }

    /**
     * 验证JWT令牌是否有效
     *
     * <p>验证逻辑：尝试解析令牌，如果解析成功且未过期则返回true，否则返回false。</p>
     * <p>可能导致验证失败的情况：</p>
     * <ul>
     *     <li>令牌已过期（ExpiredJwtException）</li>
     *     <li>令牌签名不匹配（SignatureException）</li>
     *     <li>令牌格式错误（MalformedJwtException）</li>
     *     <li>令牌为空或null</li>
     * </ul>
     *
     * @param token JWT令牌字符串
     * @return true-令牌有效，false-令牌无效
     */
    public boolean validateToken(String token) {
        try {
            // 尝试解析令牌，如果解析过程中没有抛出异常，说明令牌有效
            Claims claims = getClaimsFromToken(token);
            // 额外检查令牌是否已过期
            Date expirationDate = claims.getExpiration();
            return !expirationDate.before(new Date());
        } catch (Exception e) {
            // 解析过程中出现任何异常，说明令牌无效（过期、被篡改、格式错误等）
            return false;
        }
    }
}
