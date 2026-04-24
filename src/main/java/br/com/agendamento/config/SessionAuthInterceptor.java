package br.com.agendamento.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/") || isPublicPath(path, request)) {
            return true;
        }
        if (request.getSession(false) != null
                && request.getSession().getAttribute(WebConstants.SESSION_USUARIO) != null) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }

    private static boolean isPublicPath(String path, HttpServletRequest request) {
        if (path.equals("/api/auth/login") && "POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (path.equals("/api/auth/me") && "GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        return false;
    }
}
