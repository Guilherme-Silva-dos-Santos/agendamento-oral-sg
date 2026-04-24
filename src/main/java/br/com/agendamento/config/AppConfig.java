package br.com.agendamento.config;

import br.com.agendamento.controller.AdminController;
import br.com.agendamento.controller.AgendamentoController;
import br.com.agendamento.dao.AgendamentoDao;
import br.com.agendamento.dao.HorarioBloqueadoDao;
import br.com.agendamento.dao.ProfissionalDao;
import br.com.agendamento.dao.ServicoDao;
import br.com.agendamento.dao.UsuarioDao;
import br.com.agendamento.service.AdminService;
import br.com.agendamento.service.AgendamentoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public AgendamentoDao agendamentoDao() {
        return new AgendamentoDao();
    }

    @Bean
    public HorarioBloqueadoDao horarioBloqueadoDao() {
        return new HorarioBloqueadoDao();
    }

    @Bean
    public ProfissionalDao profissionalDao() {
        return new ProfissionalDao();
    }

    @Bean
    public ServicoDao servicoDao() {
        return new ServicoDao();
    }

    @Bean
    public UsuarioDao usuarioDao() {
        return new UsuarioDao();
    }

    @Bean
    public AgendamentoService agendamentoService(
            AgendamentoDao agendamentoDao,
            HorarioBloqueadoDao horarioBloqueadoDao,
            ServicoDao servicoDao) {
        return new AgendamentoService(agendamentoDao, horarioBloqueadoDao, servicoDao);
    }

    @Bean
    public AdminService adminService(
            UsuarioDao usuarioDao,
            AgendamentoDao agendamentoDao,
            ProfissionalDao profissionalDao,
            ServicoDao servicoDao,
            HorarioBloqueadoDao horarioBloqueadoDao) {
        return new AdminService(
                usuarioDao, agendamentoDao, profissionalDao, servicoDao, horarioBloqueadoDao);
    }

    @Bean
    public AgendamentoController agendamentoController(AgendamentoService agendamentoService) {
        return new AgendamentoController(agendamentoService);
    }

    @Bean
    public AdminController adminController(AdminService adminService) {
        return new AdminController(adminService);
    }
}
