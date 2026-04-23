package br.com.agendamento.view;

import br.com.agendamento.controller.AgendamentoController;
import br.com.agendamento.controller.AdminController;
import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.HorarioBloqueado;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.Servico;
import br.com.agendamento.model.StatusAgendamento;
import br.com.agendamento.model.StatusRegistro;
import br.com.agendamento.model.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleView {

    private final AgendamentoController agendamentoController;
    private final AdminController adminController;
    private final Scanner scanner;

    public ConsoleView(AgendamentoController agendamentoController, AdminController adminController) {
        this.agendamentoController = agendamentoController;
        this.adminController = adminController;
        this.scanner = new Scanner(System.in);
    }

    public void executarDemo() {
        boolean executando = true;
        while (executando) {
            System.out.println();
            System.out.println("=== Sistema de Agendamento ===");
            System.out.println("1 - Novo agendamento (cliente)");
            System.out.println("2 - Area administrativa");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opcao: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> novoAgendamento();
                case "2" -> areaAdministrativa();
                case "0" -> {
                    executando = false;
                    System.out.println("Encerrando sistema.");
                }
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void novoAgendamento() {
        System.out.println("=== Novo Agendamento ===");
        Agendamento agendamento = new Agendamento();

        try {
            // Leitura guiada com validacao de tipos para evitar quebra do fluxo.
            System.out.print("Nome do cliente: ");
            agendamento.setClienteNome(scanner.nextLine());
            System.out.print("Email do cliente: ");
            agendamento.setClienteEmail(scanner.nextLine());
            System.out.print("Telefone do cliente: ");
            agendamento.setClienteTelefone(scanner.nextLine());
            agendamento.setIdProfissional(lerLongObrigatorio("ID do profissional: "));
            agendamento.setIdServico(lerLongObrigatorio("ID do servico: "));
            agendamento.setDataAgendamento(lerDataObrigatoria("Data (AAAA-MM-DD): "));
            System.out.print("Horario (HH:MM): ");
            agendamento.setHorario(parseHorario(scanner.nextLine()));
            System.out.print("Observacoes: ");
            agendamento.setObservacoes(scanner.nextLine());
        } catch (IllegalArgumentException e) {
            System.out.println("Entrada invalida: " + e.getMessage());
            return;
        }

        try {
            agendamentoController.solicitarAgendamento(agendamento);
            System.out.println("Agendamento registrado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao registrar agendamento: " + e.getMessage());
        }
    }

    private void areaAdministrativa() {
        System.out.println("=== Login Admin ===");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        try {
            Usuario usuario = adminController.login(email, senha);
            System.out.println("Bem-vindo, " + usuario.getNome() + ".");
            menuAdmin();
        } catch (RuntimeException e) {
            System.out.println("Falha no login: " + e.getMessage());
        }
    }

    private void menuAdmin() {
        boolean logado = true;
        while (logado) {
            System.out.println();
            System.out.println("=== Menu Administrativo ===");
            System.out.println("1 - Dashboard");
            System.out.println("2 - Listar agendamentos (com filtros)");
            System.out.println("3 - Atualizar status de agendamento");
            System.out.println("4 - Gerenciar profissionais");
            System.out.println("5 - Gerenciar servicos");
            System.out.println("6 - Gerenciar horarios bloqueados");
            System.out.println("0 - Logout");
            System.out.print("Escolha uma opcao: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> mostrarDashboard();
                case "2" -> listarAgendamentosComFiltro();
                case "3" -> atualizarStatusAgendamento();
                case "4" -> menuProfissionais();
                case "5" -> menuServicos();
                case "6" -> menuBloqueios();
                case "0" -> {
                    logado = false;
                    System.out.println("Logout realizado.");
                }
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void mostrarDashboard() {
        Map<String, Long> metricas = adminController.carregarDashboard();
        System.out.println("=== Dashboard ===");
        System.out.println("Total de agendamentos: " + metricas.getOrDefault("totalAgendamentos", 0L));
        System.out.println("Agendamentos do dia: " + metricas.getOrDefault("agendamentosDoDia", 0L));
    }

    private void listarAgendamentosComFiltro() {
        // Todos os filtros sao opcionais para permitir busca ampla ou pontual.
        LocalDate data = null;
        Long idProfissional = null;
        StatusAgendamento status = null;

        System.out.print("Filtrar por data (AAAA-MM-DD) ou Enter para ignorar: ");
        String dataTexto = scanner.nextLine();
        if (!dataTexto.isBlank()) {
            try {
                data = LocalDate.parse(dataTexto);
            } catch (DateTimeParseException e) {
                System.out.println("Data invalida.");
                return;
            }
        }

        System.out.print("Filtrar por ID profissional ou Enter para ignorar: ");
        String profissionalTexto = scanner.nextLine();
        if (!profissionalTexto.isBlank()) {
            try {
                idProfissional = Long.parseLong(profissionalTexto);
            } catch (NumberFormatException e) {
                System.out.println("ID profissional invalido.");
                return;
            }
        }

        System.out.print("Filtrar por status (pendente, confirmado, cancelado, concluido) ou Enter: ");
        String statusTexto = scanner.nextLine();
        if (!statusTexto.isBlank()) {
            try {
                status = StatusAgendamento.valueOf(statusTexto.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Status invalido.");
                return;
            }
        }

        List<Agendamento> agendamentos = agendamentoController.consultarAgendamentos(data, idProfissional, status);
        if (agendamentos.isEmpty()) {
            System.out.println("Nenhum agendamento encontrado.");
            return;
        }

        System.out.println("=== Agendamentos ===");
        for (Agendamento agendamento : agendamentos) {
            System.out.println(
                    "ID: " + agendamento.getId()
                            + " | Cliente: " + agendamento.getClienteNome()
                            + " | Profissional: " + agendamento.getIdProfissional()
                            + " | Servico: " + agendamento.getIdServico()
                            + " | Data: " + agendamento.getDataAgendamento()
                            + " | Horario: " + agendamento.getHorario()
                            + " | Status: " + agendamento.getStatus().name().toLowerCase()
            );
        }
    }

    private void atualizarStatusAgendamento() {
        try {
            System.out.print("ID do agendamento: ");
            Long idAgendamento = Long.parseLong(scanner.nextLine());
            System.out.print("Novo status (confirmado, cancelado, concluido): ");
            String statusTexto = scanner.nextLine().trim().toUpperCase();
            StatusAgendamento novoStatus = StatusAgendamento.valueOf(statusTexto);
            agendamentoController.atualizarStatus(idAgendamento, novoStatus);
            System.out.println("Status atualizado com sucesso.");
        } catch (NumberFormatException e) {
            System.out.println("ID invalido.");
        } catch (IllegalArgumentException e) {
            System.out.println("Status invalido.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao atualizar status: " + e.getMessage());
        }
    }

    private void menuProfissionais() {
        boolean executando = true;
        while (executando) {
            System.out.println();
            System.out.println("=== Profissionais ===");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Atualizar");
            System.out.println("4 - Inativar");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opcao: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> cadastrarProfissional();
                case "2" -> listarProfissionais();
                case "3" -> atualizarProfissional();
                case "4" -> inativarProfissional();
                case "0" -> executando = false;
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void menuServicos() {
        boolean executando = true;
        while (executando) {
            System.out.println();
            System.out.println("=== Servicos ===");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Atualizar");
            System.out.println("4 - Inativar");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opcao: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> cadastrarServico();
                case "2" -> listarServicos();
                case "3" -> atualizarServico();
                case "4" -> inativarServico();
                case "0" -> executando = false;
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void cadastrarProfissional() {
        try {
            Profissional profissional = new Profissional();
            System.out.print("Nome: ");
            profissional.setNome(scanner.nextLine());
            System.out.print("Especialidade: ");
            profissional.setEspecialidade(scanner.nextLine());
            adminController.cadastrarProfissional(profissional);
            System.out.println("Profissional cadastrado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao cadastrar profissional: " + e.getMessage());
        }
    }

    private void listarProfissionais() {
        List<Profissional> profissionais = adminController.listarProfissionais();
        if (profissionais.isEmpty()) {
            System.out.println("Nenhum profissional cadastrado.");
            return;
        }
        System.out.println("=== Lista de Profissionais ===");
        for (Profissional profissional : profissionais) {
            System.out.println(
                    "ID: " + profissional.getId()
                            + " | Nome: " + profissional.getNome()
                            + " | Especialidade: " + profissional.getEspecialidade()
                            + " | Status: " + profissional.getStatus().name().toLowerCase()
            );
        }
    }

    private void atualizarProfissional() {
        try {
            Profissional profissional = new Profissional();
            profissional.setId(lerLongObrigatorio("ID do profissional: "));
            System.out.print("Novo nome: ");
            profissional.setNome(scanner.nextLine());
            System.out.print("Nova especialidade: ");
            profissional.setEspecialidade(scanner.nextLine());
            profissional.setStatus(lerStatusRegistro("Status (ativo/inativo): "));
            adminController.atualizarProfissional(profissional);
            System.out.println("Profissional atualizado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao atualizar profissional: " + e.getMessage());
        }
    }

    private void inativarProfissional() {
        try {
            Long id = lerLongObrigatorio("ID do profissional: ");
            adminController.inativarProfissional(id);
            System.out.println("Profissional inativado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao inativar profissional: " + e.getMessage());
        }
    }

    private void cadastrarServico() {
        try {
            Servico servico = new Servico();
            System.out.print("Nome do servico: ");
            servico.setNomeServico(scanner.nextLine());
            servico.setDuracao(lerInteiroObrigatorio("Duracao em minutos: "));
            servico.setValor(lerValorMonetario("Valor (ex.: 120.00): "));
            adminController.cadastrarServico(servico);
            System.out.println("Servico cadastrado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao cadastrar servico: " + e.getMessage());
        }
    }

    private void listarServicos() {
        List<Servico> servicos = adminController.listarServicos();
        if (servicos.isEmpty()) {
            System.out.println("Nenhum servico cadastrado.");
            return;
        }
        System.out.println("=== Lista de Servicos ===");
        for (Servico servico : servicos) {
            System.out.println(
                    "ID: " + servico.getId()
                            + " | Nome: " + servico.getNomeServico()
                            + " | Duracao: " + servico.getDuracao() + " min"
                            + " | Valor: " + servico.getValor()
                            + " | Status: " + servico.getStatus().name().toLowerCase()
            );
        }
    }

    private void atualizarServico() {
        try {
            Servico servico = new Servico();
            servico.setId(lerLongObrigatorio("ID do servico: "));
            System.out.print("Novo nome do servico: ");
            servico.setNomeServico(scanner.nextLine());
            servico.setDuracao(lerInteiroObrigatorio("Nova duracao em minutos: "));
            servico.setValor(lerValorMonetario("Novo valor (ex.: 120.00): "));
            servico.setStatus(lerStatusRegistro("Status (ativo/inativo): "));
            adminController.atualizarServico(servico);
            System.out.println("Servico atualizado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao atualizar servico: " + e.getMessage());
        }
    }

    private void inativarServico() {
        try {
            Long id = lerLongObrigatorio("ID do servico: ");
            adminController.inativarServico(id);
            System.out.println("Servico inativado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao inativar servico: " + e.getMessage());
        }
    }

    private void menuBloqueios() {
        boolean executando = true;
        while (executando) {
            System.out.println();
            System.out.println("=== Horarios Bloqueados ===");
            System.out.println("1 - Cadastrar bloqueio");
            System.out.println("2 - Listar bloqueios");
            System.out.println("3 - Remover bloqueio");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opcao: ");
            String opcao = scanner.nextLine();

            switch (opcao) {
                case "1" -> cadastrarBloqueio();
                case "2" -> listarBloqueios();
                case "3" -> removerBloqueio();
                case "0" -> executando = false;
                default -> System.out.println("Opcao invalida.");
            }
        }
    }

    private void cadastrarBloqueio() {
        try {
            HorarioBloqueado bloqueio = new HorarioBloqueado();
            bloqueio.setIdProfissional(lerLongObrigatorio("ID do profissional: "));
            bloqueio.setData(lerDataObrigatoria("Data do bloqueio (AAAA-MM-DD): "));
            System.out.print("Horario (HH:MM): ");
            bloqueio.setHorario(parseHorario(scanner.nextLine()));
            System.out.print("Motivo: ");
            bloqueio.setMotivo(scanner.nextLine());
            adminController.cadastrarBloqueio(bloqueio);
            System.out.println("Bloqueio cadastrado com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao cadastrar bloqueio: " + e.getMessage());
        }
    }

    private void listarBloqueios() {
        List<HorarioBloqueado> bloqueios = adminController.listarBloqueios();
        if (bloqueios.isEmpty()) {
            System.out.println("Nenhum bloqueio cadastrado.");
            return;
        }
        System.out.println("=== Lista de Bloqueios ===");
        for (HorarioBloqueado bloqueio : bloqueios) {
            System.out.println(
                    "ID: " + bloqueio.getId()
                            + " | Profissional: " + bloqueio.getIdProfissional()
                            + " | Data: " + bloqueio.getData()
                            + " | Horario: " + bloqueio.getHorario()
                            + " | Motivo: " + bloqueio.getMotivo()
            );
        }
    }

    private void removerBloqueio() {
        try {
            Long id = lerLongObrigatorio("ID do bloqueio: ");
            adminController.removerBloqueio(id);
            System.out.println("Bloqueio removido com sucesso.");
        } catch (RuntimeException e) {
            System.out.println("Falha ao remover bloqueio: " + e.getMessage());
        }
    }

    private LocalTime parseHorario(String horarioEntrada) {
        try {
            // Aceita "18" e converte para 18:00:00 para facilitar uso no console.
            if (horarioEntrada != null && horarioEntrada.matches("^\\d{1,2}$")) {
                return LocalTime.parse(String.format("%02d:00:00", Integer.parseInt(horarioEntrada)));
            }
            if (horarioEntrada != null && horarioEntrada.matches("^\\d{1,2}:\\d{2}$")) {
                return LocalTime.parse(horarioEntrada + ":00");
            }
            return LocalTime.parse(horarioEntrada);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Horario invalido. Use HH:MM.");
        }
    }

    private Long lerLongObrigatorio(String rotulo) {
        System.out.print(rotulo);
        String valor = scanner.nextLine();
        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(rotulo.replace(":", "") + " deve ser numerico.");
        }
    }

    private LocalDate lerDataObrigatoria(String rotulo) {
        System.out.print(rotulo);
        String valor = scanner.nextLine();
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data invalida. Use AAAA-MM-DD.");
        }
    }

    private Integer lerInteiroObrigatorio(String rotulo) {
        System.out.print(rotulo);
        String valor = scanner.nextLine();
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(rotulo.replace(":", "") + " deve ser numerico.");
        }
    }

    private BigDecimal lerValorMonetario(String rotulo) {
        System.out.print(rotulo);
        String valor = scanner.nextLine().replace(",", ".");
        try {
            return new BigDecimal(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor monetario invalido.");
        }
    }

    private StatusRegistro lerStatusRegistro(String rotulo) {
        System.out.print(rotulo);
        String status = scanner.nextLine().trim().toUpperCase();
        try {
            return StatusRegistro.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status invalido. Use ativo ou inativo.");
        }
    }
}
