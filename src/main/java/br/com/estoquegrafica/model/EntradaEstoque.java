package br.com.estoquegrafica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "entrada_estoque", indexes = {
        @Index(name = "ix_entrada_data", columnList = "data_hora"),
        @Index(name = "ix_entrada_material", columnList = "material_id")})
@org.hibernate.annotations.Check(constraints = "quantidade_pacotes > 0 and unidades_por_pacote > 0")
public class EntradaEstoque extends Movimentacao {
    @Column(name = "quantidade_pacotes", nullable = false)
    private int quantidadePacotes;

    @Column(name = "unidades_por_pacote", nullable = false)
    private int unidadesPorPacote;

    @Column(nullable = false, length = 120)
    private String recebedor;

    protected EntradaEstoque() { }

    public EntradaEstoque(Material material, int quantidadePacotes, int unidadesPorPacote, String recebedor,
                          String emissor, LocalDateTime dataHora, String observacoes, String chaveOperacao) {
        super(material, emissor, dataHora, observacoes, chaveOperacao);
        this.quantidadePacotes = quantidadePacotes;
        this.unidadesPorPacote = unidadesPorPacote;
        this.recebedor = recebedor;
    }

    public int getQuantidadePacotes() { return quantidadePacotes; }
    public int getUnidadesPorPacote() { return unidadesPorPacote; }
    public String getRecebedor() { return recebedor; }

    @Override public String getResumo() {
        return "Entrada de " + quantidadePacotes + " pacote(s) com " + unidadesPorPacote + " unidade(s)";
    }
}
