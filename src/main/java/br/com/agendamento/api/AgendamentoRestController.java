package br.com.agendamento.api;

import br.com.agendamento.api.dto.StatusAgendamentoRequest;
import br.com.agendamento.controller.AgendamentoController;
import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.StatusAgendamento;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoRestController {

    private final AgendamentoController agendamentoController;

    public AgendamentoRestController(AgendamentoController agendamentoController) {
        this.agendamentoController = agendamentoController;
    }

    @GetMapping
    public List<Agendamento> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) Long idProfissional,
            @RequestParam(required = false) StatusAgendamento status) {
        return agendamentoController.consultarAgendamentos(data, idProfissional, status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void criar(@RequestBody Agendamento agendamento) {
        agendamentoController.solicitarAgendamento(agendamento);
    }

    @PatchMapping("/{id}/status")
    public void atualizarStatus(
            @PathVariable Long id, @RequestBody StatusAgendamentoRequest body) {
        if (body.getStatus() == null) {
            throw new IllegalArgumentException("Selecione a situacao do compromisso.");
        }
        agendamentoController.atualizarStatus(id, body.getStatus());
    }
}
