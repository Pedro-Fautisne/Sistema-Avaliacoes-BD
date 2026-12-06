package br.uel.backendjava.dao;

import br.uel.backendjava.factory.ConnectionFactory;
import br.uel.backendjava.model.RegraNegocioException;
import br.uel.backendjava.model.Usuario;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioDAO {

    private final ConnectionFactory connectionFactory;

    public UsuarioDAO(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT email, nome, idade, genero FROM usuario ORDER BY nome ASC";
        List<Usuario> lista = new ArrayList<>();

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Optional<Usuario> buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT email, nome, idade, genero FROM usuario WHERE LOWER(email) = LOWER(?)";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Usuario inserir(Usuario usuario) throws SQLException {
        validarCampos(usuario);
        String sql = "INSERT INTO usuario (email, nome, idade, genero) VALUES (?, ?, ?, ?)";

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getEmail().trim().toLowerCase());
            ps.setString(2, usuario.getNome().trim());
            ps.setInt(3, usuario.getIdade());
            ps.setString(4, usuario.getGenero().trim());
            ps.executeUpdate();
            usuario.setEmail(usuario.getEmail().trim().toLowerCase());
            usuario.setNome(usuario.getNome().trim());
            return usuario;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
            }
            if ("23514".equals(e.getSQLState())) {
                throw new RegraNegocioException("Dados inválidos para usuário (verifique e-mail, idade entre 12 e 100 e gênero).");
            }
            throw e;
        }
    }

    private void validarCampos(Usuario usuario) {
        if (usuario == null || usuario.getEmail() == null || !usuario.getEmail().contains("@")) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
        if (usuario.getNome() == null || usuario.getNome().trim().isEmpty()) {
            throw new RegraNegocioException("Informe o nome do usuário.");
        }
        if (usuario.getIdade() == null || usuario.getIdade() < 12 || usuario.getIdade() > 100) {
            throw new RegraNegocioException("A idade deve estar entre 12 e 100 anos.");
        }
        if (usuario.getGenero() == null || usuario.getGenero().trim().isEmpty()) {
            throw new RegraNegocioException("Selecione o gênero.");
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getString("email"),
                rs.getString("nome"),
                rs.getInt("idade"),
                rs.getString("genero")
        );
    }
}