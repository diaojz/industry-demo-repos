package com.eduhub.academic.tenant;

/**
 * 多租户上下文。SaaS 同库共表，所有业务查询/写入须按 tenantId 隔离。
 * 由 TenantInterceptor 从登录态解析后写入。
 */
public class TenantContext {

    private static final ThreadLocal<Long> TENANT = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void set(Long tenantId, Long userId, String role) {
        TENANT.set(tenantId);
        USER.set(userId);
        ROLE.set(role);
    }

    public static Long tenantId() {
        return TENANT.get();
    }

    public static Long userId() {
        return USER.get();
    }

    public static String role() {
        return ROLE.get();
    }

    public static void clear() {
        TENANT.remove();
        USER.remove();
        ROLE.remove();
    }
}
