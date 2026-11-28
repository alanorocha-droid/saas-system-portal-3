package br.com.exemplo.portal.modelo;

import java.sql.Timestamp;

public record Documento(int id, String titulo, String conteudo, String visibilidade,
                        String autor, Timestamp criadoEm) {

    public boolean somenteAdmin() {
        return "ADMIN".equals(visibilidade);
    }
}
