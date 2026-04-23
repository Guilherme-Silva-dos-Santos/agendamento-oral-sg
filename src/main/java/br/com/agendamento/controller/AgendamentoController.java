package br.com.agendamento.controller;

import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.StatusAgendamento;
import br.com.agendamento.service.AgendamentoService;
import java.time.LocalDate;
import java.util.List;

public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    public void solicitarAgendamento(Agendamento agendamento) {
        agendamentoService.criarAgendamento(agendamento);
    }

    public List<Agendamento> consultarAgendamentos(LocalDate data, Long idProfissional, StatusAgendamento status) {
        return agendamentoService.listarAgendamentos(data, idProfissional, status);
    }

    public void atualizarStatus(Long idAgendamento, StatusAgendamento novoStatus) {
        agendamentoService.atualizarStatusAgendamento(idAgendamento, novoStatus);
    }
}
