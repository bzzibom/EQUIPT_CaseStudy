package equipt;

import javax.swing.SwingUtilities;

public class EQUIPTLauncher {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new equiptLOGIN().setVisible(true);
        });

    }
}