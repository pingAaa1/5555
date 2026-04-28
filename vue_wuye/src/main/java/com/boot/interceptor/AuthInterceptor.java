package com.boot.interceptor;

import com.boot.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

/**
 * JWT-based authentication interceptor.
 * Protects admin and sensitive user endpoints from unauthorized access.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    // Paths that do NOT require authentication
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/login/login.action",
            "/login/exit.action",
            "/login/userLogin.action",
            "/index/login.action",
            "/index/front.action",
            "/index/index.action",
            "/index/article.action",
            "/index/read.action",
            "/index/register.action",
            "/builds/getAllBuilds.action",
            "/builds/getBuildsMap.action"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Always allow OPTIONS (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getServletPath();

        // Allow public paths
        for (String pub : PUBLIC_PATHS) {
            if (path.endsWith(pub)) {
                return true;
            }
        }

        // Allow file upload (used within admin forms)
        if (path.contains("/ajaxupload/")) {
            return true;
        }

        // Extract JWT token from Authorization header
        String authHeader = request.getHeader("Authorization");
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        if (token == null || !JwtUtil.validateToken(token)) {
            sendForbidden(response, "未登录或Token已过期，请重新登录");
            return false;
        }

        // Attach userId and role to request attributes for downstream use
        request.setAttribute("currentUserId", JwtUtil.getUserIdFromToken(token));
        request.setAttribute("currentUserRole", JwtUtil.getRoleFromToken(token));
        return true;
    }

    private void sendForbidden(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write("{\"success\":false,\"code\":401,\"message\":\"" + message + "\"}");
        writer.flush();
    }
}
