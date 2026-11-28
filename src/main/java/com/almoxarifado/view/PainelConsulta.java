package com.almoxarifado.view;

import com.almoxarifado.exception.DAOException;
import com.almoxarifado.model.Emprestimo;
import com.almoxarifado.model.Ferramenta;
import com.almoxarifado.service.EmprestimoService;
import com.almoxarifado.service.FerramentaService;
import com.almoxarifado.util.Datas;
import com.almoxarifado.util.Mensagens;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Consulta para o gestor:
 * - quais ferramentas estão disponíveis
 * - quem está usando as ferramentas que estão em uso
 */
public class PainelConsulta extends JPanel {

    private static final String FILTRO_TODAS = "Todas";
    private static final String FILTRO_DISPONIVEIS = "Só disponíveis";
    private static final String FILTRO_EM_USO = "Só com unidades em uso";

    private final FerramentaService ferramentaService = new FerramentaService();
    private final EmprestimoService emprestimoService = new EmprestimoService();

    private final JTextField txtBusca = new JTextField(15);
    private final JComboBox<String> cbFiltro =
            new JComboBox<>(new String[]{FILTRO_TODAS, FILTRO_DISPONIVEIS, FILTRO_EM_USO});
    private final JLabel lblResumo = new JLabel(" ");

    private final DefaultTableModel modeloFerramentas = criarModelo(
            "Ferramenta", "Descrição", "Total", "Em uso", "Disponível");
    private final DefaultTableModel modeloEmUso = criarModelo(
            "Funcionário", "Ferramenta", "Retirada em", "Dias com a ferramenta");

    public PainelConsulta() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.addActionListener(e -> recarregar());
        txtBusca.addActionListener(e -> recarregar()); // Enter no campo também consulta
        cbFiltro.addActionListener(e -> recarregar());

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Nome da ferramenta:"));
        filtros.add(txtBusca);
        filtros.add(new JLabel("Mostrar:"));
        filtros.add(cbFiltro);
        filtros.add(btnConsultar);

        lblResumo.setFont(lblResumo.getFont().deriveFont(Font.BOLD, 13f));
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(filtros, BorderLayout.NORTH);
        topo.add(lblResumo, BorderLayout.SOUTH);

        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                comTitulo("Ferramentas do almoxarifado", new JTable(modeloFerramentas)),
                comTitulo("Quem está usando as ferramentas agora", new JTable(modeloEmUso)));
        divisao.setResizeWeight(0.5);

        add(topo, BorderLayout.NORTH);
        add(divisao, BorderLayout.CENTER);
    }

    public void recarregar() {
        try {
            carregarFerramentas();
            carregarEmUso();
        } catch (DAOException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void carregarFerramentas() throws DAOException {
        List<Ferramenta> ferramentas = ferramentaService.buscarPorNome(txtBusca.getText());
        String filtro = (String) cbFiltro.getSelectedItem();

        modeloFerramentas.setRowCount(0);
        for (Ferramenta f : ferramentas) {
            boolean mostrar = switch (filtro) {
                case FILTRO_DISPONIVEIS -> f.isDisponivel();
                case FILTRO_EM_USO -> f.getQuantidadeEmUso() > 0;
                default -> true;
            };
            if (mostrar) {
                modeloFerramentas.addRow(new Object[]{
                        f.getNome(), f.getDescricao(), f.getQuantidadeTotal(),
                        f.getQuantidadeEmUso(), f.getQuantidadeDisponivel()});
            }
        }
    }

    private void carregarEmUso() throws DAOException {
        // Map<funcionário, lista de empréstimos dele> (Collections Framework)
        Map<String, List<Emprestimo>> porFuncionario = emprestimoService.emUsoPorFuncionario();

        modeloEmUso.setRowCount(0);
        int totalUnidades = 0;
        for (Map.Entry<String, List<Emprestimo>> entrada : porFuncionario.entrySet()) {
            for (Emprestimo emp : entrada.getValue()) {
                long dias = ChronoUnit.DAYS.between(emp.getDataRetirada(), LocalDate.now());
                modeloEmUso.addRow(new Object[]{
                        entrada.getKey(),
                        emp.getFerramenta().getNome(),
                        Datas.formatar(emp.getDataRetirada()),
                        dias});
                totalUnidades++;
            }
        }
        lblResumo.setText("  " + totalUnidades + " unidade(s) em uso por "
                + porFuncionario.size() + " funcionário(s).");
    }

    private static DefaultTableModel criarModelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private static JScrollPane comTitulo(String titulo, JTable tabela) {
        tabela.setRowHeight(24);
        tabela.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder(titulo));
        return scroll;
    }
}
