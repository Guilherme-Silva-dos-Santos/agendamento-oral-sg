package br.com.agendamento.api.dto;

import br.com.agendamento.model.StatusAgendamento;

public class StatusAgendamentoRequest {

    private StatusAgendamento status;

    public StatusAgendamento getStatus() {
        return status;
    }

    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }
}
