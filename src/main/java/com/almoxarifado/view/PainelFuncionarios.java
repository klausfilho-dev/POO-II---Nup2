package com.almoxarifado.view;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.model.Funcionario;
import com.almoxarifado.service.FuncionarioService;
import com.almoxarifado.util.Mensagens;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.util.List;

/**
 * Tela de cadastro de funcionários (inclusão, alteração, exclusão e consulta).
 */
public class PainelFuncionarios extends PainelCrud<Funcionario> {

    private static final String[] COLUNAS = {"ID", "Nome", "Matrícula", "Função"};

    private final FuncionarioService service = new FuncionarioService();

    private JTextField txtNome;
    private JTextField txtMatricula;
    private JComboBox<String> cbFuncao;

    public PainelFuncionarios() {
        super();
        montarTela();
    }

    @Override
    protected String[] getColunas() {
        return COLUNAS;
    }

    @Override
    protected Object[] paraLinha(Funcionario f) {
        return new Object[]{f.getId(), f.getNome(), f.getMatricula(), f.getFuncao()};
    }

    @Override
    protected JPanel criarFormulario() {
        txtNome = new JTextField(25);
        txtMatricula = new JTextField(10);
        cbFuncao = new JComboBox<>(Funcionario.FUNCOES);
        cbFuncao.setEditable(true); // permite digitar uma função que não está na lista

        JPanel form = novoFormulario("Dados do funcionário");
        adicionarCampo(form, 0, "Nome:", txtNome);
        adicionarCampo(form, 1, "Matrícula:", txtMatricula);
        adicionarCampo(form, 2, "Função:", cbFuncao);
        return form;
    }

    @Override
    protected void preencherFormulario(Funcionario f) {
        txtNome.setText(f.getNome());
        txtMatricula.setText(f.getMatricula());
        cbFuncao.setSelectedItem(f.getFuncao());
    }

    @Override
    protected void limparFormulario() {
        txtNome.setText("");
        txtMatricula.setText("");
        cbFuncao.setSelectedIndex(0);
        txtNome.requestFocus();
    }

    @Override
    protected List<Funcionario> carregarDados() throws DAOException {
        return service.listarTodos();
    }

    @Override
    protected void incluir() throws RegraNegocioException, DAOException {
        service.salvar(lerFormulario(0));
        Mensagens.info(this, "Funcionário incluído.");
    }

    @Override
    protected void alterar(Funcionario selecionado) throws RegraNegocioException, DAOException {
        service.salvar(lerFormulario(selecionado.getId()));
        Mensagens.info(this, "Funcionário alterado.");
    }

    @Override
    protected void excluir(Funcionario selecionado) throws RegraNegocioException, DAOException {
        service.excluir(selecionado.getId());
    }

    private Funcionario lerFormulario(int id) {
        Object funcao = cbFuncao.getEditor().getItem();
        return new Funcionario(id,
                txtNome.getText().trim(),
                txtMatricula.getText().trim(),
                funcao == null ? "" : funcao.toString().trim());
    }
}
