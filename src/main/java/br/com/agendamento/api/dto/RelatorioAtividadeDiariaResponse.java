package br.com.agendamento.api.dto;

import br.com.agendamento.model.Agendamento;
import java.time.LocalDate;
import java.util.List;

public class RelatorioAtividadeDiariaResponse {

    private LocalDate data;
    private long totalConsultasDoDia;
    private List<Agendamento> consultasDoDia;
    private List<String> emailsAltaCredencial;

    public RelatorioAtividadeDiariaResponse(
            LocalDate data,
            long totalConsultasDoDia,
            List<Agendamento> consultasDoDia,
            List<String> emailsAltaCredencial) {
        this.data = data;
        this.totalConsultasDoDia = totalConsultasDoDia;
        this.consultasDoDia = consultasDoDia;
        this.emailsAltaCredencial = emailsAltaCredencial;
    }

    public LocalDate getData() {
        return data;
    }

    public long getTotalConsultasDoDia() {
        return totalConsultasDoDia;
    }

    public List<Agendamento> getConsultasDoDia() {
        return consultasDoDia;
    }

    public List<String> getEmailsAltaCredencial() {
        return emailsAltaCredencial;
    }
}
