package com.almoxarifado.view;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.util.Mensagens;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASSE ABSTRATA base de todas as telas de cadastro.
 *
 * Ela já monta: formulário em cima, botões no meio e tabela embaixo,
 * e cuida do tratamento de exceções de todos os botões.
 * Cada tela filha só diz QUAIS campos e colunas tem e COMO salvar.
 *
 * @param <T> tipo do objeto cadastrado na tela
 */
public abstract class PainelCrud<T> extends JPanel {

    /**
     * Interface funcional: uma ação de botão que pode lançar exceção.
     * Permite escrever executar(() -> ...) com lambda.
     */
    @FunctionalInterface
    protected interface Acao {
        void executar() throws Exception;
    }

    protected DefaultTableModel modeloTabela;
    protected JTable tabela;
    protected JPanel painelBotoes;
    protected final List<T> itens = new ArrayList<>();

    protected PainelCrud() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * Monta a tela. A classe filha chama no FINAL do seu construtor,
     * depois de criar os próprios campos (senão eles ainda estariam null).
     */
    protected final void montarTela() {

        modeloTabela = new DefaultTableModel(getColunas(), 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false; // tabela só para visualizar
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.setAutoCreateRowSorter(true);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                T selecionado = getSelecionado();
                if (selecionado != null) {
                    preencherFormulario(selecionado);
                }
            }
        });

        painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        adicionarBotao(getTextoIncluir(), () -> {
            incluir();
            limparFormulario();
            recarregar();
        });
        adicionarBotao("Alterar", () -> {
            T sel = exigirSelecao();
            alterar(sel);
            recarregar();
        });
        adicionarBotao("Excluir", () -> {
            T sel = exigirSelecao();
            if (Mensagens.confirmar(this, "Confirma a exclusão do registro selecionado?")) {
                excluir(sel);
                limparFormulario();
                recarregar();
            }
        });
        adicionarBotao("Limpar", () -> {
            tabela.clearSelection();
            limparFormulario();
        });
        adicionarBotoesExtras();

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(criarFormulario(), BorderLayout.CENTER);
        topo.add(painelBotoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    // ---------- métodos ABSTRATOS: cada tela implementa ----------

    protected abstract String[] getColunas();

    protected abstract Object[] paraLinha(T item);

    protected abstract JPanel criarFormulario();

    protected abstract void preencherFormulario(T item);

    protected abstract void limparFormulario();

    protected abstract List<T> carregarDados() throws DAOException;

    protected abstract void incluir() throws RegraNegocioException, DAOException;

    protected abstract void alterar(T selecionado) throws RegraNegocioException, DAOException;

    protected abstract void excluir(T selecionado) throws RegraNegocioException, DAOException;

    // ---------- métodos que as filhas PODEM sobrescrever ----------

    protected String getTextoIncluir() {
        return "Incluir";
    }

    protected void adicionarBotoesExtras() {
        // por padrão não há botões extras
    }

    // ---------- comportamento comum ----------

    /** Busca os dados no banco e preenche a tabela. */
    public void recarregar() {
        executar(() -> {
            List<T> dados = carregarDados();
            itens.clear();
            itens.addAll(dados);
            modeloTabela.setRowCount(0);
            for (T item : itens) {
                modeloTabela.addRow(paraLinha(item));
            }
        });
    }

    protected final void adicionarBotao(String texto, Acao acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> executar(acao));
        painelBotoes.add(botao);
    }

    /** Item da linha selecionada (ou null). Converte o índice por causa da ordenação. */
    protected T getSelecionado() {
        int linhaVisual = tabela.getSelectedRow();
        if (linhaVisual < 0) {
            return null;
        }
        int linha = tabela.convertRowIndexToModel(linhaVisual);
        return linha < itens.size() ? itens.get(linha) : null;
    }

    protected T exigirSelecao() throws RegraNegocioException {
        T sel = getSelecionado();
        if (sel == null) {
            throw new RegraNegocioException("Selecione um registro na tabela.");
        }
        return sel;
    }

    /**
     * TRATAMENTO DE EXCEÇÕES centralizado:
     * - regra de negócio violada -> aviso amarelo
     * - erro de banco -> erro vermelho
     * - qualquer outro erro inesperado -> erro com o detalhe
     */
    protected final void executar(Acao acao) {
        try {
            acao.executar();
        } catch (RegraNegocioException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (DAOException e) {
            Mensagens.erro(this, e.getMessage());
        } catch (Exception e) {
            Mensagens.erro(this, "Erro inesperado: " + e);
        }
    }

    /** Cria um painel de formulário vazio (rótulos à esquerda, campos à direita). */
    protected static JPanel novoFormulario(String titulo) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder(titulo));
        return form;
    }

    /** Adiciona "Rótulo: [campo]" na linha indicada do formulário. */
    protected static void adicionarCampo(JPanel form, int linha, String rotulo, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = linha;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel(rotulo), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.LINE_START;
        form.add(campo, c);
    }
}
