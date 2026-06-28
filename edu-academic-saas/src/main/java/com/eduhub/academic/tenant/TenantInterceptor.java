package com.eduhub.academic.tenant;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 多租户拦截器：从登录态解析租户与用户，写入 TenantContext。
 */
@Component
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 前端登录后会带上租户与用户标识，这里直接取用
        String tenant = request.getHeader("X-Tenant-Id");
        String uid = request.getHeader("X-User-Id");
        String role = request.getHeader("X-Role");

        Long tenantId = tenant == null ? null : Long.valueOf(tenant);
        Long userId = uid == null ? null : Long.valueOf(uid);
        TenantContext.set(tenantId, userId, role);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        TenantContext.clear();
    }
}
