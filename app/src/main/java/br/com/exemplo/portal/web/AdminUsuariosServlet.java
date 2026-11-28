package br.com.exemplo.portal.web;

import br.com.exemplo.portal.dao.AcessoDAO;
import br.com.exemplo.portal.dao.UsuarioDAO;
import br.com.exemplo.portal.infra.Senhas;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Admin: listar, criar, ativar e desativar usuários. */
@WebServlet("/admin/usuarios")
public class AdminUsuariosServlet extends HttpServlet {

    private static final Pattern LOGIN_VALIDO = Pattern.compile("[a-z0-9._-]{3,50}");

    private final UsuarioDAO usuarios = new UsuarioDAO();
    private final AcessoDAO acessos = new AcessoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("usuarios", usuarios.listar());
        } catch (SQLException e) {
            throw new ServletException("Erro ao listar usuários", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin-usuarios.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            switch (Requisicao.texto(req, "acao")) {
                case "criar" -> criar(req);
                case "ativar" -> alterarAtivo(req, true);
                case "desativar" -> alterarAtivo(req, false);
                default -> Requisicao.flash(req, "erro", "Ação desconhecida.");
            }
        } catch (SQLException e) {
            throw new ServletException("Erro ao alterar usuário", e);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/usuarios");
    }

    private void criar(HttpServletRequest req) throws SQLException {
        String login = Requisicao.texto(req, "login").toLowerCase();
        String nome = Requisicao.texto(req, "nome");
        String senha = req.getParameter("senha") == null ? "" : req.getParameter("senha");
        String papel = Requisicao.texto(req, "papel");

        if (!LOGIN_VALIDO.matcher(login).matches()) {
            Requisicao.flash(req, "erro", "Login deve ter 3 a 50 caracteres: letras minúsculas, números, . _ -");
        } else if (nome.isEmpty() || nome.length() > 100) {
            Requisicao.flash(req, "erro", "Informe o nome (até 100 caracteres).");
        } else if (senha.length() < 8) {
            Requisicao.flash(req, "erro", "A senha precisa ter pelo menos 8 caracteres.");
        } else if (!papel.equals("usuario") && !papel.equals("admin")) {
            Requisicao.flash(req, "erro", "Papel inválido.");
        } else if (usuarios.existe(login)) {
            Requisicao.flash(req, "erro", "Já existe um usuário com o login " + login + ".");
        } else {
            usuarios.criar(login, nome, Senhas.hash(getServletContext(), senha), papel);
            acessos.registrar(req.getRemoteUser(), "USUARIO_CRIADO", login + " (" + papel + ")", req.getRemoteAddr());
            Requisicao.flash(req, "ok", "Usuário " + login + " criado como " + papel + ".");
        }
    }

    private void alterarAtivo(HttpServletRequest req, boolean ativo) throws SQLException {
        String login = Requisicao.texto(req, "login");
        if (login.equals(req.getRemoteUser())) {
            Requisicao.flash(req, "erro", "Você não pode desativar a si mesmo.");
            return;
        }
        usuarios.definirAtivo(login, ativo);
        acessos.registrar(req.getRemoteUser(), ativo ? "USUARIO_ATIVADO" : "USUARIO_DESATIVADO",
                login, req.getRemoteAddr());
        Requisicao.flash(req, "ok", "Usuário " + login + (ativo ? " ativado." : " desativado."));
    }
}
