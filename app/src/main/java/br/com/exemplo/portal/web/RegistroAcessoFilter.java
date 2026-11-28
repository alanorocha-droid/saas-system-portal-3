package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.AcessoDAO;
import br.com.exemplo.portal.dao.UsuarioDAO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Na primeira requisição depois do login (feito pelo Tomcat), grava o
 * evento LOGIN na auditoria e guarda o nome do usuário na sessão.
 */
public class RegistroAcessoFilter extends HttpFilter {

    private final AcessoDAO acessos = new AcessoDAO();
    private final UsuarioDAO usuarios = new UsuarioDAO();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String login = req.getRemoteUser();
        if (login != null) {
            HttpSession sessao = req.getSession();
            if (sessao.getAttribute("nomeUsuario") == null) {
                acessos.registrar(login, "LOGIN", req.getHeader("User-Agent"), req.getRemoteAddr());
                try {
                    sessao.setAttribute("nomeUsuario", usuarios.nome(login));
                } catch (SQLException e) {
                    sessao.setAttribute("nomeUsuario", login);
                }
            }
        }
        chain.doFilter(req, resp);
    }
}
