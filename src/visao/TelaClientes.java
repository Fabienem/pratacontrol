package visao;

import dao.ClienteDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import modelo.Cliente;

public class TelaClientes extends JDialog {

    private final TelaPrincipal telaPrincipal;
    private final ClienteDAO clienteDAO;
    private final JTextField txtNome;
    private final JTextField txtCpf;
    private final JTextField txtTelefone;
    private final JTable tabela;
    private final DefaultTableModel modeloTabela;
    private final JButton btnSalvar;
    private String cpfEmEdicao;

    public TelaClientes(TelaPrincipal parent) {
        super(parent, "Gerenciamento de Clientes", true);
        this.telaPrincipal = parent;
        this.clienteDAO = new ClienteDAO();
        this.cpfEmEdicao = null;

        setSize(700, 480);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(TelaPrincipal.COR_FUNDO);

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBackground(TelaPrincipal.COR_CARD);
        painelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Cadastro e Edição de Cliente"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome = new JTextField(22);
        txtCpf = new JTextField(14);
        txtTelefone = new JTextField(14);

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(criarRotulo("Nome Completo:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        painelForm.add(txtNome, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        painelForm.add(criarRotulo("CPF:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtCpf, gbc);

        gbc.gridx = 2;
        painelForm.add(criarRotulo("Telefone:"), gbc);
        gbc.gridx = 3;
        painelForm.add(txtTelefone, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.setBackground(TelaPrincipal.COR_CARD);

        JButton btnLimpar = criarBotaoSecundario("Limpar");
        btnSalvar = criarBotaoDestaque("Salvar Cliente");

        btnLimpar.addActionListener(e -> limparCampos());
        btnSalvar.addActionListener(e -> salvarOuAtualizarCliente());

        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"Nome", "CPF", "Telefone"}, 0) {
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
                    carregarClienteSelecionado();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.getViewport().setBackground(TelaPrincipal.COR_CARD);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Clientes Cadastrados"
        ));
        add(scroll, BorderLayout.CENTER);

        JPanel painelSul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelSul.setBackground(TelaPrincipal.COR_FUNDO);
        JButton btnEditar = criarBotaoSecundario("Editar Selecionado");
        JButton btnVoltar = criarBotaoSecundario("Voltar ao Menu");
        btnEditar.addActionListener(e -> carregarClienteSelecionado());
        btnVoltar.addActionListener(e -> dispose());
        painelSul.add(btnEditar);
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

    private void carregarClienteSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para editar.",
                    "Seleção Necessária", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nome = String.valueOf(modeloTabela.getValueAt(linha, 0));
        String cpf = String.valueOf(modeloTabela.getValueAt(linha, 1));
        String telefone = String.valueOf(modeloTabela.getValueAt(linha, 2));

        this.cpfEmEdicao = cpf;
        txtNome.setText(nome);
        txtCpf.setText(cpf);
        txtTelefone.setText(telefone);
        btnSalvar.setText("Salvar Alteração");
        txtNome.requestFocus();
    }

    private void salvarOuAtualizarCliente() {
        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        String telefone = txtTelefone.getText().trim();

        if (nome.isEmpty() || cpf.isEmpty() || telefone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos do cliente.",
                    "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente dadosCliente = new Cliente(nome, cpf, telefone);

        if (cpfEmEdicao == null) {
            if (clienteDAO.buscarIdPorCpf(cpf) != -1) {
                JOptionPane.showMessageDialog(this, "Já existe um cliente cadastrado com este CPF.",
                        "CPF Duplicado", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!clienteDAO.inserir(dadosCliente)) {
                JOptionPane.showMessageDialog(this, "Não foi possível salvar o cliente no banco de dados.",
                        "Erro ao Salvar", JOptionPane.ERROR_MESSAGE);
                return;
            }

            atualizarTabela();
            telaPrincipal.atualizarResumo();
            limparCampos();

            String detalhes = "<b>Cliente:</b> " + dadosCliente.getNome() + "<br>"
                    + "<b>CPF:</b> " + dadosCliente.getCpf() + "<br>"
                    + "<b>Telefone:</b> " + dadosCliente.getTelefone();

            TelaConfirmacao confirmacao = new TelaConfirmacao(
                    this,
                    "Cliente Cadastrado com Sucesso",
                    "Registro incluído na base de clientes da loja.",
                    detalhes,
                    "Cadastrar Novo Cliente"
            );
            confirmacao.setVisible(true);
            if (confirmacao.isVoltarAoMenu()) {
                dispose();
            }
        } else {
            if (!cpf.equals(cpfEmEdicao) && clienteDAO.buscarIdPorCpf(cpf) != -1) {
                JOptionPane.showMessageDialog(this, "Já existe outro cliente cadastrado com este CPF.",
                        "CPF Duplicado", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!clienteDAO.atualizar(cpfEmEdicao, dadosCliente)) {
                JOptionPane.showMessageDialog(this, "Não foi possível atualizar o cliente no banco de dados.",
                        "Erro ao Atualizar", JOptionPane.ERROR_MESSAGE);
                return;
            }

            atualizarTabela();
            telaPrincipal.atualizarResumo();
            limparCampos();

            JOptionPane.showMessageDialog(this, "Dados do cliente atualizados com sucesso.",
                    "Cliente Atualizado", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void limparCampos() {
        this.cpfEmEdicao = null;
        btnSalvar.setText("Salvar Cliente");
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        tabela.clearSelection();
        txtNome.requestFocus();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Cliente> clientes = clienteDAO.listar();
        for (Cliente c : clientes) {
            modeloTabela.addRow(new Object[]{c.getNome(), c.getCpf(), c.getTelefone()});
        }
    }
}