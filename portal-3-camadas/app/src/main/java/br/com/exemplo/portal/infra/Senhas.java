package br.com.exemplo.portal.infra;

import jakarta.servlet.ServletContext;
import java.security.NoSuchAlgorithmException;
import org.apache.catalina.CredentialHandler;
import org.apache.catalina.realm.SecretKeyCredentialHandler;

/**
 * Gera o hash de uma senha nova usando EXATAMENTE o mesmo algoritmo que o
 * Tomcat usa para conferir o login (configurado no context.xml).
 */
public final class Senhas {

    /** O Tomcat publica o CredentialHandler do Realm neste atributo. */
    private static final String ATRIBUTO_TOMCAT = "org.apache.catalina.CredentialHandler";

    private Senhas() {
    }

    public static String hash(ServletContext contexto, String senha) {
        Object h = contexto.getAttribute(ATRIBUTO_TOMCAT);
        CredentialHandler handler = (h instanceof CredentialHandler ch) ? ch : padrao();
        return handler.mutate(senha);
    }

    /** Mesmos parâmetros do context.xml (usado só se o Tomcat não expuser o dele). */
    private static CredentialHandler padrao() {
        try {
            SecretKeyCredentialHandler s = new SecretKeyCredentialHandler();
            s.setAlgorithm("PBKDF2WithHmacSHA512");
            s.setIterations(210_000);
            s.setKeyLength(256);
            s.setSaltLength(16);
            return s;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
