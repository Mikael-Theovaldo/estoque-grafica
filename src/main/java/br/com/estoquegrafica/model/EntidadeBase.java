package br.com.estoquegrafica.model;

import jakarta.persistence.*;

/** Superclasse de todas as entidades: identidade e versão (bloqueio otimista). */
@MappedSuperclass
public abstract class EntidadeBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long versao;

    public Long getId() { return id; }
}
