package br.com.agendamento.dao;

import br.com.agendamento.connection.ConnectionFactory;
import br.com.agendamento.model.HorarioBloqueado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class HorarioBloqueadoDao {

    public void salvar(HorarioBloqueado horarioBloqueado) {
        String sql = "INSERT INTO horarios_bloqueados (id_profissional, data, horario, motivo) VALUES (?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, horarioBloqueado.getIdProfissional());
            statement.setDate(2, java.sql.Date.valueOf(horarioBloqueado.getData()));
            statement.setTime(3, Time.valueOf(horarioBloqueado.getHorario()));
            statement.setString(4, horarioBloqueado.getMotivo());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar bloqueio de horario.", e);
        }
    }

    public boolean existeBloqueio(Long idProfissional, java.time.LocalDate data, java.time.LocalTime horario) {
        String sql = "SELECT 1 FROM horarios_bloqueados WHERE id_profissional = ? AND data = ? AND horario = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idProfissional);
            statement.setDate(2, java.sql.Date.valueOf(data));
            statement.setTime(3, Time.valueOf(horario));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar bloqueio de horario.", e);
        }
    }

    public List<HorarioBloqueado> listarPorProfissional(Long idProfissional) {
        String sql = "SELECT id, id_profissional, data, horario, motivo FROM horarios_bloqueados WHERE id_profissional = ?";
        List<HorarioBloqueado> bloqueios = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idProfissional);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    HorarioBloqueado bloqueio = new HorarioBloqueado();
                    bloqueio.setId(resultSet.getLong("id"));
                    bloqueio.setIdProfissional(resultSet.getLong("id_profissional"));
                    bloqueio.setData(resultSet.getDate("data").toLocalDate());
                    bloqueio.setHorario(resultSet.getTime("horario").toLocalTime());
                    bloqueio.setMotivo(resultSet.getString("motivo"));
                    bloqueios.add(bloqueio);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar bloqueios.", e);
        }
        return bloqueios;
    }

    public List<HorarioBloqueado> listarTodos() {
        String sql = "SELECT id, id_profissional, data, horario, motivo FROM horarios_bloqueados ORDER BY data, horario";
        List<HorarioBloqueado> bloqueios = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                HorarioBloqueado bloqueio = new HorarioBloqueado();
                bloqueio.setId(resultSet.getLong("id"));
                bloqueio.setIdProfissional(resultSet.getLong("id_profissional"));
                bloqueio.setData(resultSet.getDate("data").toLocalDate());
                bloqueio.setHorario(resultSet.getTime("horario").toLocalTime());
                bloqueio.setMotivo(resultSet.getString("motivo"));
                bloqueios.add(bloqueio);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar bloqueios.", e);
        }
        return bloqueios;
    }

    public void remover(Long idBloqueio) {
        String sql = "DELETE FROM horarios_bloqueados WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, idBloqueio);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover bloqueio.", e);
        }
    }
}
