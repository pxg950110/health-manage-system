package com.health.common.context;

import com.health.common.util.JwtUtil;

/**
 * 用户上下文持有者 - 用于在请求处理过程中存储和获取用户信息
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    private static final ThreadLocal<String> TOKEN = new ThreadLocal<>();

    /**
     * 设置用户信息
     */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /**
     * 设置用户名
     */
    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    /**
     * 设置Token
     */
    public static void setToken(String token) {
        TOKEN.set(token);
    }

    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /**
     * 获取用户名
     */
    public static String getUsername() {
        return USERNAME.get();
    }

    /**
     * 获取Token
     */
    public static String getToken() {
        return TOKEN.get();
    }

    /**
     * 清除上下文
     */
    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
        TOKEN.remove();
    }
}
