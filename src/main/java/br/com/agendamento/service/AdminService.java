package br.com.agendamento.service;

import br.com.agendamento.api.dto.RelatorioAtividadeDiariaResponse;
import br.com.agendamento.dao.AgendamentoDao;
import br.com.agendamento.dao.HorarioBloqueadoDao;
import br.com.agendamento.dao.ProfissionalDao;
import br.com.agendamento.dao.ServicoDao;
import br.com.agendamento.dao.UsuarioDao;
import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.HorarioBloqueado;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Servico;
import br.com.agendamento.model.StatusRegistro;
import br.com.agendamento.model.TipoUsuario;
import br.com.agendamento.model.Usuario;
import java.time.LocalDate;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class AdminService {

    private final UsuarioDao usuarioDao;
    private final AgendamentoDao agendamentoDao;
    private final ProfissionalDao profissionalDao;
    private final ServicoDao servicoDao;
    private final HorarioBloqueadoDao horarioBloqueadoDao;

    public AdminService(
            UsuarioDao usuarioDao,
            AgendamentoDao agendamentoDao,
            ProfissionalDao profissionalDao,
            ServicoDao servicoDao,
            HorarioBloqueadoDao horarioBloqueadoDao) {
        this.usuarioDao = usuarioDao;
        this.agendamentoDao = agendamentoDao;
        this.profissionalDao = profissionalDao;
        this.servicoDao = servicoDao;
        this.horarioBloqueadoDao = horarioBloqueadoDao;
    }

    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioDao.autenticar(email, senha);
        if (usuario == null) {
            throw new IllegalArgumentException("Credenciais invalidas.");
        }
        return usuario;
    }

    public List<Usuario> listarUsuarios() {
        return usuarioDao.listarTodos();
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Dados do usuario obrigatorios.");
        }
        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome do usuario obrigatorio.");
        }
        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("E-mail do usuario obrigatorio.");
        }
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new IllegalArgumentException("Senha do usuario obrigatoria.");
        }
        if (usuario.getTipo() == null) {
            throw new IllegalArgumentException("Tipo de usuario obrigatorio.");
        }
        String emailNormalizado = usuario.getEmail().trim().toLowerCase();
        if (usuarioDao.existePorEmail(emailNormalizado)) {
            throw new IllegalArgumentException("Ja existe um usuario com este e-mail.");
        }
        usuario.setEmail(emailNormalizado);
        usuario.setNome(usuario.getNome().trim());
        usuario.setSenha(usuario.getSenha().trim());
        if (usuario.getTipo() == TipoUsuario.CEO && usuarioDao.listarTodos().stream().anyMatch(u -> u.getTipo() == TipoUsuario.CEO)) {
            throw new IllegalArgumentException("Ja existe um usuario CEO cadastrado.");
        }
        usuarioDao.salvar(usuario);
    }

    public Map<String, Long> gerarMetricasDashboard() {
        // Metricas simples para visao rapida operacional no menu admin.
        Map<String, Long> metricas = new HashMap<>();
        metricas.put("totalAgendamentos", agendamentoDao.contarTotal());
        metricas.put("agendamentosDoDia", agendamentoDao.contarDoDia(LocalDate.now()));
        return metricas;
    }

    public RelatorioAtividadeDiariaResponse gerarRelatorioAtividadesDiarias(LocalDate dataReferencia) {
        LocalDate data = dataReferencia != null ? dataReferencia : LocalDate.now();
        List<Agendamento> consultasDoDia = agendamentoDao.listarPorFiltro(data, null, null);
        return new RelatorioAtividadeDiariaResponse(
                data,
                consultasDoDia.size(),
                consultasDoDia,
                List.of());
    }

    public void cadastrarProfissional(Profissional profissional) {
        validarProfissional(profissional);
        profissional.setStatus(StatusRegistro.ATIVO);
        profissionalDao.salvar(profissional);
    }

    public List<Profissional> listarProfissionais() {
        return profissionalDao.listarTodos();
    }

    public void atualizarProfissional(Profissional profissional) {
        if (profissional.getId() == null) {
            throw new IllegalArgumentException("ID do profissional obrigatorio.");
        }
        validarProfissional(profissional);
        profissionalDao.atualizar(profissional);
    }

    public void inativarProfissional(Long id) {
        profissionalDao.inativar(id);
    }

    public void cadastrarServico(Servico servico) {
        validarServico(servico);
        servico.setStatus(StatusRegistro.ATIVO);
        servicoDao.salvar(servico);
    }

    public List<Servico> listarServicos() {
        return servicoDao.listarTodos();
    }

    public void atualizarServico(Servico servico) {
        if (servico.getId() == null) {
            throw new IllegalArgumentException("ID do servico obrigatorio.");
        }
        validarServico(servico);
        servicoDao.atualizar(servico);
    }

    public void inativarServico(Long id) {
        servicoDao.inativar(id);
    }

    public void cadastrarBloqueio(HorarioBloqueado bloqueio) {
        // Bloqueio impacta imediatamente a validacao de novos agendamentos.
        validarBloqueio(bloqueio);
        horarioBloqueadoDao.salvar(bloqueio);
    }

    public List<HorarioBloqueado> listarBloqueios() {
        return horarioBloqueadoDao.listarTodos();
    }

    public void removerBloqueio(Long id) {
        horarioBloqueadoDao.remover(id);
    }

    private void validarProfissional(Profissional profissional) {
        if (profissional.getNome() == null || profissional.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome do profissional obrigatorio.");
        }
        if (profissional.getEspecialidade() == null || profissional.getEspecialidade().isBlank()) {
            throw new IllegalArgumentException("Especialidade obrigatoria.");
        }
        if (profissional.getStatus() == null) {
            profissional.setStatus(StatusRegistro.ATIVO);
        }
    }

    private void validarServico(Servico servico) {
        if (servico.getNomeServico() == null || servico.getNomeServico().isBlank()) {
            throw new IllegalArgumentException("Nome do servico obrigatorio.");
        }
        if (servico.getDuracao() == null || servico.getDuracao() <= 0) {
            throw new IllegalArgumentException("Duracao deve ser maior que zero.");
        }
        if (servico.getValor() == null || servico.getValor().signum() <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero.");
        }
        if (servico.getStatus() == null) {
            servico.setStatus(StatusRegistro.ATIVO);
        }
    }

    private void validarBloqueio(HorarioBloqueado bloqueio) {
        if (bloqueio.getIdProfissional() == null) {
            throw new IllegalArgumentException("ID do profissional obrigatorio.");
        }
        if (bloqueio.getData() == null) {
            throw new IllegalArgumentException("Data do bloqueio obrigatoria.");
        }
        if (bloqueio.getHorario() == null) {
            throw new IllegalArgumentException("Horario do bloqueio obrigatorio.");
        }
        if (bloqueio.getMotivo() == null || bloqueio.getMotivo().isBlank()) {
            throw new IllegalArgumentException("Motivo do bloqueio obrigatorio.");
        }
    }

}
