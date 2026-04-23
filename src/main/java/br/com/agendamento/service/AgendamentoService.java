package br.com.agendamento.service;

import br.com.agendamento.dao.AgendamentoDao;
import br.com.agendamento.dao.HorarioBloqueadoDao;
import br.com.agendamento.dao.ServicoDao;
import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.Servico;
import br.com.agendamento.model.StatusAgendamento;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.regex.Pattern;

public class AgendamentoService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.%-]+@[\\w.-]+\\.[A-Za-z]{2,6}$");
    private final AgendamentoDao agendamentoDao;
    private final HorarioBloqueadoDao horarioBloqueadoDao;
    private final ServicoDao servicoDao;

    public AgendamentoService(AgendamentoDao agendamentoDao, HorarioBloqueadoDao horarioBloqueadoDao, ServicoDao servicoDao) {
        this.agendamentoDao = agendamentoDao;
        this.horarioBloqueadoDao = horarioBloqueadoDao;
        this.servicoDao = servicoDao;
    }

    public void criarAgendamento(Agendamento agendamento) {
        // A criacao sempre comeca em PENDENTE; confirmacao ocorre no fluxo administrativo.
        validarDadosCliente(agendamento);
        validarDisponibilidade(agendamento.getIdProfissional(), agendamento.getDataAgendamento(), agendamento.getHorario());
        agendamento.setStatus(StatusAgendamento.PENDENTE);
        agendamentoDao.salvar(agendamento);
    }

    public void validarDisponibilidade(Long idProfissional, LocalDate data, LocalTime horario) {
        // Ordem intencional: primeiro conflito existente, depois bloqueio administrativo.
        if (agendamentoDao.existeConflito(idProfissional, data, horario)) {
            throw new IllegalArgumentException("Horario ja ocupado para este profissional.");
        }
        if (verificarHorarioBloqueado(idProfissional, data, horario)) {
            throw new IllegalArgumentException("Horario bloqueado para este profissional.");
        }
    }

    public boolean verificarHorarioBloqueado(Long idProfissional, LocalDate data, LocalTime horario) {
        return horarioBloqueadoDao.existeBloqueio(idProfissional, data, horario);
    }

    public int calcularDuracaoServico(Long idServico) {
        Servico servico = servicoDao.buscarPorId(idServico);
        if (servico == null) {
            throw new IllegalArgumentException("Servico nao encontrado.");
        }
        return servico.getDuracao();
    }

    public void validarDadosCliente(Agendamento agendamento) {
        if (agendamento.getClienteNome() == null || agendamento.getClienteNome().isBlank()) {
            throw new IllegalArgumentException("Nome do cliente obrigatorio.");
        }
        if (agendamento.getClienteTelefone() == null || agendamento.getClienteTelefone().isBlank()) {
            throw new IllegalArgumentException("Telefone do cliente obrigatorio.");
        }
        if (agendamento.getClienteEmail() == null || !EMAIL_PATTERN.matcher(agendamento.getClienteEmail()).matches()) {
            throw new IllegalArgumentException("Email do cliente invalido.");
        }
        if (agendamento.getDataAgendamento() == null || agendamento.getHorario() == null) {
            throw new IllegalArgumentException("Data e horario sao obrigatorios.");
        }
    }

    public void atualizarStatusAgendamento(Long idAgendamento, StatusAgendamento novoStatus) {
        agendamentoDao.atualizarStatus(idAgendamento, novoStatus);
    }

    public List<Agendamento> listarAgendamentos(LocalDate data, Long idProfissional, StatusAgendamento status) {
        return agendamentoDao.listarPorFiltro(data, idProfissional, status);
    }
}
