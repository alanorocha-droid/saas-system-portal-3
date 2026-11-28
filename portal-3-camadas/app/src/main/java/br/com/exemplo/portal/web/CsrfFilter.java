package br.com.exemplo.portal.web;

import br.com.exemplo.portal.infra.Csrf;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Rejeita qualquer POST sem o token CSRF correto. Registrado no web.xml. */
public class CsrfFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        if ("POST".equalsIgnoreCase(req.getMethod()) && !Csrf.valido(req)) {
            req.setAttribute(AcessoNegadoServlet.MOTIVO, "token CSRF inválido");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Token CSRF inválido. Recarregue a página.");
            return;
        }
        chain.doFilter(req, resp);
    }
}
