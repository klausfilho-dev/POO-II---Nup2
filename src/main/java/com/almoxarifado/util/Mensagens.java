package com.almoxarifado.util;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Atalhos para as caixas de mensagem do Swing (JOptionPane).
 */
public final class Mensagens {

    private static final String TITULO = "Almoxarifado";

    private Mensagens() {
    }

    public static void info(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, TITULO, JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, TITULO + " - Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component pai, String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(pai, pergunta, TITULO,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }
}
