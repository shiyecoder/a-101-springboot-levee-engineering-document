package com.dike.doc.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 *
 * <p>该工具类基于Spring Security提供的BCryptPasswordEncoder实现密码的加密和校验功能。</p>
 * <p>BCrypt算法的特点：</p>
 * <ul>
 *     <li>单向加密：只能加密，无法解密（即无法从密文还原明文）</li>
 *     <li>自带盐值：每次加密同一个明文会产生不同的密文，有效防止彩虹表攻击</li>
 *     <li>可调节强度：可以通过调整工作因子来控制加密的计算复杂度</li>
 * </ul>
 * <p>使用场景：</p>
 * <ul>
 *     <li>用户注册时，对明文密码进行加密后存储到数据库</li>
 *     <li>用户登录时，将输入的明文密码与数据库中存储的密文进行比对</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public class PasswordUtil {

    /**
     * BCrypt密码编码器实例（静态共享，线程安全）
     */
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /**
     * 私有构造方法，防止外部实例化
     * 本类为纯工具类，所有方法均为静态方法，无需创建实例
     */
    private PasswordUtil() {
    }

    /**
     * 对明文密码进行BCrypt加密
     *
     * <p>将用户输入的明文密码加密为BCrypt格式的密文。</p>
     * <p>注意：由于BCrypt自带随机盐值，同一明文密码每次加密的结果都不同。</p>
     *
     * @param password 明文密码
     * @return 加密后的BCrypt密文字符串
     */
    public static String encode(String password) {
        return ENCODER.encode(password);
    }

    /**
     * 校验明文密码与加密密码是否匹配
     *
     * <p>将用户输入的明文密码与数据库中存储的BCrypt密文进行比对。</p>
     * <p>BCrypt会从密文中提取盐值，然后对明文进行同样的加密操作，最后比较结果是否一致。</p>
     *
     * @param rawPassword     用户输入的明文密码
     * @param encodedPassword 数据库中存储的BCrypt加密密文
     * @return true-密码匹配，false-密码不匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return ENCODER.matches(rawPassword, encodedPassword);
    }
}
