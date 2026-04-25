package br.com.agendamento.config;

import br.com.agendamento.api.dto.UsuarioView;
import br.com.agendamento.model.TipoUsuario;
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
        Object usuarioLogado = request.getSession(false) != null
                ? request.getSession().getAttribute(WebConstants.SESSION_USUARIO)
                : null;
        if (!(usuarioLogado instanceof UsuarioView usuarioView)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        if (temPermissao(path, request.getMethod(), usuarioView.getTipo())) {
            return true;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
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

    private static boolean temPermissao(String path, String metodo, TipoUsuario tipo) {
        if (tipo == null) {
            return false;
        }
        if (tipo == TipoUsuario.CEO) {
            return true;
        }
        if (path.startsWith("/api/auth/")) {
            return true;
        }
        if (tipo == TipoUsuario.GERENTE) {
            if (path.matches("^/api/admin/profissionais/\\d+$") && "DELETE".equalsIgnoreCase(metodo)) {
                return false;
            }
            return true;
        }
        if (tipo == TipoUsuario.ATENDENTE) {
            if (path.startsWith("/api/agendamentos")) {
                return true;
            }
            if (path.startsWith("/api/admin/bloqueios")) {
                return true;
            }
            if (path.equals("/api/admin/dashboard") && "GET".equalsIgnoreCase(metodo)) {
                return true;
            }
            if (path.equals("/api/admin/dashboard/relatorio-diario") && "GET".equalsIgnoreCase(metodo)) {
                return true;
            }
            if (path.equals("/api/admin/servicos") && ("GET".equalsIgnoreCase(metodo) || "POST".equalsIgnoreCase(metodo))) {
                return true;
            }
            if (path.equals("/api/admin/profissionais") && "GET".equalsIgnoreCase(metodo)) {
                return true;
            }
            return false;
        }
        return false;
    }
}
