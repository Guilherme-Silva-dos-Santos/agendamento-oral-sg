package br.com.agendamento.dao;

import br.com.agendamento.connection.ConnectionFactory;
import br.com.agendamento.model.Agendamento;
import br.com.agendamento.model.StatusAgendamento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoDao {

    public void salvar(Agendamento agendamento) {
        String sql = "INSERT INTO agendamentos (cliente_nome, cliente_email, cliente_telefone, id_profissional, id_servico, data_agendamento, horario, status, observacoes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, agendamento.getClienteNome());
            statement.setString(2, agendamento.getClienteEmail());
            statement.setString(3, agendamento.getClienteTelefone());
            statement.setLong(4, agendamento.getIdProfissional());
            statement.setLong(5, agendamento.getIdServico());
            statement.setDate(6, java.sql.Date.valueOf(agendamento.getDataAgendamento()));
            statement.setTime(7, Time.valueOf(agendamento.getHorario()));
            statement.setString(8, agendamento.getStatus().name().toLowerCase());
            statement.setString(9, agendamento.getObservacoes());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar agendamento.", e);
        }
    }

    public boolean existeConflito(Long idProfissional, java.time.LocalDate data, java.time.LocalTime horario) {
        String sql = "SELECT 1 FROM agendamentos WHERE id_profissional = ? AND data_agendamento = ? AND horario = ? AND status <> 'cancelado'";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idProfissional);
            statement.setDate(2, java.sql.Date.valueOf(data));
            statement.setTime(3, Time.valueOf(horario));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar conflito de horario.", e);
        }
    }

    public List<Agendamento> listarPorFiltro(java.time.LocalDate data, Long idProfissional, StatusAgendamento status) {
        StringBuilder sql = new StringBuilder("SELECT * FROM agendamentos WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (data != null) {
            sql.append(" AND data_agendamento = ?");
            params.add(java.sql.Date.valueOf(data));
        }
        if (idProfissional != null) {
            sql.append(" AND id_profissional = ?");
            params.add(idProfissional);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name().toLowerCase());
        }
        sql.append(" ORDER BY data_agendamento, horario");

        List<Agendamento> agendamentos = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    agendamentos.add(mapear(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar agendamentos.", e);
        }
        return agendamentos;
    }

    public void atualizarStatus(Long idAgendamento, StatusAgendamento novoStatus) {
        String sql = "UPDATE agendamentos SET status = ? WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, novoStatus.name().toLowerCase());
            statement.setLong(2, idAgendamento);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status do agendamento.", e);
        }
    }

    public long contarTotal() {
        return executarContagem("SELECT COUNT(1) FROM agendamentos");
    }

    public long contarDoDia(java.time.LocalDate data) {
        String sql = "SELECT COUNT(1) FROM agendamentos WHERE data_agendamento = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(data));
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao contar agendamentos do dia.", e);
        }
    }

    private long executarContagem(String sql) {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getLong(1);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao realizar contagem.", e);
        }
    }

    private Agendamento mapear(ResultSet resultSet) throws SQLException {
        Agendamento agendamento = new Agendamento();
        agendamento.setId(resultSet.getLong("id"));
        agendamento.setClienteNome(resultSet.getString("cliente_nome"));
        agendamento.setClienteEmail(resultSet.getString("cliente_email"));
        agendamento.setClienteTelefone(resultSet.getString("cliente_telefone"));
        agendamento.setIdProfissional(resultSet.getLong("id_profissional"));
        agendamento.setIdServico(resultSet.getLong("id_servico"));
        agendamento.setDataAgendamento(resultSet.getDate("data_agendamento").toLocalDate());
        agendamento.setHorario(resultSet.getTime("horario").toLocalTime());
        agendamento.setStatus(StatusAgendamento.valueOf(resultSet.getString("status").toUpperCase()));
        agendamento.setObservacoes(resultSet.getString("observacoes"));
        return agendamento;
    }
}
