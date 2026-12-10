package visao;

import dao.JoiaDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Joia;

public class TelaJoias extends JDialog {

    private final TelaPrincipal telaPrincipal;
    private final JoiaDAO joiaDAO;
    private final JTextField txtNome;
    private final JComboBox<String> cbTipoPrata;
    private final JTextField txtTamanho;
    private final JTextField txtPeso;
    private final JTextField txtPrecoGrama;
    private final JTextField txtTaxaFeitio;
    private final JTextField txtEstoque;
    private final JLabel lblPrecoCalculado;
    private final JButton btnSalvar;
    private final DefaultTableModel modeloTabela;
    private final JTable tabela;
    private List<Joia> joiasCarregadas = new ArrayList<>();
    private Joia joiaEmEdicao;

    public TelaJoias(TelaPrincipal parent) {
        super(parent, "Gerenciamento de Joias", true);
        this.telaPrincipal = parent;
        this.joiaDAO = new JoiaDAO();
        this.joiaEmEdicao = null;

        setSize(780, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(TelaPrincipal.COR_FUNDO);

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBackground(TelaPrincipal.COR_CARD);
        painelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Cadastro e Edição de Joia"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome = new JTextField(18);
        cbTipoPrata = new JComboBox<>(new String[]{"Prata 925", "Prata 950"});
        txtTamanho = new JTextField(8);
        txtPeso = new JTextField(8);
        txtPrecoGrama = new JTextField("18.50", 8);
        txtTaxaFeitio = new JTextField("35.00", 8);
        txtEstoque = new JTextField(6);
        lblPrecoCalculado = new JLabel("R$ 0,00");
        lblPrecoCalculado.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPrecoCalculado.setForeground(TelaPrincipal.COR_SUCESSO);

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(criarRotulo("Nome da Joia:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        painelForm.add(txtNome, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 4;
        painelForm.add(criarRotulo("Tipo de Prata:"), gbc);
        gbc.gridx = 5;
        painelForm.add(cbTipoPrata, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painelForm.add(criarRotulo("Tamanho:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtTamanho, gbc);

        gbc.gridx = 2;
        painelForm.add(criarRotulo("Peso (g):"), gbc);
        gbc.gridx = 3;
        painelForm.add(txtPeso, gbc);

        gbc.gridx = 4;
        painelForm.add(criarRotulo("Estoque:"), gbc);
        gbc.gridx = 5;
        painelForm.add(txtEstoque, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(criarRotulo("Preço/Grama (R$):"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtPrecoGrama, gbc);

        gbc.gridx = 2;
        painelForm.add(criarRotulo("Taxa Feitio (R$):"), gbc);
        gbc.gridx = 3;
        painelForm.add(txtTaxaFeitio, gbc);

        gbc.gridx = 4;
        painelForm.add(criarRotulo("Preço Final:"), gbc);
        gbc.gridx = 5;
        painelForm.add(lblPrecoCalculado, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.setBackground(TelaPrincipal.COR_CARD);

        JButton btnCalcular = criarBotaoSecundario("Simular Preço");
        btnSalvar = criarBotaoDestaque("Salvar Joia");
        JButton btnLimpar = criarBotaoSecundario("Limpar");

        btnCalcular.addActionListener(e -> simularPreco());
        btnSalvar.addActionListener(e -> salvarOuAtualizarJoia());
        btnLimpar.addActionListener(e -> limparCampos());

        painelBotoes.add(btnCalcular);
        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 6;
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
                new Object[]{"Nome", "Tipo Prata", "Tamanho", "Peso (g)", "Preço (R$)", "Estoque", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.setBackground(TelaPrincipal.COR_CARD);
        tabela.setForeground(TelaPrincipal.COR_TEXTO);
        tabela.getTableHeader().setBackground(TelaPrincipal.COR_PRINCIPAL);
        tabela.getTableHeader().setForeground(TelaPrincipal.COR_FUNDO);

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    carregarJoiaSelecionada();
                }
            }
        });

        tabela.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = String.valueOf(value);
                if (status.contains("CRÍTICO")) {
                    c.setForeground(TelaPrincipal.COR_ALERTA);
                } else {
                    c.setForeground(TelaPrincipal.COR_SUCESSO);
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(TelaPrincipal.COR_CARD);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Catálogo de Joias Cadastradas"
        ));
        add(scroll, BorderLayout.CENTER);

        JPanel painelSul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelSul.setBackground(TelaPrincipal.COR_FUNDO);

        JButton btnEditar = criarBotaoSecundario("Editar Selecionada");
        JButton btnExcluir = criarBotaoSecundario("Excluir Selecionada");
        JButton btnVoltar = criarBotaoSecundario("Voltar ao Menu");

        btnEditar.addActionListener(e -> carregarJoiaSelecionada());
        btnExcluir.addActionListener(e -> excluirJoiaSelecionada());
        btnVoltar.addActionListener(e -> dispose());

        painelSul.add(btnEditar);
        painelSul.add(btnExcluir);
        painelSul.add(btnVoltar);
        add(painelSul, BorderLayout.SOUTH);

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

    private void simularPreco() {
        try {
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            double precoGrama = Double.parseDouble(txtPrecoGrama.getText().trim().replace(",", "."));
            double taxa = Double.parseDouble(txtTaxaFeitio.getText().trim().replace(",", "."));

            if (peso <= 0 || precoGrama < 0 || taxa < 0) {
                JOptionPane.showMessageDialog(this, "Informe valores positivos para peso, grama e feitio.",
                        "Validação", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double total = (peso * precoGrama) + taxa;
            lblPrecoCalculado.setText(String.format("R$ %.2f", total));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Preencha Peso, Preço/Grama e Taxa de Feitio com números válidos.",
                    "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarJoiaSelecionada() {
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada < 0 || linhaSelecionada >= joiasCarregadas.size()) {
            JOptionPane.showMessageDialog(this, "Selecione uma joia na tabela para editar.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Joia selecionada = joiasCarregadas.get(linhaSelecionada);
        this.joiaEmEdicao = selecionada;

        txtNome.setText(selecionada.getNome());
        cbTipoPrata.setSelectedItem(selecionada.getTipoPrata());
        txtTamanho.setText(selecionada.getTamanho());
        txtPeso.setText(String.format(java.util.Locale.US, "%.2f", selecionada.getPesoGramas()));
        txtEstoque.setText(String.valueOf(selecionada.getEstoque()));
        lblPrecoCalculado.setText(String.format("R$ %.2f", selecionada.getPreco()));

        try {
            double taxa = Double.parseDouble(txtTaxaFeitio.getText().trim().replace(",", "."));
            if (selecionada.getPesoGramas() > 0) {
                double gramaEstimada = Math.max(0.0, (selecionada.getPreco() - taxa) / selecionada.getPesoGramas());
                txtPrecoGrama.setText(String.format(java.util.Locale.US, "%.2f", gramaEstimada));
            }
        } catch (NumberFormatException ignored) {
        }

        btnSalvar.setText("Salvar Alteração");
        txtNome.requestFocus();
    }

    private void salvarOuAtualizarJoia() {
        String nome = txtNome.getText().trim();
        String tipo = (String) cbTipoPrata.getSelectedItem();
        String tamanho = txtTamanho.getText().trim();

        if (nome.isEmpty() || tamanho.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o nome e o tamanho da joia.",
                    "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            double precoGrama = Double.parseDouble(txtPrecoGrama.getText().trim().replace(",", "."));
            double taxa = Double.parseDouble(txtTaxaFeitio.getText().trim().replace(",", "."));
            int estoque = Integer.parseInt(txtEstoque.getText().trim());

            if (peso <= 0 || estoque < 0) {
                JOptionPane.showMessageDialog(this, "O peso deve ser maior que zero e o estoque não pode ser negativo.",
                        "Validação", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double precoCalculado = (peso * precoGrama) + taxa;

            if (joiaEmEdicao == null) {
                Joia novaJoia = new Joia(nome, tipo, tamanho, peso, estoque);
                novaJoia.calcularPrecoPorPeso(precoGrama, taxa);

                if (!joiaDAO.inserir(novaJoia)) {
                    JOptionPane.showMessageDialog(this, "Não foi possível salvar a joia no banco de dados.",
                            "Erro ao Salvar", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                atualizarTabela();
                if (telaPrincipal != null) {
                    telaPrincipal.atualizarResumo();
                }
                limparCampos();

                String detalhes = "<b>Peça:</b> " + novaJoia.getNome() + "<br>"
                        + "<b>Material:</b> " + novaJoia.getTipoPrata() + " &nbsp;|&nbsp; <b>Tamanho:</b> " + novaJoia.getTamanho() + "<br>"
                        + "<b>Preço Final:</b> R$ " + String.format("%.2f", novaJoia.getPreco()) + "<br>"
                        + "<b>Estoque Registrado:</b> " + novaJoia.getEstoque() + " unidade(s)";

                TelaConfirmacao confirmacao = new TelaConfirmacao(
                        this,
                        "Joia Cadastrada com Sucesso",
                        "Item adicionado ao catálogo e saldo de estoque atualizado.",
                        detalhes,
                        "Cadastrar Nova Joia"
                );
                confirmacao.setVisible(true);
                if (confirmacao.isVoltarAoMenu()) {
                    dispose();
                }
            } else {
                Joia joiaAtualizada = new Joia(nome, tipo, tamanho, peso, precoCalculado, estoque);
                joiaAtualizada.setId(joiaEmEdicao.getId());

                if (!joiaDAO.atualizar(joiaAtualizada)) {
                    JOptionPane.showMessageDialog(this, "Não foi possível atualizar a joia no banco de dados.",
                            "Erro ao Atualizar", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                atualizarTabela();
                if (telaPrincipal != null) {
                    telaPrincipal.atualizarResumo();
                }
                limparCampos();

                JOptionPane.showMessageDialog(this, "Dados da joia atualizados com sucesso.",
                        "Joia Atualizada", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifique os campos numéricos (Peso, Preço/Grama, Taxa e Estoque).",
                    "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirJoiaSelecionada() {
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada < 0 || linhaSelecionada >= joiasCarregadas.size()) {
            JOptionPane.showMessageDialog(this, "Selecione uma joia na tabela para excluir.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Joia selecionada = joiasCarregadas.get(linhaSelecionada);
        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir \"" + selecionada.getNome() + "\" do catálogo?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        if (!joiaDAO.excluir(selecionada.getId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível excluir a joia. Verifique se ela possui vendas registradas.",
                    "Erro ao Excluir",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (joiaEmEdicao != null && joiaEmEdicao.getId() == selecionada.getId()) {
            limparCampos();
        }

        atualizarTabela();
        if (telaPrincipal != null) {
            telaPrincipal.atualizarResumo();
        }
        JOptionPane.showMessageDialog(this, "Joia excluída com sucesso.");
    }

    private void limparCampos() {
        this.joiaEmEdicao = null;
        btnSalvar.setText("Salvar Joia");
        txtNome.setText("");
        txtTamanho.setText("");
        txtPeso.setText("");
        txtEstoque.setText("");
        lblPrecoCalculado.setText("R$ 0,00");
        tabela.clearSelection();
        txtNome.requestFocus();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        joiasCarregadas = joiaDAO.listar();
        for (Joia j : joiasCarregadas) {
            String status = j.getEstoque() <= 2 ? "ESTOQUE CRÍTICO" : "DISPONÍVEL";
            modeloTabela.addRow(new Object[]{
                j.getNome(),
                j.getTipoPrata(),
                j.getTamanho(),
                String.format("%.2f", j.getPesoGramas()),
                String.format("%.2f", j.getPreco()),
                j.getEstoque(),
                status
            });
        }
    }
}