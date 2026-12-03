package br.com.estoquegrafica.repository;

/** Uma linha da tela "Materiais em estoque". */
public record LinhaEstoque(Long materialId, String material, String tipo, boolean ferramentaMaquina,
                           Long fechados, Long abertos, Long unidadesEmAbertos, Long unidadesTotais) { }
