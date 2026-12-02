package com.example.leave_management.config;

import com.example.leave_management.entity.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class ManagerAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("managerId") == null) {
            boolean otherRoleLoggedIn = session != null
                    && (session.getAttribute("employeeId") != null
                    || session.getAttribute("userRole") != null);
            String target = otherRoleLoggedIn
                    ? "/manager/access-denied"
                    : "/manager/login";
            response.sendRedirect(request.getContextPath() + target);
            return false;
        }

        Object role = session.getAttribute("userRole");
        if (role == null || !Role.MANAGER.name().equals(role.toString())) {
            response.sendRedirect(request.getContextPath() + "/manager/access-denied");
            return false;
        }

        return true;
    }
}
