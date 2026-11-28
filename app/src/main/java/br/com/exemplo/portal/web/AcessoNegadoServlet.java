package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.AcessoDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Página de erro 403 (configurada no web.xml). Além de mostrar a mensagem,
 * registra a tentativa no log de auditoria — útil para detectar alguém
 * tentando acessar o que não deve.
 */
@WebServlet("/erro/403")
public class AcessoNegadoServlet extends HttpServlet {

    /** Atributo opcional com o motivo do bloqueio (ex.: CSRF). */
    static final String MOTIVO = "portal.motivoBloqueio";

    private final AcessoDAO acessos = new AcessoDAO();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Object uri = req.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        // O DocumentoServlet já registra o próprio 403; aqui pegamos os bloqueios do web.xml
        if (uri != null && !uri.toString().endsWith("/app/documento")) {
            Object motivo = req.getAttribute(MOTIVO);
            String detalhe = uri + (motivo != null ? " (" + motivo + ")" : "");
            acessos.registrar(req.getRemoteUser(), "ACESSO_NEGADO", detalhe, req.getRemoteAddr());
        }
        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        req.getRequestDispatcher("/WEB-INF/views/erro-403.jsp").forward(req, resp);
    }
}
