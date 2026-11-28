package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.AcessoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Admin: últimos eventos de auditoria. */
@WebServlet("/admin/acessos")
public class AdminAcessosServlet extends HttpServlet {

    private final AcessoDAO acessos = new AcessoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("acessos", acessos.ultimos(100));
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar log de acessos", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin-acessos.jsp").forward(req, resp);
    }
}
