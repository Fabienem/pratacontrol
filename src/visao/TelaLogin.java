package visao;

import dao.UsuarioDAO;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import modelo.Usuario;

public class TelaLogin extends JFrame {

    private final UsuarioDAO usuarioDAO;
    private final JTextField txtUsuario;
    private final JPasswordField txtSenha;
    private final JLabel lblMensagem;

    public TelaLogin() {
        this.usuarioDAO = new UsuarioDAO();

        setTitle("Sistema Loja de Prata - Acesso ao Sistema");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(TelaPrincipal.COR_FUNDO);

        // Cabeçalho (#1E293B)
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(TelaPrincipal.COR_PRINCIPAL);
        topo.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = new JLabel("LOJA DE PRATA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setForeground(TelaPrincipal.COR_FUNDO);

        JLabel lblSubtitulo = new JLabel("Autenticação de Operador — Prata 925", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitulo.setForeground(TelaPrincipal.COR_BORDA);

        topo.add(lblTitulo, BorderLayout.NORTH);
        topo.add(lblSubtitulo, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        // Cartão Central (#FFFFFF com borda #CBD5E1)
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(TelaPrincipal.COR_FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(TelaPrincipal.COR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblUsuario = new JLabel("Usuário:");
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUsuario.setForeground(TelaPrincipal.COR_TEXTO);

        txtUsuario = new JTextField();
        txtUsuario.setPreferredSize(new Dimension(240, 32));

        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSenha.setForeground(TelaPrincipal.COR_TEXTO);

        txtSenha = new JPasswordField();
        txtSenha.setPreferredSize(new Dimension(240, 32));

        lblMensagem = new JLabel("Padrão de teste: admin / 1234", SwingConstants.CENTER);
        lblMensagem.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMensagem.setForeground(TelaPrincipal.COR_PRINCIPAL);

        JButton btnEntrar = new JButton("Entrar no Sistema");
        btnEntrar.setUI(new BasicButtonUI());
        btnEntrar.setPreferredSize(new Dimension(240, 38));
        btnEntrar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnEntrar.setBackground(TelaPrincipal.COR_DESTAQUE);
        btnEntrar.setForeground(TelaPrincipal.COR_FUNDO);
        btnEntrar.setFocusPainted(false);
        btnEntrar.setOpaque(true);
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntrar.setBorder(BorderFactory.createLineBorder(TelaPrincipal.COR_PRINCIPAL, 1));

        btnEntrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnEntrar.setBackground(TelaPrincipal.COR_DESTAQUE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnEntrar.setBackground(TelaPrincipal.COR_DESTAQUE);
            }
        });

        btnEntrar.addActionListener(e -> realizarLogin());
        txtSenha.addActionListener(e -> realizarLogin());

        gbc.gridx = 0; gbc.gridy = 0;
        card.add(lblUsuario, gbc);

        gbc.gridy = 1;
        card.add(txtUsuario, gbc);

        gbc.gridy = 2;
        card.add(lblSenha, gbc);

        gbc.gridy = 3;
        card.add(txtSenha, gbc);

        gbc.gridy = 4;
        card.add(lblMensagem, gbc);

        gbc.gridy = 5;
        card.add(btnEntrar, gbc);

        centro.add(card);
        add(centro, BorderLayout.CENTER);
    }

    private void realizarLogin() {
        String login = txtUsuario.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (login.isEmpty() || senha.isEmpty()) {
            exibirErro("Preencha o usuário e a senha.");
            return;
        }

        Usuario usuarioAutenticado = autenticarUsuario(login, senha);
        if (usuarioAutenticado != null) {
            lblMensagem.setForeground(TelaPrincipal.COR_SUCESSO);
            lblMensagem.setText("Acesso autorizado (" + usuarioAutenticado.getPerfil() + "). Abrindo sistema...");
            TelaPrincipal principal = new TelaPrincipal();
            principal.setVisible(true);
            dispose();
        } else {
            exibirErro("Usuário ou senha inválidos.");
        }
    }

    private Usuario autenticarUsuario(String login, String senha) {
        return usuarioDAO.autenticar(login, senha);
    }

    private void exibirErro(String msg) {
        lblMensagem.setForeground(TelaPrincipal.COR_ALERTA);
        lblMensagem.setText(msg);
        txtSenha.setText("");
        txtSenha.requestFocus();
    }
}