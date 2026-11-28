package com.almoxarifado.view;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.exception.RegraNegocioException;
import com.almoxarifado.model.Ferramenta;
import com.almoxarifado.service.FerramentaService;
import com.almoxarifado.util.Mensagens;

import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.util.List;

/**
 * Tela de cadastro de ferramentas (inclusão, alteração, exclusão e consulta).
 */
public class PainelFerramentas extends PainelCrud<Ferramenta> {

    private static final String[] COLUNAS = {"ID", "Nome", "Descrição", "Total", "Em uso", "Disponível"};

    private final FerramentaService service = new FerramentaService();

    private JTextField txtNome;
    private JTextField txtDescricao;
    private JSpinner spnQuantidade;

    public PainelFerramentas() {
        super();
        montarTela();
    }

    @Override
    protected String[] getColunas() {
        return COLUNAS;
    }

    @Override
    protected Object[] paraLinha(Ferramenta f) {
        return new Object[]{
                f.getId(), f.getNome(), f.getDescricao(),
                f.getQuantidadeTotal(), f.getQuantidadeEmUso(), f.getQuantidadeDisponivel()
        };
    }

    @Override
    protected JPanel criarFormulario() {
        txtNome = new JTextField(25);
        txtDescricao = new JTextField(25);
        spnQuantidade = new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));

        JPanel form = novoFormulario("Dados da ferramenta");
        adicionarCampo(form, 0, "Nome:", txtNome);
        adicionarCampo(form, 1, "Descrição:", txtDescricao);
        adicionarCampo(form, 2, "Quantidade total:", spnQuantidade);
        return form;
    }

    @Override
    protected void preencherFormulario(Ferramenta f) {
        txtNome.setText(f.getNome());
        txtDescricao.setText(f.getDescricao());
        spnQuantidade.setValue(f.getQuantidadeTotal());
    }

    @Override
    protected void limparFormulario() {
        txtNome.setText("");
        txtDescricao.setText("");
        spnQuantidade.setValue(1);
        txtNome.requestFocus();
    }

    @Override
    protected List<Ferramenta> carregarDados() throws DAOException {
        return service.listarTodas();
    }

    @Override
    protected void incluir() throws RegraNegocioException, DAOException {
        service.salvar(lerFormulario(0));
        Mensagens.info(this, "Ferramenta incluída.");
    }

    @Override
    protected void alterar(Ferramenta selecionada) throws RegraNegocioException, DAOException {
        service.salvar(lerFormulario(selecionada.getId()));
        Mensagens.info(this, "Ferramenta alterada.");
    }

    @Override
    protected void excluir(Ferramenta selecionada) throws RegraNegocioException, DAOException {
        service.excluir(selecionada.getId());
    }

    private Ferramenta lerFormulario(int id) {
        Ferramenta f = new Ferramenta();
        f.setId(id);
        f.setNome(txtNome.getText().trim());
        f.setDescricao(txtDescricao.getText().trim());
        f.setQuantidadeTotal((Integer) spnQuantidade.getValue());
        return f;
    }
}
