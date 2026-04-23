package br.com.agendamento.dao;

import br.com.agendamento.connection.ConnectionFactory;
import br.com.agendamento.model.Profissional;
import br.com.agendamento.model.StatusRegistro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProfissionalDao {

    public void salvar(Profissional profissional) {
        String sql = "INSERT INTO profissionais (nome, especialidade, status) VALUES (?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, profissional.getNome());
            statement.setString(2, profissional.getEspecialidade());
            statement.setString(3, profissional.getStatus().name().toLowerCase());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar profissional.", e);
        }
    }

    public List<Profissional> listarAtivos() {
        String sql = "SELECT id, nome, especialidade, status FROM profissionais WHERE status = 'ativo'";
        return listarPorSql(sql);
    }

    public List<Profissional> listarTodos() {
        String sql = "SELECT id, nome, especialidade, status FROM profissionais ORDER BY id";
        return listarPorSql(sql);
    }

    public Profissional buscarPorId(Long id) {
        String sql = "SELECT id, nome, especialidade, status FROM profissionais WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapear(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar profissional.", e);
        }
    }

    public void atualizar(Profissional profissional) {
        String sql = "UPDATE profissionais SET nome = ?, especialidade = ?, status = ? WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, profissional.getNome());
            statement.setString(2, profissional.getEspecialidade());
            statement.setString(3, profissional.getStatus().name().toLowerCase());
            statement.setLong(4, profissional.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar profissional.", e);
        }
    }

    public void inativar(Long id) {
        String sql = "UPDATE profissionais SET status = 'inativo' WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inativar profissional.", e);
        }
    }

    private List<Profissional> listarPorSql(String sql) {
        List<Profissional> profissionais = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                profissionais.add(mapear(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar profissionais.", e);
        }
        return profissionais;
    }

    private Profissional mapear(ResultSet resultSet) throws SQLException {
        Profissional profissional = new Profissional();
        profissional.setId(resultSet.getLong("id"));
        profissional.setNome(resultSet.getString("nome"));
        profissional.setEspecialidade(resultSet.getString("especialidade"));
        profissional.setStatus(StatusRegistro.valueOf(resultSet.getString("status").toUpperCase()));
        return profissional;
    }
}
