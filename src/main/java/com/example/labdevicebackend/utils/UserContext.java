package com.example.labdevicebackend.utils;

import com.example.labdevicebackend.entity.User;

/**
 * 当前登录用户上下文（ThreadLocal）：
 * 拦截器解析 JWT 后写入，业务代码随时读取，请求结束时清理
 */
public final class UserContext {

    private static final ThreadLocal<User> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    /** 设置当前用户 */
    public static void set(User user) {
        HOLDER.set(user);
    }

    /** 获取当前用户（未登录返回 null） */
    public static User get() {
        return HOLDER.get();
    }

    /** 获取当前用户ID */
    public static Long getUserId() {
        User user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    /** 获取当前用户角色 */
    public static Integer getRole() {
        User user = HOLDER.get();
        return user == null ? null : user.getRole();
    }

    /** 清理，防止线程复用导致的数据串用 */
    public static void clear() {
        HOLDER.remove();
    }
}
