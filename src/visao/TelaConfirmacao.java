package visao;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

public class TelaConfirmacao extends JDialog {

    private boolean voltarAoMenu = false;

    public TelaConfirmacao(Window owner, String tituloOperacao, String subtitulo, String detalhesHtml, String textoContinuar) {
        super(owner, "Confirmação de Operação", ModalityType.APPLICATION_MODAL);

        setSize(520, 380);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(TelaPrincipal.COR_FUNDO);

        // Cabeçalho de Sucesso (#16A34A)
        JPanel topo = new JPanel(new BorderLayout(4, 4));
        topo.setBackground(TelaPrincipal.COR_SUCESSO);
        topo.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel lblIconeTitulo = new JLabel("✓  " + tituloOperacao, SwingConstants.CENTER);
        lblIconeTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblIconeTitulo.setForeground(TelaPrincipal.COR_FUNDO);

        JLabel lblSub = new JLabel(subtitulo, SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TelaPrincipal.COR_FUNDO);

        topo.add(lblIconeTitulo, BorderLayout.NORTH);
        topo.add(lblSub, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        // Cartão Central de Detalhes (#FFFFFF)
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(TelaPrincipal.COR_FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(18, 24, 12, 24));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(TelaPrincipal.COR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblDetalhes = new JLabel("<html><div style='font-family:SansSerif; font-size:12px; color:#0F172A; line-height:1.5;'>"
                + detalhesHtml + "</div></html>");
        card.add(lblDetalhes, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        centro.add(card, gbc);
        add(centro, BorderLayout.CENTER);

        // Ações Diretas: Continuar na Tela ou Voltar ao Menu Principal
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        rodape.setBackground(TelaPrincipal.COR_FUNDO);
        rodape.setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 16));

        JButton btnContinuar = criarBotaoDestaque(textoContinuar);
        JButton btnMenu = criarBotaoPrincipal("Voltar ao Menu Principal");

        btnContinuar.addActionListener(e -> {
            voltarAoMenu = false;
            dispose();
        });

        btnMenu.addActionListener(e -> {
            voltarAoMenu = true;
            dispose();
        });

        rodape.add(btnContinuar);
        rodape.add(btnMenu);
        add(rodape, BorderLayout.SOUTH);
    }

    public boolean isVoltarAoMenu() {
        return voltarAoMenu;
    }

    private JButton criarBotaoDestaque(String texto) {
        JButton botao = new JButton(texto);
        botao.setUI(new BasicButtonUI());
        botao.setPreferredSize(new Dimension(205, 38));
        botao.setFont(new Font("SansSerif", Font.BOLD, 12));
        botao.setFocusPainted(false);
        botao.setBackground(TelaPrincipal.COR_DESTAQUE);
        botao.setForeground(TelaPrincipal.COR_FUNDO);
        botao.setOpaque(true);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(BorderFactory.createLineBorder(TelaPrincipal.COR_PRINCIPAL, 1));

        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botao.setBackground(TelaPrincipal.COR_DESTAQUE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botao.setBackground(TelaPrincipal.COR_DESTAQUE);
            }
        });
        return botao;
    }

    private JButton criarBotaoPrincipal(String texto) {
        JButton botao = new JButton(texto);
        botao.setUI(new BasicButtonUI());
        botao.setPreferredSize(new Dimension(205, 38));
        botao.setFont(new Font("SansSerif", Font.BOLD, 12));
        botao.setFocusPainted(false);
        botao.setBackground(TelaPrincipal.COR_PRINCIPAL);
        botao.setForeground(TelaPrincipal.COR_FUNDO);
        botao.setOpaque(true);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setBorder(BorderFactory.createLineBorder(TelaPrincipal.COR_BORDA, 1));

        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botao.setBackground(TelaPrincipal.COR_TEXTO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botao.setBackground(TelaPrincipal.COR_PRINCIPAL);
            }
        });
        return botao;
    }
}