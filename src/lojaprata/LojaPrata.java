package lojaprata;

import javax.swing.SwingUtilities;
import visao.TelaLogin;

public class LojaPrata {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaLogin().setVisible(true);
        });
    }
}