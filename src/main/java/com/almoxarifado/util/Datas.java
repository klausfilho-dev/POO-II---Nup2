package com.almoxarifado.util;

import com.almoxarifado.exception.RegraNegocioException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilitário para converter datas no formato brasileiro (dd/MM/aaaa).
 * Classe final com membros static: não precisa criar objeto.
 */
public final class Datas {

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Datas() {
    }

    /** Converte texto para data. Texto vazio vira null. */
    public static LocalDate converter(String texto) throws RegraNegocioException {
        if (texto == null || texto.isBlank() || texto.contains("_")) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Data inválida: \"" + texto + "\". Use o formato dd/mm/aaaa.");
        }
    }

    public static String formatar(LocalDate data) {
        return data == null ? "" : data.format(FORMATO);
    }

    public static String hoje() {
        return formatar(LocalDate.now());
    }
}
