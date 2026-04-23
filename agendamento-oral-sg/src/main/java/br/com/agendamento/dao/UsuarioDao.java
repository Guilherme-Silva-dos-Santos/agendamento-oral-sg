package br.com.agendamento.dao;

import br.com.agendamento.connection.ConnectionFactory;
import br.com.agendamento.model.TipoUsuario;
import br.com.agendamento.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDao {

    public Usuario autenticar(String email, String senha) {
        String sql = "SELECT id, nome, email, senha, tipo FROM usuarios WHERE email = ? AND senha = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, senha);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                Usuario usuario = new Usuario();
                usuario.setId(resultSet.getLong("id"));
                usuario.setNome(resultSet.getString("nome"));
                usuario.setEmail(resultSet.getString("email"));
                usuario.setSenha(resultSet.getString("senha"));
                usuario.setTipo(TipoUsuario.valueOf(resultSet.getString("tipo").toUpperCase()));
                return usuario;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar usuario.", e);
        }
    }
}
