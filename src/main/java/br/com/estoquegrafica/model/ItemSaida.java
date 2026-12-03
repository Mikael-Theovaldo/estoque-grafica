package br.com.estoquegrafica.model;

import jakarta.persistence.*;

@Entity
@Table(name = "item_saida",
        uniqueConstraints = @UniqueConstraint(name = "uk_item_saida_pacote", columnNames = {"saida_id", "pacote_id"}),
        indexes = @Index(name = "ix_item_pacote", columnList = "pacote_id"))
@org.hibernate.annotations.Check(constraints = "unidades_retiradas > 0 and pacotes_retirados in (0, 1)")
public class ItemSaida extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "saida_id", nullable = false)
    private SaidaEstoque saida;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pacote_id", nullable = false)
    private PacoteEstoque pacote;

    @Column(name = "unidades_retiradas", nullable = false)
    private int quantidadeUnidadesRetiradas;

    @Column(name = "pacotes_retirados", nullable = false)
    private int quantidadePacotesRetirados;

    protected ItemSaida() { }

    ItemSaida(SaidaEstoque saida, PacoteEstoque pacote, int unidades, int pacotes) {
        this.saida = saida;
        this.pacote = pacote;
        this.quantidadeUnidadesRetiradas = unidades;
        this.quantidadePacotesRetirados = pacotes;
    }

    public PacoteEstoque getPacote() { return pacote; }
    public int getQuantidadeUnidadesRetiradas() { return quantidadeUnidadesRetiradas; }
    public int getQuantidadePacotesRetirados() { return quantidadePacotesRetirados; }
}
