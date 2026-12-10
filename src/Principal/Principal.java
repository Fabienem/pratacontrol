package principal;

import javax.swing.SwingUtilities;
import visao.TelaLogin;

public class Principal {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TelaLogin telaLogin = new TelaLogin();
            telaLogin.setVisible(true);
        });
    }
}