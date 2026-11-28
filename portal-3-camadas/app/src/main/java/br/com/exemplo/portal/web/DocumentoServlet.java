package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.AcessoDAO;
import br.com.exemplo.portal.dao.DocumentoDAO;
import br.com.exemplo.portal.modelo.Documento;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Abre um documento pelo id: /app/documento?id=3
 *
 * Exemplo importante de AUTORIZAÇÃO POR OBJETO: a URL /app/* é liberada
 * para qualquer usuário logado, mas o documento 3 é só de admin. Se a
 * gente não checasse aqui, bastaria um usuário comum "chutar" o id na URL.
 */
@WebServlet("/app/documento")
public class DocumentoServlet extends HttpServlet {

    private final DocumentoDAO documentos = new DocumentoDAO();
    private final AcessoDAO acessos = new AcessoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int id;
        try {
            id = Integer.parseInt(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "id inválido");
            return;
        }
        try {
            Optional<Documento> doc = documentos.buscar(id);
            if (doc.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (doc.get().somenteAdmin() && !req.isUserInRole("admin")) {
                acessos.registrar(req.getRemoteUser(), "ACESSO_NEGADO",
                        "documento id=" + id, req.getRemoteAddr());
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            req.setAttribute("documento", doc.get());
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar documento", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/documento.jsp").forward(req, resp);
    }
}
