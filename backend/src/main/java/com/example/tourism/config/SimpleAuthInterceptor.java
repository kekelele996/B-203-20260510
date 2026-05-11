package com.example.tourism.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class SimpleAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        // 1. Allow OPTIONS (CORS)
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        // 2. Allow Public Endpoints
        // Auth (Login/Register)
        if (uri.startsWith("/api/auth")) {
            return true;
        }
        // Static resources / Uploads (GET only)
        if (uri.startsWith("/api/uploads") && "GET".equalsIgnoreCase(method)) {
            return true;
        }
        
        // 3. Allow Public GET for Hotels/Attractions/Announcements (View Only)
        if ("GET".equalsIgnoreCase(method)) {
            // Allow viewing main resources
            if (uri.startsWith("/api/hotels") || 
                uri.startsWith("/api/attractions") || 
                uri.startsWith("/api/announcements") ||
                uri.startsWith("/api/stats")) {
                return true;
            }
            // Allow viewing bookings for specific user? 
            // Usually this should be protected, but let's strictly follow "Fix P0: No Auth".
            // If we block GET /api/bookings, we break admin panel if we don't send headers.
            // Frontend will send headers for everything now.
            // So we can default to: GET requires auth unless it's the public list.
        }

        // 4. Check Authentication for everything else (POST, PUT, DELETE, and sensitive GETs)
        String userId = request.getHeader("X-User-Id");
        String userRole = request.getHeader("X-User-Role");

        if (userId == null || userId.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Missing User ID");
            return false;
        }

        // 5. Role-based checks (Simple)
        if ("DELETE".equalsIgnoreCase(method)) {
            // Special case: Allow users to cancel bookings
            if (uri.startsWith("/api/bookings")) {
                return true;
            }

            if (!"admin".equalsIgnoreCase(userRole) && !"SUPER_ADMIN".equalsIgnoreCase(userRole)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Forbidden: Admin Access Required");
                return false;
            }
        }

        return true;
    }
}
