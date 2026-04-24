package br.com.agendamento;

import br.com.agendamento.controller.AgendamentoController;
import br.com.agendamento.controller.AdminController;
import br.com.agendamento.dao.AgendamentoDao;
import br.com.agendamento.dao.HorarioBloqueadoDao;
import br.com.agendamento.dao.ProfissionalDao;
import br.com.agendamento.dao.ServicoDao;
import br.com.agendamento.dao.UsuarioDao;
import br.com.agendamento.service.AgendamentoService;
import br.com.agendamento.service.AdminService;
import br.com.agendamento.view.ConsoleView;

public class App {

    public static void main(String[] args) {
        AgendamentoDao agendamentoDao = new AgendamentoDao();
        HorarioBloqueadoDao horarioBloqueadoDao = new HorarioBloqueadoDao();
        ServicoDao servicoDao = new ServicoDao();
        ProfissionalDao profissionalDao = new ProfissionalDao();
        UsuarioDao usuarioDao = new UsuarioDao();
        AgendamentoService agendamentoService = new AgendamentoService(agendamentoDao, horarioBloqueadoDao, servicoDao);
        AdminService adminService = new AdminService(
                usuarioDao, agendamentoDao, profissionalDao, servicoDao, horarioBloqueadoDao);
        AgendamentoController agendamentoController = new AgendamentoController(agendamentoService);
        AdminController adminController = new AdminController(adminService);

        ConsoleView consoleView = new ConsoleView(agendamentoController, adminController);
        consoleView.executarDemo();
    }
}
