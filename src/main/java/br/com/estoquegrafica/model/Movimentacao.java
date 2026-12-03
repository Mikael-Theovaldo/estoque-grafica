package br.com.estoquegrafica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Herança mapeada: dados comuns a entradas e saídas.
 * Cada subclasse tem sua própria tabela e implementa getResumo() (polimorfismo).
 */
@MappedSuperclass
public abstract class Movimentacao extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(nullable = false, length = 120)
    private String emissor;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(length = 1000)
    private String observacoes;

    /** Identificador gerado pelo formulário: impede gravar a mesma operação duas vezes. */
    @Column(name = "chave_operacao", nullable = false, unique = true, length = 36, updatable = false)
    private String chaveOperacao;

    protected Movimentacao() { }

    protected Movimentacao(Material material, String emissor, LocalDateTime dataHora,
                           String observacoes, String chaveOperacao) {
        this.material = material;
        this.emissor = emissor;
        this.dataHora = dataHora;
        this.observacoes = observacoes;
        this.chaveOperacao = chaveOperacao;
    }

    public abstract String getResumo();

    public Material getMaterial() { return material; }
    public String getEmissor() { return emissor; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getObservacoes() { return observacoes; }
}
