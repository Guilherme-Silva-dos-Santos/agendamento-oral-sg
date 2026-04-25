package br.com.agendamento.controller;

import br.com.agendamento.api.dto.RelatorioAtividadeDiariaResponse;
import br.com.agendamento.model.HorarioBloqueado;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Servico;
import br.com.agendamento.model.Usuario;
import java.time.LocalDate;
import java.util.List;
import br.com.agendamento.service.AdminService;
import java.util.Map;

public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    public Usuario login(String email, String senha) {
        return adminService.autenticar(email, senha);
    }

    public List<Usuario> listarUsuarios() {
        return adminService.listarUsuarios();
    }

    public void cadastrarUsuario(Usuario usuario) {
        adminService.cadastrarUsuario(usuario);
    }

    public Map<String, Long> carregarDashboard() {
        return adminService.gerarMetricasDashboard();
    }

    public RelatorioAtividadeDiariaResponse carregarRelatorioAtividadesDiarias(LocalDate dataReferencia) {
        return adminService.gerarRelatorioAtividadesDiarias(dataReferencia);
    }

    public void cadastrarProfissional(Profissional profissional) {
        adminService.cadastrarProfissional(profissional);
    }

    public List<Profissional> listarProfissionais() {
        return adminService.listarProfissionais();
    }

    public void atualizarProfissional(Profissional profissional) {
        adminService.atualizarProfissional(profissional);
    }

    public void inativarProfissional(Long id) {
        adminService.inativarProfissional(id);
    }

    public void cadastrarServico(Servico servico) {
        adminService.cadastrarServico(servico);
    }

    public List<Servico> listarServicos() {
        return adminService.listarServicos();
    }

    public void atualizarServico(Servico servico) {
        adminService.atualizarServico(servico);
    }

    public void inativarServico(Long id) {
        adminService.inativarServico(id);
    }

    public void cadastrarBloqueio(HorarioBloqueado bloqueio) {
        adminService.cadastrarBloqueio(bloqueio);
    }

    public List<HorarioBloqueado> listarBloqueios() {
        return adminService.listarBloqueios();
    }

    public void removerBloqueio(Long id) {
        adminService.removerBloqueio(id);
    }
}
