package com.grade.common;

/**
 * 当前登录用户上下文，基于 ThreadLocal 在一次请求内传递身份信息。
 */
public class AuthContext {

    private static final ThreadLocal<JwtUtil.Claims> HOLDER = new ThreadLocal<>();

    public static void set(JwtUtil.Claims claims) {
        HOLDER.set(claims);
    }

    public static JwtUtil.Claims get() {
        return HOLDER.get();
    }

    public static Long currentUserId() {
        return HOLDER.get() == null ? null : HOLDER.get().getUserId();
    }

    public static String currentRole() {
        return HOLDER.get() == null ? null : HOLDER.get().getRole();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
