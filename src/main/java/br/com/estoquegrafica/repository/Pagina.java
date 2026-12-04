package br.com.estoquegrafica.repository;

import java.util.List;

public record Pagina<T>(List<T> itens, int numero, int tamanho, long total) {
    public int totalPaginas() { return (int) Math.max(1, (total + tamanho - 1) / tamanho); }
}
