package br.com.estoquegrafica.model;

public enum StatusPacote {
    FECHADO("Fechado"), ABERTO("Aberto"), ESGOTADO("Esgotado");

    private final String rotulo;
    StatusPacote(String rotulo) { this.rotulo = rotulo; }
    @Override public String toString() { return rotulo; }
}
