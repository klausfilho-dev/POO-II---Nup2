package com.almoxarifado.model;

/**
 * Funcionário da obra (Servente, Pedreiro, Eletricista...).
 * HERDA de Pessoa e implementa o método abstrato getPapel().
 */
public class Funcionario extends Pessoa {

    /** Funções sugeridas na tela (constante: static final). */
    public static final String[] FUNCOES = {
            "Servente", "Pedreiro", "Eletricista", "Encanador",
            "Carpinteiro", "Pintor", "Armador", "Mestre de obras"
    };

    private String funcao;

    public Funcionario() {
        super();
    }

    public Funcionario(int id, String nome, String matricula, String funcao) {
        super(id, nome, matricula);
        this.funcao = funcao;
    }

    @Override
    public String getPapel() {
        return funcao;
    }

    public String getFuncao() { return funcao; }
    public void setFuncao(String funcao) { this.funcao = funcao; }
}
