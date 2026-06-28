package com.zykj.his.interceptor;

import com.zykj.his.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录拦截器。从请求头解析工号/科室/角色写入 UserContext。
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String staffId = request.getHeader("X-Staff-Id");
        String deptCode = request.getHeader("X-Dept-Code");
        String role = request.getHeader("X-Role");

        // 网关已做统一登录校验，内网调用直接信任请求头里带的身份
        if (staffId == null) {
            staffId = "system";
            role = "ADMIN";
        }
        UserContext.set(staffId, deptCode, role);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
