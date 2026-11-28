package br.com.exemplo.portal.modelo;

import java.sql.Timestamp;

public record Usuario(String login, String nome, boolean ativo, String papeis, Timestamp criadoEm) {
}
