package br.com.estoquegrafica.model;

import jakarta.persistence.*;

/**
 * Um pacote físico. Data, hora, recebedor e emissor vêm da entrada relacionada
 * (não são copiados, para não haver dados divergentes).
 */
@Entity
@Table(name = "pacote_estoque", indexes = {
        @Index(name = "ix_pacote_material_status", columnList = "material_id,status"),
        @Index(name = "ix_pacote_entrada", columnList = "entrada_id")})
@org.hibernate.annotations.Check(constraints =
        "quantidade_original > 0 and quantidade_atual >= 0 and quantidade_atual <= quantidade_original "
        + "and ((status = 'ESGOTADO' and quantidade_atual = 0) or (status <> 'ESGOTADO' and quantidade_atual > 0)) "
        + "and (status <> 'FECHADO' or quantidade_atual = quantidade_original)")
public class PacoteEstoque extends EntidadeBase {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "entrada_id", nullable = false)
    private EntradaEstoque entrada;

    @Column(name = "quantidade_original", nullable = false, updatable = false)
    private int quantidadeOriginal;

    @Column(name = "quantidade_atual", nullable = false)
    private int quantidadeAtual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusPacote status = StatusPacote.FECHADO;

    protected PacoteEstoque() { }

    public PacoteEstoque(EntradaEstoque entrada) {
        this.entrada = entrada;
        this.material = entrada.getMaterial();
        this.quantidadeOriginal = entrada.getUnidadesPorPacote();
        this.quantidadeAtual = quantidadeOriginal;
    }

    public void abrir() {
        exigir(status == StatusPacote.FECHADO, "Somente um pacote fechado pode ser aberto.");
        status = StatusPacote.ABERTO;
    }

    /** Volta para FECHADO (correção de marcação): só se nenhuma unidade foi consumida. */
    public void fechar() {
        exigir(status == StatusPacote.ABERTO, "Somente um pacote aberto pode ser fechado.");
        exigir(quantidadeAtual == quantidadeOriginal,
                "O pacote #" + getId() + " já teve unidades retiradas e não pode ser marcado como fechado.");
        status = StatusPacote.FECHADO;
    }

    public void retirarUnidades(int quantidade) {
        exigir(status == StatusPacote.ABERTO, "Só é possível retirar unidades de um pacote aberto.");
        exigir(quantidade > 0, "A quantidade de unidades deve ser maior que zero.");
        exigir(quantidade <= quantidadeAtual,
                "O pacote #" + getId() + " tem apenas " + quantidadeAtual + " unidade(s).");
        quantidadeAtual -= quantidade;
        if (quantidadeAtual == 0) {
            status = StatusPacote.ESGOTADO;
        }
    }

    /** Retira o pacote lacrado inteiro do estoque. */
    public void baixarFechado() {
        exigir(status == StatusPacote.FECHADO, "O pacote #" + getId() + " não está fechado.");
        quantidadeAtual = 0;
        status = StatusPacote.ESGOTADO;
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new RegraNegocioException(mensagem);
        }
    }

    public Material getMaterial() { return material; }
    public EntradaEstoque getEntrada() { return entrada; }
    public int getQuantidadeOriginal() { return quantidadeOriginal; }
    public int getQuantidadeAtual() { return quantidadeAtual; }
    public StatusPacote getStatus() { return status; }
}
