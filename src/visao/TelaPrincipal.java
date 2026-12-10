package visao;

import dao.ClienteDAO;
import dao.JoiaDAO;
import dao.VendaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import modelo.Joia;

public class TelaPrincipal extends JFrame {

    public static final Color COR_PRINCIPAL = Color.decode("#1E293B");
    public static final Color COR_DESTAQUE = Color.decode("#A503C5");
    public static final Color COR_DESTAQUE_HOVER = Color.decode("#8602A0");
    public static final Color COR_FUNDO = Color.decode("#F8FAFC");
    public static final Color COR_CARD = Color.decode("#FFFFFF");
    public static final Color COR_BORDA = Color.decode("#CBD5E1");
    public static final Color COR_TEXTO = Color.decode("#0F172A");
    public static final Color COR_SUCESSO = Color.decode("#16A34A");
    public static final Color COR_ALERTA = Color.decode("#DC2626");

    private final JLabel lblQtdJoias;
    private final JLabel lblQtdClientes;
    private final JLabel lblQtdVendas;
    private final JLabel lblAlertaEstoque;

    private final JoiaDAO joiaDAO;
    private final ClienteDAO clienteDAO;
    private final VendaDAO vendaDAO;

    public TelaPrincipal() {
        this.joiaDAO = new JoiaDAO();
        this.clienteDAO = new ClienteDAO();
        this.vendaDAO = new VendaDAO();

        setTitle("Sistema Loja de Prata - Gestão Operacional");
        setSize(880, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COR_FUNDO);

        // Barra Lateral Fixa (#1E293B)
        JPanel barraLateral = new JPanel();
        barraLateral.setLayout(new BoxLayout(barraLateral, BoxLayout.Y_AXIS));
        barraLateral.setBackground(COR_PRINCIPAL);
        barraLateral.setPreferredSize(new Dimension(235, 540));
        barraLateral.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        JLabel lblMarca = new JLabel("LOJA DE PRATA");
        lblMarca.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblMarca.setForeground(COR_FUNDO);

        JLabel lblSubMarca = new JLabel("Prata 925 & Garantia");
        lblSubMarca.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubMarca.setForeground(COR_BORDA);

        barraLateral.add(lblMarca);
        barraLateral.add(Box.createVerticalStrut(4));
        barraLateral.add(lblSubMarca);
        barraLateral.add(Box.createVerticalStrut(28));

        JButton btnMenuJoias = criarBotaoLateral("Catálogo de Joias", true);
        JButton btnMenuClientes = criarBotaoLateral("Base de Clientes", true);
        JButton btnMenuVendas = criarBotaoLateral("Registrar Venda", true);
        JButton btnMenuUsuarios = criarBotaoLateral("Usuários", true);
        JButton btnMenuSair = criarBotaoLateral("Encerrar Sistema", false);

        btnMenuJoias.addActionListener(e -> new TelaJoias(this).setVisible(true));
        btnMenuClientes.addActionListener(e -> new TelaClientes(this).setVisible(true));
        btnMenuVendas.addActionListener(e -> new TelaVendas(this).setVisible(true));
        btnMenuUsuarios.addActionListener(e -> new TelaUsuarios(this).setVisible(true));
        btnMenuSair.addActionListener(e -> System.exit(0));

        barraLateral.add(btnMenuJoias);
        barraLateral.add(Box.createVerticalStrut(12));
        barraLateral.add(btnMenuClientes);
        barraLateral.add(Box.createVerticalStrut(12));
        barraLateral.add(btnMenuVendas);
        barraLateral.add(Box.createVerticalStrut(12));
        barraLateral.add(btnMenuUsuarios);
        barraLateral.add(Box.createVerticalGlue());
        barraLateral.add(btnMenuSair);

        add(barraLateral, BorderLayout.WEST);

        // Área Principal (#F8FAFC)
        JPanel areaConteudo = new JPanel(new BorderLayout(16, 16));
        areaConteudo.setBackground(COR_FUNDO);
        areaConteudo.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel cabecalhoArea = new JPanel(new GridLayout(2, 1, 2, 4));
        cabecalhoArea.setBackground(COR_FUNDO);
        JLabel lblTitulo = new JLabel("Visão Geral Operacional");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setForeground(COR_TEXTO);
        JLabel lblDescricao = new JLabel("Controle de catálogo, clientes, usuários, estoque e certificados de garantia");
        lblDescricao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblDescricao.setForeground(COR_PRINCIPAL);
        cabecalhoArea.add(lblTitulo);
        cabecalhoArea.add(lblDescricao);
        areaConteudo.add(cabecalhoArea, BorderLayout.NORTH);

        // Cards de Resumo (#FFFFFF com borda #CBD5E1)
        JPanel painelCards = new JPanel(new GridLayout(1, 3, 14, 14));
        painelCards.setBackground(COR_FUNDO);

        lblQtdJoias = new JLabel("0", SwingConstants.LEFT);
        lblQtdClientes = new JLabel("0", SwingConstants.LEFT);
        lblQtdVendas = new JLabel("0", SwingConstants.LEFT);

        painelCards.add(criarCardIndicador("Peças no Catálogo", lblQtdJoias, COR_TEXTO));
        painelCards.add(criarCardIndicador("Clientes Cadastrados", lblQtdClientes, COR_TEXTO));
        painelCards.add(criarCardIndicador("Vendas Concluídas", lblQtdVendas, COR_SUCESSO));

        JPanel painelCentral = new JPanel(new BorderLayout(14, 14));
        painelCentral.setBackground(COR_FUNDO);
        painelCentral.add(painelCards, BorderLayout.NORTH);

        // Painel de Status de Estoque (Feedback multimodal)
        JPanel cardAlerta = new JPanel(new BorderLayout(8, 8));
        cardAlerta.setBackground(COR_CARD);
        cardAlerta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lblTituloAlerta = new JLabel("Monitoramento de Estoque Crítico");
        lblTituloAlerta.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTituloAlerta.setForeground(COR_TEXTO);

        lblAlertaEstoque = new JLabel();
        lblAlertaEstoque.setFont(new Font("SansSerif", Font.PLAIN, 13));

        cardAlerta.add(lblTituloAlerta, BorderLayout.NORTH);
        cardAlerta.add(lblAlertaEstoque, BorderLayout.CENTER);
        painelCentral.add(cardAlerta, BorderLayout.CENTER);

        areaConteudo.add(painelCentral, BorderLayout.CENTER);
        add(areaConteudo, BorderLayout.CENTER);

        atualizarResumo();
    }

