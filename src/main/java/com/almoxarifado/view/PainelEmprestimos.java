package com.almoxarifado.view;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.model.Emprestimo;
import com.almoxarifado.model.Ferramenta;
import com.almoxarifado.model.Funcionario;
import com.almoxarifado.service.EmprestimoService;
import com.almoxarifado.service.FerramentaService;
import com.almoxarifado.service.FuncionarioService;
import com.almoxarifado.util.Datas;
import com.almoxarifado.util.Mensagens;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.text.MaskFormatter;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.List;

/**
 * Tela de retirada e devolução de ferramentas.
 * - "Registrar retirada" = inclusão
 * - "Registrar devolução" = preenche a data de devolução
 * - "Alterar" e "Excluir" = corrigir ou apagar um registro
 */
public class PainelEmprestimos extends PainelCrud<Emprestimo> {

    private static final String[] COLUNAS =
            {"ID", "Ferramenta", "Funcionário", "Função", "Retirada", "Devolução", "Situação"};

    private final EmprestimoService service = new EmprestimoService();
    private final FerramentaService ferramentaService = new FerramentaService();
    private final FuncionarioService funcionarioService = new FuncionarioService();

    private JComboBox<Ferramenta> cbFerramenta;
    private JComboBox<Funcionario> cbFuncionario;
    private JFormattedTextField txtRetirada;
    private JFormattedTextField txtDevolucao;
    private JCheckBox chkSomenteEmUso;

    public PainelEmprestimos() {
        super();
        montarTela();
    }

    @Override
    protected String[] getColunas() {
        return COLUNAS;
    }

    @Override
    protected String getTextoIncluir() {
        return "Registrar retirada";
    }

    @Override
    protected void adicionarBotoesExtras() {
        adicionarBotao("Registrar devolução", () -> {
            Emprestimo sel = exigirSelecao();
            LocalDate data = Datas.converter(txtDevolucao.getText());
            if (data == null) {
                data = LocalDate.now(); // sem data digitada, devolve hoje
            }
            service.registrarDevolucao(sel, data);
            Mensagens.info(this, "Devolução registrada.");
            limparFormulario();
            recarregar();
        });
        chkSomenteEmUso = new JCheckBox("Mostrar só ferramentas em uso");
        chkSomenteEmUso.addActionListener(e -> recarregar());
        painelBotoes.add(chkSomenteEmUso);
    }

    @Override
    protected Object[] paraLinha(Emprestimo e) {
        return new Object[]{
                e.getId(),
                e.getFerramenta().getNome(),
                e.getFuncionario().getNome(),
                e.getFuncionario().getFuncao(),
                Datas.formatar(e.getDataRetirada()),
                Datas.formatar(e.getDataDevolucao()),
                e.getSituacao()
        };
    }

    @Override
    protected JPanel criarFormulario() {
        cbFerramenta = new JComboBox<>();
        cbFuncionario = new JComboBox<>();
        txtRetirada = campoData();
        txtDevolucao = campoData();

        JPanel form = novoFormulario("Retirada / devolução");
        adicionarCampo(form, 0, "Ferramenta:", cbFerramenta);
        adicionarCampo(form, 1, "Funcionário:", cbFuncionario);
        adicionarCampo(form, 2, "Data da retirada:", txtRetirada);
        adicionarCampo(form, 3, "Data da devolução:", txtDevolucao);
        return form;
    }

    @Override
    protected void preencherFormulario(Emprestimo e) {
        selecionarPorId(cbFerramenta, e.getFerramenta().getId());
        selecionarPorId(cbFuncionario, e.getFuncionario().getId());
        txtRetirada.setText(Datas.formatar(e.getDataRetirada()));
        txtDevolucao.setValue(null);
        txtDevolucao.setText(Datas.formatar(e.getDataDevolucao()));
    }

    @Override
    protected void limparFormulario() {
        cbFerramenta.setSelectedIndex(cbFerramenta.getItemCount() > 0 ? 0 : -1);
        cbFuncionario.setSelectedIndex(cbFuncionario.getItemCount() > 0 ? 0 : -1);
        txtRetirada.setText(Datas.hoje());
        txtDevolucao.setValue(null);
    }

    @Override
    protected List<Emprestimo> carregarDados() throws DAOException {
        // atualiza as listas de ferramentas e funcionários (podem ter sido cadastrados em outra aba)
        cbFerramenta.setModel(new DefaultComboBoxModel<>(
                ferramentaService.listarTodas().toArray(new Ferramenta[0])));
        cbFuncionario.setModel(new DefaultComboBoxModel<>(
                funcionarioService.listarTodos().toArray(new Funcionario[0])));
        limparFormulario();
        return chkSomenteEmUso.isSelected() ? service.listarEmAberto() : service.listarTodos();
    }

    @Override
    protected void incluir() throws RegraNegocioException, DAOException {
        service.registrarRetirada(
                (Ferramenta) cbFerramenta.getSelectedItem(),
                (Funcionario) cbFuncionario.getSelectedItem(),
                Datas.converter(txtRetirada.getText()));
        Mensagens.info(this, "Retirada registrada.");
    }

    @Override
    protected void alterar(Emprestimo selecionado) throws RegraNegocioException, DAOException {
        Emprestimo alterado = new Emprestimo(
                selecionado.getId(),
                (Ferramenta) cbFerramenta.getSelectedItem(),
                (Funcionario) cbFuncionario.getSelectedItem(),
                Datas.converter(txtRetirada.getText()),
                Datas.converter(txtDevolucao.getText()));
        service.alterar(alterado);
        Mensagens.info(this, "Empréstimo alterado.");
    }

    @Override
    protected void excluir(Emprestimo selecionado) throws DAOException {
        service.excluir(selecionado.getId());
    }

    // ---------- auxiliares ----------

    private static JFormattedTextField campoData() {
        try {
            MaskFormatter mascara = new MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(mascara);
            campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
            campo.setColumns(10);
            return campo;
        } catch (ParseException e) {
            // a máscara é fixa, então isso não deveria acontecer
            throw new IllegalStateException("Máscara de data inválida", e);
        }
    }

    private static void selecionarPorId(JComboBox<?> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            int itemId = item instanceof Ferramenta f ? f.getId()
                    : item instanceof Funcionario fu ? fu.getId() : -1;
            if (itemId == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
