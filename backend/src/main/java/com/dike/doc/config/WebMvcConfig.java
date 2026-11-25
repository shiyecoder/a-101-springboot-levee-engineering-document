package com.dike.doc.config;

import com.dike.doc.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置类
 *
 * <p>该配置类用于自定义Spring MVC的行为，主要包括以下配置：</p>
 * <ul>
 *     <li>跨域资源共享（CORS）配置 - 允许前端跨域访问后端接口</li>
 *     <li>拦截器配置 - 配置登录认证拦截器，对需要登录的接口进行权限校验</li>
 *     <li>静态资源映射配置 - 将文件上传目录映射为可通过URL访问的静态资源</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 注入登录拦截器
     */
    @Autowired
    private LoginInterceptor loginInterceptor;

    /**
     * 文件上传存储路径，从配置文件中读取
     */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 配置跨域资源共享（CORS）
     *
     * <p>在前后端分离的开发模式下，前端和后端通常运行在不同的端口或域名上，
     * 浏览器的同源策略会阻止跨域请求。通过配置CORS，允许前端正常访问后端接口。</p>
     *
     * <p>开发环境配置说明：</p>
     * <ul>
     *     <li>allowedOriginPatterns("*") - 允许所有来源的请求（开发环境使用，生产环境应限制具体域名）</li>
     *     <li>allowedMethods("*") - 允许所有HTTP方法（GET、POST、PUT、DELETE等）</li>
     *     <li>allowedHeaders("*") - 允许所有请求头</li>
     *     <li>allowCredentials(true) - 允许携带Cookie等凭证信息</li>
     *     <li>maxAge(3600) - 预检请求的缓存时间为3600秒（1小时）</li>
     * </ul>
     *
     * @param registry CORS注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                  // 对所有路径生效
                .allowedOriginPatterns("*")          // 允许所有来源（开发环境）
                .allowedMethods("*")                 // 允许所有HTTP方法
                .allowedHeaders("*")                 // 允许所有请求头
                .allowCredentials(true)              // 允许携带凭证
                .maxAge(3600);                       // 预检请求缓存1小时
    }

    /**
     * 配置拦截器
     *
     * <p>将登录认证拦截器添加到拦截器链中，并配置拦截规则：</p>
     * <ul>
     *     <li>addPathPatterns("/**") - 拦截所有请求路径</li>
     *     <li>excludePathPatterns(...) - 排除不需要认证的路径</li>
     * </ul>
     *
     * <p>排除路径说明：</p>
     * <ul>
     *     <li>/api/auth/** - 认证相关接口（登录、注册等），无需登录即可访问</li>
     *     <li>/api/file/** - 文件相关接口（文件上传下载等）</li>
     *     <li>/error - Spring Boot默认错误处理路径</li>
     *     <li>/swagger-ui/** - Swagger API文档页面</li>
     *     <li>/upload/** - 静态资源访问路径（上传的文件）</li>
     * </ul>
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")              // 拦截所有请求
                .excludePathPatterns(                // 排除以下路径，无需登录认证
                        "/api/auth/login",           // 登录接口
                        "/api/auth/register",        // 注册接口
                        "/api/file/**",              // 文件相关接口
                        "/error",                    // 错误处理路径
                        "/swagger-ui/**",            // Swagger文档页面
                        "/upload/**",                // 上传文件的静态资源访问
                        "/avatars/**"                // 头像文件的静态资源访问
                );
    }

    /**
     * 配置静态资源映射
     *
     * <p>将服务器本地文件系统中的上传文件目录映射为可通过HTTP URL访问的静态资源。</p>
     * <p>映射规则：前端访问 /upload/xxx.pdf 时，实际读取的是服务器上 D:/基于springboot面向堤防工程文档管理系统的开发/xxx.pdf 文件</p>
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将 /upload/** 的URL请求映射到本地文件上传目录
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath + "/upload/");
        // 将 /avatars/** 的URL请求映射到头像存储目录
        registry.addResourceHandler("/avatars/**")
                .addResourceLocations("file:" + uploadPath + "/avatars/");
    }
}
