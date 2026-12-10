package visao;

import dao.UsuarioDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import modelo.Usuario;

public class TelaUsuarios extends JDialog {

    private final UsuarioDAO usuarioDAO;
    private final JTextField txtLogin;
    private final JPasswordField txtSenha;
    private final JComboBox<String> cbPerfil;
    private final JCheckBox chkAtivo;
    private final DefaultTableModel modeloTabela;

    public TelaUsuarios(TelaPrincipal parent) {
        super(parent, "Gerenciamento de Usuários", true);
        this.usuarioDAO = new UsuarioDAO();

        setSize(680, 440);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(TelaPrincipal.COR_FUNDO);

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBackground(TelaPrincipal.COR_CARD);
        painelForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                "Cadastrar Novo Usuário"
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtLogin = new JTextField(16);
        txtSenha = new JPasswordField(16);
        cbPerfil = new JComboBox<>(new String[]{"Operador", "Administrador"});
        chkAtivo = new JCheckBox("Usuário ativo", true);
        chkAtivo.setBackground(TelaPrincipal.COR_CARD);
        chkAtivo.setForeground(TelaPrincipal.COR_TEXTO);

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(criarRotulo("Login:"), gbc);
        gbc.gridx = 1;
        painelForm.add(txtLogin, gbc);

        gbc.gridx = 2;
        painelForm.add(criarRotulo("Senha:"), gbc);
        gbc.gridx = 3;
        painelForm.add(txtSenha, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painelForm.add(criarRotulo("Perfil:"), gbc);
        gbc.gridx = 1;
        painelForm.add(cbPerfil, gbc);

        gbc.gridx = 2; gbc.gridwidth = 2;
        painelForm.add(chkAtivo, gbc);
        gbc.gridwidth = 1;

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.setBackground(TelaPrincipal.COR_CARD);

        JButton btnLimpar = criarBotaoSecundario("Limpar");
        JButton btnSalvar = criarBotaoDestaque("Salvar Usuário");

        btnLimpar.addActionListener(e -> limparCampos());
        btnSalvar.addActionListener(e -> salvarUsuario());

        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        painelForm.add(painelBotoes, gbc);

        add(painelForm, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new Object[]{"ID", "Login", "Perfil", "Status"}, 0) {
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
                "Usuários Cadastrados"
        ));
        add(scroll, BorderLayout.CENTER);

        JPanel painelSul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelSul.setBackground(TelaPrincipal.COR_FUNDO);
        JButton btnVoltar = criarBotaoSecundario("Voltar ao Menu");
        btnVoltar.addActionListener(e -> dispose());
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

    private void salvarUsuario() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword()).trim();
        String perfil = (String) cbPerfil.getSelectedItem();
        boolean ativo = chkAtivo.isSelected();

        if (login.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o login e a senha do usuário.",
                    "Campos Obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (usuarioDAO.existeLogin(login)) {
            JOptionPane.showMessageDialog(this, "Já existe um usuário cadastrado com este login.",
                    "Login Duplicado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario novoUsuario = new Usuario(login, senha, perfil, ativo);
        if (!usuarioDAO.inserir(novoUsuario)) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar o usuário no banco de dados.",
                    "Erro ao Salvar", JOptionPane.ERROR_MESSAGE);
            return;
        }

        atualizarTabela();
        limparCampos();

        JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso.",
                "Usuário Salvo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void limparCampos() {
        txtLogin.setText("");
        txtSenha.setText("");
        cbPerfil.setSelectedIndex(0);
        chkAtivo.setSelected(true);
        txtLogin.requestFocus();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Usuario> usuarios = usuarioDAO.listar();
        for (Usuario u : usuarios) {
            modeloTabela.addRow(new Object[]{
                u.getId(),
                u.getLogin(),
                u.getPerfil(),
                u.isAtivo() ? "Ativo" : "Inativo"
            });
        }
    }
}