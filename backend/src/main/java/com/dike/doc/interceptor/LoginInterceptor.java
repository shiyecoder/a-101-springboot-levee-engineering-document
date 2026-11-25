package com.dike.doc.interceptor;

import com.dike.doc.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录认证拦截器
 *
 * <p>该拦截器用于验证用户的登录状态，确保只有已登录的用户才能访问受保护的接口。</p>
 * <p>认证流程：</p>
 * <ol>
 *     <li>从请求头中获取Authorization字段的值</li>
 *     <li>检查Authorization是否以"Bearer "开头（Bearer Token认证方式）</li>
 *     <li>提取JWT令牌并调用JwtUtil进行验证</li>
 *     <li>验证通过：从令牌中提取userId和username，存入request的attribute中，供后续Controller使用</li>
 *     <li>验证失败：返回401未授权状态码和错误信息</li>
 * </ol>
 *
 * <p>前端请求格式示例：</p>
 * <pre>
 *     Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.xxxxx.xxxxx
 * </pre>
 *
 * @author dike
 * @version 1.0
 */
@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 注入JWT工具类，用于令牌的验证和信息提取
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * JSON序列化工具，用于将错误响应转换为JSON字符串
     */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Authorization请求头中Bearer令牌的前缀
     */
    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * 请求预处理方法（在Controller方法执行之前调用）
     *
     * <p>该方法在每个请求到达Controller之前执行，用于验证用户的JWT令牌。</p>
     * <p>处理逻辑：</p>
     * <ol>
     *     <li>从请求头获取Authorization字段</li>
     *     <li>检查是否包含有效的Bearer Token</li>
     *     <li>使用JwtUtil验证令牌有效性</li>
     *     <li>验证成功：将用户信息存入request属性，放行请求</li>
     *     <li>验证失败：返回401错误响应，拦截请求</li>
     * </ol>
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象（即将执行的Controller方法）
     * @return true-放行请求，false-拦截请求
     * @throws Exception 处理过程中可能出现的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS预检请求直接放行（CORS跨域预检请求不携带Token）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取Authorization字段的值
        String authHeader = request.getHeader("Authorization");

        // 检查Authorization请求头是否存在且以"Bearer "开头
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("请求未携带有效的Authorization头，请求路径：{}", request.getRequestURI());
            // 返回401未授权错误
            sendUnauthorizedResponse(response, "未登录或令牌缺失，请先登录");
            return false;  // 拦截请求，不继续执行Controller方法
        }

        // 提取Bearer前缀后面的JWT令牌字符串
        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            // 验证JWT令牌是否有效（包括是否过期、是否被篡改等）
            if (!jwtUtil.validateToken(token)) {
                log.warn("JWT令牌验证失败（可能已过期），请求路径：{}", request.getRequestURI());
                sendUnauthorizedResponse(response, "登录已过期，请重新登录");
                return false;  // 令牌无效，拦截请求
            }

            // 令牌验证通过，从令牌中提取用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);        // 提取用户ID
            String username = jwtUtil.getUsernameFromToken(token);  // 提取用户名

            // 将用户信息存储到request的attribute中，供后续Controller使用
            // Controller中可通过 request.getAttribute("userId") 获取当前登录用户的ID
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);

            log.debug("用户认证成功，userId={}，username={}，请求路径：{}", userId, username, request.getRequestURI());
            return true;  // 放行请求，继续执行Controller方法

        } catch (Exception e) {
            // JWT解析过程中出现异常（令牌格式错误、签名不匹配等）
            log.error("JWT令牌解析异常，请求路径：{}，异常信息：{}", request.getRequestURI(), e.getMessage());
            sendUnauthorizedResponse(response, "令牌无效，请重新登录");
            return false;  // 拦截请求
        }
    }

    /**
     * 向客户端发送401未授权响应
     *
     * <p>当JWT令牌验证失败时，向前端返回统一格式的JSON错误响应。</p>
     * <p>响应格式：</p>
     * <pre>
     * {
     *     "code": 401,
     *     "message": "错误描述信息"
     * }
     * </pre>
     *
     * @param response HTTP响应对象
     * @param message  错误描述信息
     * @throws IOException 写入响应流时可能出现的IO异常
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        // 设置HTTP状态码为401（未授权）
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // 设置响应内容类型为JSON，编码为UTF-8
        response.setContentType("application/json;charset=UTF-8");

        // 构建错误响应体
        Map<String, Object> result = new HashMap<>(4);
        result.put("code", 401);         // 错误状态码
        result.put("message", message);  // 错误描述信息

        // 将Map转换为JSON字符串并写入响应输出流
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
