package br.com.estoquegrafica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "saida_estoque", indexes = {
        @Index(name = "ix_saida_data", columnList = "data_hora"),
        @Index(name = "ix_saida_material", columnList = "material_id"),
        @Index(name = "ix_saida_retirante", columnList = "retirante")})
@org.hibernate.annotations.Check(constraints =
        "pacotes_fechados >= 0 and unidades_retiradas >= 0 and (pacotes_fechados > 0 or unidades_retiradas > 0)")
public class SaidaEstoque extends Movimentacao {
    @Column(name = "pacotes_fechados", nullable = false)
    private int quantidadePacotesFechadosRetirados;

    @Column(name = "unidades_retiradas", nullable = false)
    private int quantidadeUnidadesRetiradas;

    @Column(nullable = false, length = 120)
    private String retirante;

    @Column(nullable = false, length = 300)
    private String finalidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_pacote", nullable = false, length = 10)
    private SituacaoSaida situacaoPacote;

    /** Relação N:N entre saídas e pacotes, representada pela entidade associativa ItemSaida. */
    @OneToMany(mappedBy = "saida", cascade = CascadeType.PERSIST)
    private List<ItemSaida> itens = new ArrayList<>();

    protected SaidaEstoque() { }

    public SaidaEstoque(Material material, int pacotesFechados, int unidades, String retirante, String emissor,
                        LocalDateTime dataHora, String finalidade, String observacoes, String chaveOperacao) {
        super(material, emissor, dataHora, observacoes, chaveOperacao);
        this.quantidadePacotesFechadosRetirados = pacotesFechados;
        this.quantidadeUnidadesRetiradas = unidades;
        this.retirante = retirante;
        this.finalidade = finalidade;
        this.situacaoPacote = unidades == 0 ? SituacaoSaida.FECHADO
                : pacotesFechados == 0 ? SituacaoSaida.ABERTO : SituacaoSaida.MISTO;
    }

    public void adicionarItem(PacoteEstoque pacote, int unidades, boolean pacoteInteiro) {
        itens.add(new ItemSaida(this, pacote, unidades, pacoteInteiro ? 1 : 0));
    }

    public int getQuantidadePacotesFechadosRetirados() { return quantidadePacotesFechadosRetirados; }
    public int getQuantidadeUnidadesRetiradas() { return quantidadeUnidadesRetiradas; }
    public String getRetirante() { return retirante; }
    public String getFinalidade() { return finalidade; }
    public SituacaoSaida getSituacaoPacote() { return situacaoPacote; }
    public List<ItemSaida> getItens() { return itens; }

    @Override public String getResumo() {
        return "Saída de " + quantidadePacotesFechadosRetirados + " pacote(s) fechado(s) e "
                + quantidadeUnidadesRetiradas + " unidade(s) avulsa(s)";
    }
}
