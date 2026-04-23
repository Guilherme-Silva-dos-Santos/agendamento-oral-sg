package br.com.agendamento.model;

public class Profissional {
    private Long id;
    private String nome;
    private String especialidade;
    private StatusRegistro status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public StatusRegistro getStatus() {
        return status;
    }

    public void setStatus(StatusRegistro status) {
        this.status = status;
    }
}
