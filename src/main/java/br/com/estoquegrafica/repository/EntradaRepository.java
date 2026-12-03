package br.com.estoquegrafica.repository;

import br.com.estoquegrafica.model.EntradaEstoque;

public class EntradaRepository extends HistoricoRepository<EntradaEstoque> {
    @Override public Class<EntradaEstoque> classe() { return EntradaEstoque.class; }
}
