package br.com.estoquegrafica.service;

import java.time.LocalDateTime;

/**
 * Dados do formulário de saída. pacoteAbertoId é opcional: sem ele, as unidades
 * saem dos pacotes abertos mais antigos.
 */
public record NovaSaida(Long materialId, int pacotesFechados, int unidades, Long pacoteAbertoId,
                        LocalDateTime dataHora, String retirante, String emissor, String finalidade,
                        String observacoes, String chaveOperacao) { }
