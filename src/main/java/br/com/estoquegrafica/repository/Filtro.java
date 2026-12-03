package br.com.estoquegrafica.repository;

import java.time.LocalDate;

/** Critérios das telas de histórico. Campos nulos ou vazios são ignorados. */
public record Filtro(String material, String tipo, String retirante, LocalDate de, LocalDate ate) {
    public static Filtro vazio() { return new Filtro(null, null, null, null, null); }
}
