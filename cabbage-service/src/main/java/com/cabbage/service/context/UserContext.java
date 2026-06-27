package com.cabbage.service.context;

import com.cabbage.dal.entity.User;

/**
 * 用户上下文，基于 ThreadLocal 存储当前登录用户信息
 * 同一请求线程内任何地方都可以通过 UserContext.get() 获取当前用户
 */
public class UserContext {

    private static final ThreadLocal<User> USER_THREAD_LOCAL = new InheritableThreadLocal<>();

    public static void set(User user) {
        USER_THREAD_LOCAL.set(user);
    }

    public static User get() {
        return USER_THREAD_LOCAL.get();
    }

    public static Long getUserId() {
        User user = get();
        return user != null ? user.getId() : null;
    }

    public static String getUsername() {
        User user = get();
        return user != null ? user.getUsername() : null;
    }

    /**
     * 清除 ThreadLocal，防止内存泄漏
     * 必须在请求结束时调用（通常在 Interceptor 的 afterCompletion 中）
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}
