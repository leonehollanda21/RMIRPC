import gui.LobbyDialog;
import gui.MainWindow;
import game.GameController;

import javax.swing.*;


public class Main {
    public static void main(String[] args) {
        // Garante que o hostname seja resolvido corretamente para RMI
        if (System.getProperty("java.rmi.server.hostname") == null) {
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");
        }

        SwingUtilities.invokeLater(() -> {
            // Aplica look-and-feel do sistema ou Nimbus para melhor aparência
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) { }

            LobbyDialog lobby = new LobbyDialog(null);

            setupHostCallback(lobby);

            lobby.setVisible(true);
        });
    }

    private static void setupHostCallback(LobbyDialog lobby) {
        Thread monitor = new Thread(() -> {
            while (!lobby.isConfirmed()) {
                try { Thread.sleep(300); } catch (InterruptedException e) { return; }

                GameController gc = lobby.getController();
                if (gc != null && !gc.getRemotePeerName().equals("Adversário")) {
                    // Peer conectado no modo host — abrir MainWindow
                    SwingUtilities.invokeLater(() -> {
                        if (!lobby.isConfirmed()) {
                            lobby.openMainWindow();
                        }
                    });
                    return;
                }
            }
        }, "host-monitor-thread");
        monitor.setDaemon(true);
        monitor.start();
    }
}