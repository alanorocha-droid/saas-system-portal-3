package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.DocumentoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Página inicial: lista os documentos que o usuário PODE ver. */
@WebServlet("/app/inicio")
public class InicioServlet extends HttpServlet {

    private final DocumentoDAO documentos = new DocumentoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        boolean ehAdmin = req.isUserInRole("admin");
        try {
            req.setAttribute("documentos", documentos.listar(ehAdmin));
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar documentos", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/inicio.jsp").forward(req, resp);
    }
}
