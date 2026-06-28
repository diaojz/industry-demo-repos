package com.zykj.his.common;

/**
 * 当前登录用户上下文（基于 ThreadLocal）。
 * 由 AuthInterceptor 在请求进入时写入，业务层读取当前操作医生工号、科室、角色。
 */
public class UserContext {

    private static final ThreadLocal<String> CURRENT_STAFF = new ThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_DEPT = new ThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_ROLE = new ThreadLocal<>();

    public static void set(String staffId, String deptCode, String role) {
        CURRENT_STAFF.set(staffId);
        CURRENT_DEPT.set(deptCode);
        CURRENT_ROLE.set(role);
    }

    public static String staffId() {
        return CURRENT_STAFF.get();
    }

    public static String deptCode() {
        return CURRENT_DEPT.get();
    }

    public static String role() {
        return CURRENT_ROLE.get();
    }

    public static void clear() {
        CURRENT_STAFF.remove();
        CURRENT_DEPT.remove();
        CURRENT_ROLE.remove();
    }
}
