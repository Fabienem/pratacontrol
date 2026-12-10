package visao;

import dao.ClienteDAO;
import dao.JoiaDAO;
import dao.VendaDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import modelo.Cliente;
import modelo.Joia;
import modelo.Venda;

public class TelaVendas extends JDialog {

    private final TelaPrincipal telaPrincipal;
    private final ClienteDAO clienteDAO;
    private final JoiaDAO joiaDAO;
    private final VendaDAO vendaDAO;
    private final JComboBox<Cliente> cbClientes;
    private final JComboBox<Joia> cbJoias;
    private final JSpinner spQuantidade;
    private final JLabel lblSubtotal;
    private final JLabel lblStatusEstoque;
    private final DefaultTableModel modeloTabela;

    public TelaVendas(TelaPrincipal parent) {
        super(parent, "Registro de Vendas e Garantia", true);
        this.telaPrincipal = parent;
        this.clienteDAO = new ClienteDAO();
        this.joiaDAO = new JoiaDAO();
        this.vendaDAO = new VendaDAO();

        setSize(800, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(TelaPrincipal.COR_FUNDO);

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBackground(TelaPrincipal.COR_CARD);
        painelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Nova Venda"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbClientes = new JComboBox<>();
        cbJoias = new JComboBox<>();
        spQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        lblSubtotal = new JLabel("R$ 0,00");
        lblSubtotal.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSubtotal.setForeground(TelaPrincipal.COR_SUCESSO);

        lblStatusEstoque = new JLabel("");
        lblStatusEstoque.setFont(new Font("SansSerif", Font.BOLD, 12));

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(criarRotulo("Cliente:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        painelForm.add(cbClientes, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        painelForm.add(criarRotulo("Joia:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        painelForm.add(cbJoias, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(criarRotulo("Quantidade:"), gbc);
        gbc.gridx = 1;
        painelForm.add(spQuantidade, gbc);

        gbc.gridx = 2;
        painelForm.add(criarRotulo("Subtotal Estimado:"), gbc);
        gbc.gridx = 3;
        painelForm.add(lblSubtotal, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        painelForm.add(lblStatusEstoque, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.setBackground(TelaPrincipal.COR_CARD);
        JButton btnFinalizar = criarBotaoDestaque("Finalizar Venda e Gerar Garantia");
        btnFinalizar.addActionListener(e -> finalizarVenda());
        painelBotoes.add(btnFinalizar);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
                new Object[]{"Cliente", "Joia", "Qtd", "Valor Total (R$)", "Cód. Garantia"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(modeloTabela);
        tabela.setBackground(TelaPrincipal.COR_CARD);
        tabela.setForeground(TelaPrincipal.COR_TEXTO);
        tabela.getTableHeader().setBackground(TelaPrincipal.COR_PRINCIPAL);
        tabela.getTableHeader().setForeground(TelaPrincipal.COR_FUNDO);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(TelaPrincipal.COR_CARD);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Histórico de Vendas"
        ));
        add(scroll, BorderLayout.CENTER);

        JPanel painelSul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelSul.setBackground(TelaPrincipal.COR_FUNDO);
        JButton btnVoltar = criarBotaoSecundario("Voltar ao Menu");
        btnVoltar.addActionListener(e -> dispose());
        painelSul.add(btnVoltar);
        add(painelSul, BorderLayout.SOUTH);

        cbJoias.addActionListener(e -> atualizarSubtotal());
        spQuantidade.addChangeListener(e -> atualizarSubtotal());

        carregarCombos();
        atualizarTabela();
    }

    private JLabel criarRotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setForeground(TelaPrincipal.COR_TEXTO);
        return rotulo;
    }

    private JButton criarBotaoDestaque(String texto) {
        JButton botao = new JButton(texto);
        botao.setUI(new BasicButtonUI());
        botao.setFocusPainted(false);
        botao.setBackground(TelaPrincipal.COR_DESTAQUE);
        botao.setForeground(TelaPrincipal.COR_FUNDO);
        botao.setOpaque(true);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_PRINCIPAL, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        return botao;
    }

    private JButton criarBotaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setUI(new BasicButtonUI());
        botao.setFocusPainted(false);
        botao.setBackground(TelaPrincipal.COR_FUNDO);
        botao.setForeground(TelaPrincipal.COR_TEXTO);
        botao.setOpaque(true);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        return botao;
    }

    private void carregarCombos() {
        cbClientes.removeAllItems();
        for (Cliente c : clienteDAO.listar()) {
            cbClientes.addItem(c);
        }

        cbJoias.removeAllItems();
        for (Joia j : joiaDAO.listar()) {
            cbJoias.addItem(j);
        }

        atualizarSubtotal();
    }

    private void atualizarSubtotal() {
        Joia joiaSelecionada = (Joia) cbJoias.getSelectedItem();
        if (joiaSelecionada == null) {
            lblSubtotal.setText("R$ 0,00");
            lblStatusEstoque.setText("");
            return;
        }
        int qtd = (Integer) spQuantidade.getValue();
        double subtotal = joiaSelecionada.getPreco() * qtd;
        lblSubtotal.setText(String.format("R$ %.2f", subtotal));

        int disp = joiaSelecionada.getEstoque();
        if (disp <= 2) {
            lblStatusEstoque.setForeground(TelaPrincipal.COR_ALERTA);
            lblStatusEstoque.setText("ALERTA DE ESTOQUE CRÍTICO: Apenas " + disp + " unidade(s) disponível(is).");
        } else {
            lblStatusEstoque.setForeground(TelaPrincipal.COR_SUCESSO);
            lblStatusEstoque.setText("Estoque disponível: " + disp + " unidade(s).");
        }
    }

    private void finalizarVenda() {
        Cliente cliente = (Cliente) cbClientes.getSelectedItem();
        Joia joia = (Joia) cbJoias.getSelectedItem();
        int qtd = (Integer) spQuantidade.getValue();

        if (cliente == null || joia == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente e uma joia para realizar a venda.",
                    "Dados Incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Venda venda = new Venda(cliente, joia, qtd);
        if (venda.realizarVenda()) {
            if (!vendaDAO.registrarVenda(venda)) {
                JOptionPane.showMessageDialog(this,
                        "Não foi possível salvar a venda no banco de dados.",
                        "Erro ao Salvar", JOptionPane.ERROR_MESSAGE);
                return;
            }

            atualizarTabela();
            carregarCombos();
            if (telaPrincipal != null) {
                telaPrincipal.atualizarResumo();
            }

            String detalhes = "<b>Cliente:</b> " + cliente.getNome() + "<br>"
                    + "<b>Peça:</b> " + joia.getNome() + " (" + qtd + " un.)<br>"
                    + "<b>Valor Total:</b> R$ " + String.format("%.2f", venda.getValorTotal()) + "<br>"
                    + "<b>Certificado de Garantia:</b> " + venda.getCodigoGarantia();

            TelaConfirmacao confirmacao = new TelaConfirmacao(
                    this,
                    "Venda Concluída e Garantia Gerada",
                    "Baixa de estoque realizada e certificado emitido.",
                    detalhes,
                    "Registrar Nova Venda"
            );
            confirmacao.setVisible(true);
            if (confirmacao.isVoltarAoMenu()) {
                dispose();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Estoque insuficiente para esta quantidade. Disponível: " + joia.getEstoque() + " unidade(s).",
                    "Alerta de Estoque Insuficiente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Venda> vendas = vendaDAO.listar();
        for (Venda v : vendas) {
            modeloTabela.addRow(new Object[]{
                v.getCliente().getNome(),
                v.getJoia().getNome(),
                v.getQuantidade(),
                String.format("%.2f", v.getValorTotal()),
                v.getCodigoGarantia()
            });
        }
    }
}