    private JButton criarBotaoLateral(String texto, boolean destaque) {
        JButton botao = new JButton(texto);
        botao.setUI(new BasicButtonUI());
        botao.setMaximumSize(new Dimension(205, 44));
        botao.setPreferredSize(new Dimension(205, 44));
        botao.setFont(new Font("SansSerif", Font.BOLD, 13));
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color corBase = destaque ? COR_DESTAQUE : COR_TEXTO;
        Color corHover = destaque ? COR_DESTAQUE_HOVER : Color.decode("#334155");

        botao.setBackground(corBase);
        botao.setForeground(COR_FUNDO);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botao.setBackground(corHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botao.setBackground(corBase);
            }
        });
        return botao;
    }

    private JPanel criarCardIndicador(String titulo, JLabel lblValor, Color corValor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 4, 6));
        card.setBackground(COR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitulo.setForeground(COR_PRINCIPAL);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblValor.setForeground(corValor);

        card.add(lblTitulo);
        card.add(lblValor);
        return card;
    }

    public void atualizarResumo() {
        List<Joia> joias = joiaDAO.listar();
        int qtdJoias = joias.size();
        int qtdClientes = clienteDAO.listar().size();
        int qtdVendas = vendaDAO.listar().size();

        lblQtdJoias.setText(String.valueOf(qtdJoias));
        lblQtdClientes.setText(String.valueOf(qtdClientes));
        lblQtdVendas.setText(String.valueOf(qtdVendas));

        long criticos = joias.stream()
                .filter(j -> j.getEstoque() <= 2)
                .count();

        if (criticos > 0) {
            lblAlertaEstoque.setForeground(COR_ALERTA);
            lblAlertaEstoque.setText("ATENÇÃO: " + criticos + " joia(s) com estoque crítico (2 unidades ou menos).");
        } else {
            lblAlertaEstoque.setForeground(COR_SUCESSO);
            lblAlertaEstoque.setText("OK: Todas as peças do catálogo estão com nível de estoque regular.");
        }
    }
}