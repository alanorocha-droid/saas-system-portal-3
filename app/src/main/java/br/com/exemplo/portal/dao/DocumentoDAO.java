package br.com.exemplo.portal.dao;

import br.com.exemplo.portal.infra.BancoDeDados;
import br.com.exemplo.portal.modelo.Documento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela "documentos".
 * Sempre PreparedStatement (com "?") -> protege contra SQL Injection.
 */
public class DocumentoDAO {

    private static final String COLUNAS =
            "SELECT id, titulo, conteudo, visibilidade, autor_login, criado_em FROM documentos ";

    /**
     * AUTORIZAÇÃO no nível dos DADOS: o filtro é feito no próprio SQL.
     * Usuário comum nunca recebe as linhas restritas, nem por engano.
     */
    public List<Documento> listar(boolean incluirSomenteAdmin) throws SQLException {
        String sql = COLUNAS
                + (incluirSomenteAdmin ? "" : "WHERE visibilidade = 'TODOS' ")
                + "ORDER BY criado_em DESC, id DESC";
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Documento> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        }
    }

    public Optional<Documento> buscar(int id) throws SQLException {
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement(COLUNAS + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void criar(String titulo, String conteudo, String visibilidade, String autor) throws SQLException {
        String sql = "INSERT INTO documentos (titulo, conteudo, visibilidade, autor_login) VALUES (?, ?, ?, ?)";
        try (Connection c = BancoDeDados.conexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, conteudo);
            ps.setString(3, visibilidade);
            ps.setString(4, autor);
            ps.executeUpdate();
        }
    }

    private Documento mapear(ResultSet rs) throws SQLException {
        return new Documento(rs.getInt("id"), rs.getString("titulo"), rs.getString("conteudo"),
                rs.getString("visibilidade"), rs.getString("autor_login"), rs.getTimestamp("criado_em"));
    }
}
