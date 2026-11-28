package com.almoxarifado.model;

/**
 * Ferramenta do almoxarifado (Pá, Picareta, Enxada, Carro de mão...).
 * quantidadeTotal = quantas unidades o almoxarifado possui.
 * quantidadeEmUso = quantas estão emprestadas agora (calculada pelo banco).
 */
public class Ferramenta {

    private int id;
    private String nome;
    private String descricao;
    private int quantidadeTotal;
    private int quantidadeEmUso;

    public Ferramenta() {
    }

    public Ferramenta(int id, String nome, String descricao, int quantidadeTotal, int quantidadeEmUso) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeEmUso = quantidadeEmUso;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeTotal - quantidadeEmUso;
    }

    public boolean isDisponivel() {
        return getQuantidadeDisponivel() > 0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public int getQuantidadeTotal() { return quantidadeTotal; }
    public void setQuantidadeTotal(int quantidadeTotal) { this.quantidadeTotal = quantidadeTotal; }

    public int getQuantidadeEmUso() { return quantidadeEmUso; }
    public void setQuantidadeEmUso(int quantidadeEmUso) { this.quantidadeEmUso = quantidadeEmUso; }

    @Override
    public String toString() {
        return nome + " (" + getQuantidadeDisponivel() + " disp.)";
    }
}
