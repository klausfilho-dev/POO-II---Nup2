package com.almoxarifado;

import com.almoxarifado.dao.Conexao;
import com.almoxarifado.exception.DAOException;
import com.almoxarifado.util.Mensagens;
import com.almoxarifado.view.TelaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada do sistema.
 */
public class Main {

    public static void main(String[] args) {
        usarVisualNimbus();

        SwingUtilities.invokeLater(() -> {
            try {
                Conexao.criarTabelas();
            } catch (DAOException e) {
                Mensagens.erro(null, e.getMessage());
                System.exit(1);
            }
            TelaPrincipal tela = new TelaPrincipal();
            tela.setVisible(true);
            tela.recarregarAbaAtual();
        });
    }

    /** Deixa as telas com o visual "Nimbus", mais moderno que o padrão do Swing. */
    private static void usarVisualNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // se não conseguir, continua com o visual padrão
            System.out.println("Não foi possível aplicar o visual Nimbus: " + e.getMessage());
        }
    }
}
