package br.com.exemplo.portal.dao;

import br.com.exemplo.portal.infra.BancoDeDados;
import br.com.exemplo.portal.modelo.Acesso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Auditoria: grava e lista eventos de acesso. */
public class AcessoDAO {

    private static final Logger LOG = Logger.getLogger(AcessoDAO.class.getName());

    /**
     * Registrar auditoria nunca deve derrubar a requisição do usuário:
     * se o banco falhar aqui, apenas registramos no log do Tomcat.
     */
    public void registrar(String login, String acao, String detalhe, String ip) {
        String sql = "INSERT INTO log_acessos (login, acao, detalhe, ip) VALUES (?, ?, ?, ?)";
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, acao);
            ps.setString(3, detalhe == null ? null : detalhe.substring(0, Math.min(255, detalhe.length())));
            ps.setString(4, ip);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Falha ao registrar acesso " + acao + " de " + login, e);
        }
    }

    public List<Acesso> ultimos(int quantidade) throws SQLException {
        String sql = "SELECT login, acao, detalhe, ip, quando FROM log_acessos ORDER BY id DESC LIMIT ?";
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            try (ResultSet rs = ps.executeQuery()) {
                List<Acesso> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Acesso(rs.getString("login"), rs.getString("acao"),
                            rs.getString("detalhe"), rs.getString("ip"), rs.getTimestamp("quando")));
                }
                return lista;
            }
        }
    }
}
