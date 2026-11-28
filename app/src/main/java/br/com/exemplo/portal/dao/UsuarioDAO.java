package br.com.exemplo.portal.dao;

import br.com.exemplo.portal.infra.BancoDeDados;
import br.com.exemplo.portal.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso às tabelas "usuarios" e "usuario_papel". */
public class UsuarioDAO {

    public List<Usuario> listar() throws SQLException {
        String sql = """
                SELECT u.login, u.nome, u.ativo, u.criado_em,
                       GROUP_CONCAT(up.papel ORDER BY up.papel SEPARATOR ', ') AS papeis
                  FROM usuarios u
                  LEFT JOIN usuario_papel up ON up.login = u.login
                 GROUP BY u.id, u.login, u.nome, u.ativo, u.criado_em
                 ORDER BY u.login
                """;
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Usuario> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Usuario(rs.getString("login"), rs.getString("nome"),
                        rs.getBoolean("ativo"), rs.getString("papeis"), rs.getTimestamp("criado_em")));
            }
            return lista;
        }
    }

    public String nome(String login) throws SQLException {
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement("SELECT nome FROM usuarios WHERE login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : login;
            }
        }
    }

    public boolean existe(String login) throws SQLException {
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM usuarios WHERE login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Cria usuário + papel numa TRANSAÇÃO: ou grava os dois, ou nenhum.
     * Um admin também recebe o papel "usuario" (vê tudo que o comum vê).
     */
    public void criar(String login, String nome, String senhaHash, String papel) throws SQLException {
        try (Connection c = BancoDeDados.conexao()) {
            c.setAutoCommit(false);
            try (PreparedStatement u = c.prepareStatement(
                         "INSERT INTO usuarios (login, nome, senha_hash) VALUES (?, ?, ?)");
                 PreparedStatement p = c.prepareStatement(
                         "INSERT INTO usuario_papel (login, papel) VALUES (?, ?)")) {
                u.setString(1, login);
                u.setString(2, nome);
                u.setString(3, senhaHash);
                u.executeUpdate();

                p.setString(1, login);
                p.setString(2, "usuario");
                p.executeUpdate();
                if ("admin".equals(papel)) {
                    p.setString(2, "admin");
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public void definirAtivo(String login, boolean ativo) throws SQLException {
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement("UPDATE usuarios SET ativo = ? WHERE login = ?")) {
            ps.setBoolean(1, ativo);
            ps.setString(2, login);
            ps.executeUpdate();
        }
    }
}
