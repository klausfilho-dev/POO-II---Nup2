package com.almoxarifado.view;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Janela principal do sistema, com uma aba para cada funcionalidade.
 * Ao trocar de aba, os dados daquela aba são recarregados do banco.
 */
public class TelaPrincipal extends JFrame {

    private static final String TITULO = "Almoxarifado da Obra - Controle de Ferramentas";

    private final JTabbedPane abas = new JTabbedPane();
    private final PainelEmprestimos painelEmprestimos = new PainelEmprestimos();
    private final PainelFerramentas painelFerramentas = new PainelFerramentas();
    private final PainelFuncionarios painelFuncionarios = new PainelFuncionarios();
    private final PainelConsulta painelConsulta = new PainelConsulta();

    public TelaPrincipal() {
        super(TITULO);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1000, 680);
        setLocationRelativeTo(null);

        abas.addTab("Retirada / Devolução", painelEmprestimos);
        abas.addTab("Ferramentas", painelFerramentas);
        abas.addTab("Funcionários", painelFuncionarios);
        abas.addTab("Consulta", painelConsulta);
        abas.addChangeListener(e -> recarregarAbaAtual());

        JLabel rodape = new JLabel("Gestor: selecione uma linha da tabela para alterar, excluir ou devolver.");
        rodape.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));

        add(abas, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    /** Recarrega os dados da aba que está aberta. */
    public void recarregarAbaAtual() {
        Component atual = abas.getSelectedComponent();
        if (atual instanceof PainelCrud<?> painel) {
            painel.recarregar();
        } else if (atual instanceof PainelConsulta consulta) {
            consulta.recarregar();
        }
    }
}
