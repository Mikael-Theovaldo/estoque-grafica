package br.com.estoquegrafica.repository;

public record RelatorioGeral(String material, String tipo, Long entradas, Long saidas,
                             Long pacotesRecebidos, Long unidadesRecebidas,
                             Long pacotesRetirados, Long unidadesRetiradas) { }
