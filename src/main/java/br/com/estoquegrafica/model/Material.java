package br.com.estoquegrafica.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "material", indexes = @Index(name = "ix_material_tipo", columnList = "tipo"))
public class Material extends EntidadeBase {
    @Column(nullable = false, length = 150)
    private String nome;

    /** Nome em minúsculas, único: evita "Couché 120" e "couché 120" duplicados. */
    @Column(name = "nome_chave", nullable = false, unique = true, length = 150)
    private String nomeChave;

    @Column(nullable = false, length = 80)
    private String tipo;

    @Column(name = "ferramenta_maquina", nullable = false)
    private boolean ferramentaMaquina;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro = LocalDateTime.now();

    protected Material() { }

    public Material(String nome, String tipo, boolean ferramentaMaquina) {
        setNome(nome);
        this.tipo = tipo;
        this.ferramentaMaquina = ferramentaMaquina;
    }

    public static String chaveDe(String nome) {
        return nome.trim().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        this.nome = nome.trim().replaceAll("\\s+", " ");
        this.nomeChave = chaveDe(nome);
    }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isFerramentaMaquina() { return ferramentaMaquina; }
    public void setFerramentaMaquina(boolean valor) { this.ferramentaMaquina = valor; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }

    @Override public String toString() { return nome; }
}
