package br.com.agendamento.dao;

import br.com.agendamento.connection.ConnectionFactory;
import br.com.agendamento.model.Servico;
import br.com.agendamento.model.StatusRegistro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicoDao {

    public void salvar(Servico servico) {
        String sql = "INSERT INTO servicos (nome_servico, duracao, valor, status) VALUES (?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, servico.getNomeServico());
            statement.setInt(2, servico.getDuracao());
            statement.setBigDecimal(3, servico.getValor());
            statement.setString(4, servico.getStatus().name().toLowerCase());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar servico.", e);
        }
    }

    public Servico buscarPorId(Long id) {
        String sql = "SELECT id, nome_servico, duracao, valor, status FROM servicos WHERE id = ?";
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
            throw new RuntimeException("Erro ao buscar servico.", e);
        }
    }

    public List<Servico> listarAtivos() {
        String sql = "SELECT id, nome_servico, duracao, valor, status FROM servicos WHERE status = 'ativo'";
        return listarPorSql(sql);
    }

    public List<Servico> listarTodos() {
        String sql = "SELECT id, nome_servico, duracao, valor, status FROM servicos ORDER BY id";
        return listarPorSql(sql);
    }

    public void atualizar(Servico servico) {
        String sql = "UPDATE servicos SET nome_servico = ?, duracao = ?, valor = ?, status = ? WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, servico.getNomeServico());
            statement.setInt(2, servico.getDuracao());
            statement.setBigDecimal(3, servico.getValor());
            statement.setString(4, servico.getStatus().name().toLowerCase());
            statement.setLong(5, servico.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar servico.", e);
        }
    }

    public void inativar(Long id) {
        String sql = "UPDATE servicos SET status = 'inativo' WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inativar servico.", e);
        }
    }

    private List<Servico> listarPorSql(String sql) {
        List<Servico> servicos = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                servicos.add(mapear(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar servicos.", e);
        }
        return servicos;
    }

    private Servico mapear(ResultSet resultSet) throws SQLException {
        Servico servico = new Servico();
        servico.setId(resultSet.getLong("id"));
        servico.setNomeServico(resultSet.getString("nome_servico"));
        servico.setDuracao(resultSet.getInt("duracao"));
        servico.setValor(resultSet.getBigDecimal("valor"));
        servico.setStatus(StatusRegistro.valueOf(resultSet.getString("status").toUpperCase()));
        return servico;
    }
}
