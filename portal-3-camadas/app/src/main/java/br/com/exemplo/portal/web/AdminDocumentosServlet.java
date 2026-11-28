package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.DocumentoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Admin: cadastrar documentos. Protegido por /admin/* no web.xml. */
@WebServlet("/admin/documentos")
public class AdminDocumentosServlet extends HttpServlet {

    private final DocumentoDAO documentos = new DocumentoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/admin-documentos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String titulo = Requisicao.texto(req, "titulo");
        String conteudo = Requisicao.texto(req, "conteudo");
        String visibilidade = Requisicao.texto(req, "visibilidade");

        if (titulo.isEmpty() || titulo.length() > 150 || conteudo.isEmpty()
                || !(visibilidade.equals("TODOS") || visibilidade.equals("ADMIN"))) {
            Requisicao.flash(req, "erro", "Preencha título (até 150 caracteres), conteúdo e visibilidade.");
            resp.sendRedirect(req.getContextPath() + "/admin/documentos");
            return;
        }
        try {
            documentos.criar(titulo, conteudo, visibilidade, req.getRemoteUser());
        } catch (SQLException e) {
            throw new ServletException("Erro ao salvar documento", e);
        }
        Requisicao.flash(req, "ok", "Documento \"" + titulo + "\" publicado.");
        resp.sendRedirect(req.getContextPath() + "/app/inicio");
    }
}
