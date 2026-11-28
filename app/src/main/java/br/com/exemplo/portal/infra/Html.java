package br.com.exemplo.portal.infra;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

/**
 * Escapa texto antes de colocar no HTML. Impede ataques de XSS
 * (alguém cadastrar um documento com "<script>..." e roubar sessões).
 */
public final class Html {

    private Html() {
    }

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Data e hora no formato brasileiro (fuso da JVM: America/Sao_Paulo). */
    public static String data(Timestamp t) {
        return t == null ? "" : t.toLocalDateTime().format(DATA_HORA);
    }

    public static String e(Object valor) {
        if (valor == null) {
            return "";
        }
        String s = valor.toString();
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
