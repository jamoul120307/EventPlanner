package eventplanner.client;

import eventplanner.boundary.SupplierView;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class ClientMain {
    public static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception exception) {
            // Swing's default look and feel can still display the application.
        }
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5555;
        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            new SupplierView(host, port).setVisible(true);
        });
    }
}
