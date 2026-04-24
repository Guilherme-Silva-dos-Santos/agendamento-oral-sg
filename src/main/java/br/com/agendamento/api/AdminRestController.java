package br.com.agendamento.api;

import br.com.agendamento.api.dto.CriarUsuarioRequest;
import br.com.agendamento.api.dto.RelatorioAtividadeDiariaResponse;
import br.com.agendamento.api.dto.UsuarioView;
import br.com.agendamento.config.WebConstants;
import br.com.agendamento.controller.AdminController;
import br.com.agendamento.model.HorarioBloqueado;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Servico;
import br.com.agendamento.model.TipoUsuario;
import br.com.agendamento.model.Usuario;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final AdminController admin;

    public AdminRestController(AdminController admin) {
        this.admin = admin;
    }

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        return admin.carregarDashboard();
    }

    @GetMapping("/usuarios")
    public List<UsuarioView> listarUsuarios() {
        return admin.listarUsuarios().stream()
                .map(this::toUsuarioView)
                .toList();
    }

    @PostMapping("/usuarios")
    public void cadastrarUsuario(@RequestBody CriarUsuarioRequest request, HttpSession session) {
        UsuarioView usuarioLogado = currentUser(session);
        if (request.getTipo() == TipoUsuario.CEO && usuarioLogado.getTipo() != TipoUsuario.CEO) {
            throw new IllegalArgumentException("Apenas o CEO pode cadastrar outro usuario CEO.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(request.getSenha());
        usuario.setTipo(request.getTipo());
        admin.cadastrarUsuario(usuario);
    }

    @GetMapping("/dashboard/relatorio-diario")
    public RelatorioAtividadeDiariaResponse relatorioDiario(
            @RequestParam(required = false) LocalDate data) {
        return admin.carregarRelatorioAtividadesDiarias(data);
    }

    @GetMapping("/profissionais")
    public List<Profissional> listarProfissionais() {
        return admin.listarProfissionais();
    }

    @PostMapping("/profissionais")
    public void cadastrarProfissional(@RequestBody Profissional profissional) {
        admin.cadastrarProfissional(profissional);
    }

    @PutMapping("/profissionais/{id}")
    public void atualizarProfissional(@PathVariable Long id, @RequestBody Profissional profissional) {
        profissional.setId(id);
        admin.atualizarProfissional(profissional);
    }

    @DeleteMapping("/profissionais/{id}")
    public void inativarProfissional(@PathVariable Long id) {
        admin.inativarProfissional(id);
    }

    @GetMapping("/servicos")
    public List<Servico> listarServicos() {
        return admin.listarServicos();
    }

    @PostMapping("/servicos")
    public void cadastrarServico(@RequestBody Servico servico) {
        admin.cadastrarServico(servico);
    }

    @PutMapping("/servicos/{id}")
    public void atualizarServico(@PathVariable Long id, @RequestBody Servico servico) {
        servico.setId(id);
        admin.atualizarServico(servico);
    }

    @DeleteMapping("/servicos/{id}")
    public void inativarServico(@PathVariable Long id) {
        admin.inativarServico(id);
    }

    @GetMapping("/bloqueios")
    public List<HorarioBloqueado> listarBloqueios() {
        return admin.listarBloqueios();
    }

    @PostMapping("/bloqueios")
    public void cadastrarBloqueio(@RequestBody HorarioBloqueado bloqueio) {
        admin.cadastrarBloqueio(bloqueio);
    }

    @DeleteMapping("/bloqueios/{id}")
    public void removerBloqueio(@PathVariable Long id) {
        admin.removerBloqueio(id);
    }

    private UsuarioView toUsuarioView(Usuario usuario) {
        return new UsuarioView(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo());
    }

    private UsuarioView currentUser(HttpSession session) {
        Object raw = session != null ? session.getAttribute(WebConstants.SESSION_USUARIO) : null;
        if (!(raw instanceof UsuarioView view)) {
            throw new IllegalStateException("Sessao invalida.");
        }
        return view;
    }
}
