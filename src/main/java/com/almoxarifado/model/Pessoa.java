package com.almoxarifado.model;

/**
 * Classe ABSTRATA que representa qualquer pessoa do sistema.
 * Não pode ser instanciada diretamente: serve de base para Funcionario.
 * No banco corresponde à tabela "pessoa".
 */
public abstract class Pessoa {

    private int id;
    private String nome;
    private String matricula;

    protected Pessoa() {
    }

    protected Pessoa(int id, String nome, String matricula) {
        this.id = id;
        this.nome = nome;
        this.matricula = matricula;
    }

    /** Cada tipo de pessoa diz qual é o seu papel na obra. */
    public abstract String getPapel();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    @Override
    public String toString() {
        return nome + " (" + matricula + ")";
    }
}
