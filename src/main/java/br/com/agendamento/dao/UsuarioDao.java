package br.com.agendamento.dao;

import br.com.agendamento.connection.ConnectionFactory;
import br.com.agendamento.model.TipoUsuario;
import br.com.agendamento.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
                usuario.setTipo(mapearTipo(resultSet.getString("tipo")));
                return usuario;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao autenticar usuario.", e);
        }
    }

    public List<Usuario> listarTodos() {
        String sql = "SELECT id, nome, email, senha, tipo FROM usuarios ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(resultSet.getLong("id"));
                    usuario.setNome(resultSet.getString("nome"));
                    usuario.setEmail(resultSet.getString("email"));
                    usuario.setSenha(resultSet.getString("senha"));
                    usuario.setTipo(mapearTipo(resultSet.getString("tipo")));
                    usuarios.add(usuario);
                }
            }
            return usuarios;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuarios.", e);
        }
    }

    public void salvar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, email, senha, tipo) VALUES (?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usuario.getNome());
            statement.setString(2, usuario.getEmail());
            statement.setString(3, usuario.getSenha());
            statement.setString(4, usuario.getTipo().name().toLowerCase());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuario.", e);
        }
    }

    public boolean existePorEmail(String email) {
        String sql = "SELECT 1 FROM usuarios WHERE email = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar email de usuario.", e);
        }
    }

    private static TipoUsuario mapearTipo(String tipoBanco) {
        if (tipoBanco == null) {
            throw new IllegalArgumentException("Tipo de usuario nao informado.");
        }
        String tipo = tipoBanco.trim().toUpperCase();
        if ("ADMIN".equals(tipo)) {
            return TipoUsuario.CEO;
        }
        if ("USER".equals(tipo)) {
            return TipoUsuario.ATENDENTE;
        }
        return TipoUsuario.valueOf(tipo);
    }
}
