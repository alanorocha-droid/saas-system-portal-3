package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.AcessoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Sair: só aceita POST (com token CSRF) para um link externo não deslogar ninguém. */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private final AcessoDAO acessos = new AcessoDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String login = req.getRemoteUser();
        if (login != null) {
            acessos.registrar(login, "LOGOUT", null, req.getRemoteAddr());
        }
        HttpSession sessao = req.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
        req.logout();
        // sessão nova, só para mostrar "Você saiu" na tela de login
        req.getSession(true).setAttribute("acabouDeSair", Boolean.TRUE);
        resp.sendRedirect(req.getContextPath() + "/app/inicio");
    }
}
