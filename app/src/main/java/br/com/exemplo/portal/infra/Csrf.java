package br.com.exemplo.portal.infra;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Proteção contra CSRF: todo formulário POST leva um token aleatório que só
 * a sessão do usuário conhece. Um site malicioso não consegue adivinhá-lo.
 */
public final class Csrf {

    public static final String PARAMETRO = "csrf";
    private static final String ATRIBUTO = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Csrf() {
    }

    /** Token da sessão atual (cria se ainda não existir). */
    public static String token(HttpServletRequest req) {
        HttpSession sessao = req.getSession();
        String token = (String) sessao.getAttribute(ATRIBUTO);
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = HexFormat.of().formatHex(bytes);
            sessao.setAttribute(ATRIBUTO, token);
        }
        return token;
    }

    /** Campo hidden pronto para colocar dentro de um &lt;form&gt;. */
    public static String campo(HttpServletRequest req) {
        return "<input type=\"hidden\" name=\"" + PARAMETRO + "\" value=\"" + token(req) + "\">";
    }

    public static boolean valido(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao == null) {
            return false;
        }
        String esperado = (String) sessao.getAttribute(ATRIBUTO);
        String recebido = req.getParameter(PARAMETRO);
        if (esperado == null || recebido == null) {
            return false;
        }
        // comparação em tempo constante
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                recebido.getBytes(StandardCharsets.UTF_8));
    }
}
