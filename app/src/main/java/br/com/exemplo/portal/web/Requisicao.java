package br.com.exemplo.portal.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Pequenos utilitários compartilhados pelos servlets. */
final class Requisicao {

    private Requisicao() {
    }

    static String texto(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        return v == null ? "" : v.trim();
    }

    /** Mensagem "flash": mostrada uma vez após um redirect. */
    static void flash(HttpServletRequest req, String tipo, String mensagem) {
        HttpSession s = req.getSession();
        s.setAttribute("flashTipo", tipo);
        s.setAttribute("flashMensagem", mensagem);
    }
}
