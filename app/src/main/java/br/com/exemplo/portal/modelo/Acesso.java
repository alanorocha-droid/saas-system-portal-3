package br.com.exemplo.portal.modelo;

import java.sql.Timestamp;

public record Acesso(String login, String acao, String detalhe, String ip, Timestamp quando) {
}
