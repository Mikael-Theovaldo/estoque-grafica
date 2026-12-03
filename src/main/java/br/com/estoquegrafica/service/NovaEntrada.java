package br.com.estoquegrafica.service;

import java.time.LocalDateTime;

/** Dados do formulário de entrada. */
public record NovaEntrada(String material, String tipo, boolean ferramentaMaquina, int pacotes, int unidadesPorPacote,
                          LocalDateTime dataHora, String recebedor, String emissor, String observacoes,
                          String chaveOperacao) { }
