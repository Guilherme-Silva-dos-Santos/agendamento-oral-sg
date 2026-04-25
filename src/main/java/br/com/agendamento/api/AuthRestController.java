package br.com.agendamento.api;

import br.com.agendamento.api.dto.ErrorResponse;
import br.com.agendamento.api.dto.LoginRequest;
import br.com.agendamento.api.dto.UsuarioView;
import br.com.agendamento.config.WebConstants;
import br.com.agendamento.controller.AdminController;
import br.com.agendamento.model.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AdminController adminController;

    public AuthRestController(AdminController adminController) {
        this.adminController = adminController;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session) {
        if (request.getEmail() == null || request.getEmail().isBlank()
                || request.getSenha() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Email e senha sao obrigatorios."));
        }
        try {
            Usuario u = adminController.login(request.getEmail().trim(), request.getSenha());
            UsuarioView view =
                    new UsuarioView(u.getId(), u.getNome(), u.getEmail(), u.getTipo());
            session.setAttribute(WebConstants.SESSION_USUARIO, view);
            return ResponseEntity.ok(view);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Credenciais invalidas."));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioView> me(HttpSession session) {
        Object attr = session != null ? session.getAttribute(WebConstants.SESSION_USUARIO) : null;
        if (!(attr instanceof UsuarioView view)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(view);
    }
}
