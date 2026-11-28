package com.almoxarifado.model;

import java.time.LocalDate;

/**
 * Um empréstimo = uma retirada de ferramenta por um funcionário.
 * Enquanto dataDevolucao for null, a ferramenta está com o funcionário.
 */
public class Emprestimo {

    private int id;
    private Ferramenta ferramenta;
    private Funcionario funcionario;
    private LocalDate dataRetirada;
    private LocalDate dataDevolucao;

    public Emprestimo() {
    }

    public Emprestimo(int id, Ferramenta ferramenta, Funcionario funcionario,
                      LocalDate dataRetirada, LocalDate dataDevolucao) {
        this.id = id;
        this.ferramenta = ferramenta;
        this.funcionario = funcionario;
        this.dataRetirada = dataRetirada;
        this.dataDevolucao = dataDevolucao;
    }

    /** true enquanto a ferramenta não foi devolvida. */
    public boolean isEmAberto() {
        return dataDevolucao == null;
    }

    public String getSituacao() {
        return isEmAberto() ? "EM USO" : "DEVOLVIDA";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Ferramenta getFerramenta() { return ferramenta; }
    public void setFerramenta(Ferramenta ferramenta) { this.ferramenta = ferramenta; }

    public Funcionario getFuncionario() { return funcionario; }
    public void setFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }

    public LocalDate getDataRetirada() { return dataRetirada; }
    public void setDataRetirada(LocalDate dataRetirada) { this.dataRetirada = dataRetirada; }

    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDate dataDevolucao) { this.dataDevolucao = dataDevolucao; }
}
