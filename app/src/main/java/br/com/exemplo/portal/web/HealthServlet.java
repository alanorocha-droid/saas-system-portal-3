package br.com.exemplo.portal.web;

import br.com.exemplo.portal.infra.BancoDeDados;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Health check: GET /health  (público, sem login)
 *
 * Na nuvem, o balanceador de carga / orquestrador chama esta URL a cada
 * poucos segundos. Se responder 503, ele tira a instância do ar ou reinicia.
 * Não expõe nenhum detalhe interno (nem mensagem de erro do banco).
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean bancoOk;
        long inicio = System.nanoTime();
        try (Connection c = BancoDeDados.conexao()) {
            bancoOk = c.isValid(2);
        } catch (SQLException e) {
            bancoOk = false;
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        resp.setStatus(bancoOk ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().printf("{\"status\":\"%s\",\"banco\":\"%s\",\"latenciaBancoMs\":%d}%n",
                bancoOk ? "UP" : "DOWN", bancoOk ? "UP" : "DOWN", ms);
    }
}
