package br.com.estoquegrafica.model;

public enum SituacaoSaida {
    FECHADO("Fechado"), ABERTO("Aberto"), MISTO("Fechado e aberto");

    private final String rotulo;
    SituacaoSaida(String rotulo) { this.rotulo = rotulo; }
    @Override public String toString() { return rotulo; }
}
