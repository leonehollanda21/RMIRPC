package gui;

import game.GameController;
import rmi.DaraGameClient;
import rmi.DaraGameClientImpl;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Diálogo inicial que permite ao jogador:
 * - Informar seu nome
 * - Hospedar uma partida (cria o RMI Registry)
 * - Conectar-se a uma partida existente (informa o IP do host)
 */
public class LobbyDialog extends JDialog {

    // Resultado
    private GameController controller;
    private boolean confirmed = false;

    // Componentes — inicializados em createForm()
    private JTextField nameField;
    private JTextField ipField;
    private JButton hostButton;
    private JButton connectButton;
    private final JLabel statusLabel;

    // Cores do tema
    private static final Color BG        = new Color(15, 15, 26);
    private static final Color PANEL_BG  = new Color(22, 22, 40);
    private static final Color ACCENT    = new Color(99, 102, 241);
    private static final Color ACCENT2   = new Color(139, 92, 246);
    private static final Color FG        = new Color(226, 232, 240);
    private static final Color FG_MUTED  = new Color(148, 163, 184);
    private static final Color SUCCESS   = new Color(34, 197, 94);
    private static final Color ERROR_COL = new Color(239, 68, 68);

    public LobbyDialog(Frame parent) {
        super(parent, "Dara — Sala de Entrada", true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { System.exit(0); }
        });

        // Painel principal
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Header
        JPanel header = createHeader();
        mainPanel.add(header, BorderLayout.NORTH);

        // Formulário — createForm() inicializa nameField, ipField, hostButton, connectButton
        JPanel form = createForm();
        mainPanel.add(form, BorderLayout.CENTER);

        // Status
        statusLabel = new JLabel("  ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLabel.setForeground(FG_MUTED);
        statusLabel.setBorder(new EmptyBorder(0, 20, 14, 20));
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        setSize(460, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    // -------------------------------------------------------
    // Construção da UI
    // -------------------------------------------------------

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_BG);
        panel.setBorder(new EmptyBorder(28, 30, 22, 30));

        JLabel title = new JLabel("♟  Jogo Dara", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(FG);

        JLabel sub = new JLabel("Jogo de estratégia africano • RMI", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(FG_MUTED);

        JPanel inner = new JPanel(new GridLayout(2, 1, 0, 6));
        inner.setOpaque(false);
        inner.add(title);
        inner.add(sub);
        panel.add(inner, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(24, 30, 10, 30));

        // Nome
        panel.add(makeLabel("Seu nome:"));
        panel.add(Box.createVerticalStrut(6));
        JPanel nameRow = new JPanel(new BorderLayout());
        nameRow.setOpaque(false);
        nameField = makeTextField("Ex: João");
        nameRow.add(nameField, BorderLayout.CENTER);
        panel.add(nameRow);

        panel.add(Box.createVerticalStrut(16));

        // IP do host
        panel.add(makeLabel("IP do host (para conectar):"));
        panel.add(Box.createVerticalStrut(6));
        JPanel ipRow = new JPanel(new BorderLayout());
        ipRow.setOpaque(false);
        ipField = makeTextField("Ex: 192.168.0.10  ou  127.0.0.1");
        ipRow.add(ipField, BorderLayout.CENTER);
        panel.add(ipRow);

        panel.add(Box.createVerticalStrut(24));

        // Botões
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 14, 0));
        btnRow.setOpaque(false);
        hostButton    = makeButton("🏠  Hospedar Partida", ACCENT);
        connectButton = makeButton("🔗  Conectar-se", ACCENT2);
        hostButton.addActionListener(e -> doHost());
        connectButton.addActionListener(e -> doConnect());
        btnRow.add(hostButton);
        btnRow.add(connectButton);
        panel.add(btnRow);

        return panel;
    }

    // -------------------------------------------------------
    // Ações
    // -------------------------------------------------------

    private void doHost() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { setStatus("Informe seu nome.", ERROR_COL); return; }

        setStatus("Criando servidor RMI...", FG_MUTED);
        setButtonsEnabled(false);

        new Thread(() -> {
            try {
                Registry registry = LocateRegistry.createRegistry(1099);

                GameController gc = new GameController(1, name);
                DaraGameClientImpl impl = new DaraGameClientImpl(gc, name);
                registry.rebind("DaraPlayer1", impl);

                SwingUtilities.invokeLater(() -> {
                    setStatus("✔ Aguardando adversário na porta 1099...", SUCCESS);
                    controller = gc;
                    // Aguarda connexão do jogador 2 (onPeerConnected abrirá a janela)
                    // Nada mais a fazer aqui; o callback RMI tratará isso
                });

                // Esperar a conexão em background (o callback chamará confirmed)
                waitForPeer(gc);

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setStatus("Erro ao criar servidor: " + ex.getMessage(), ERROR_COL);
                    setButtonsEnabled(true);
                });
            }
        }, "rmi-host-thread").start();
    }

    private void waitForPeer(GameController gc) throws InterruptedException {
        // Aguarda até que o peer esteja conectado (máximo 5 min)
        long deadline = System.currentTimeMillis() + 5 * 60 * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (gc.getState() != null && gc.getRemotePeerName() != null
                    && !gc.getRemotePeerName().equals("Adversário")) {
                break;
            }
            Thread.sleep(300);
        }
        // MainWindow será aberta pelo onPeerConnected via swing invokeLater
    }

    private void doConnect() {
        String name = nameField.getText().trim();
        String ip   = ipField.getText().trim();
        if (name.isEmpty()) { setStatus("Informe seu nome.", ERROR_COL); return; }
        if (ip.isEmpty())   { setStatus("Informe o IP do host.", ERROR_COL); return; }

        setStatus("Conectando a " + ip + "...", FG_MUTED);
        setButtonsEnabled(false);

        new Thread(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry(ip, 1099);
                DaraGameClient p1 = (DaraGameClient) registry.lookup("DaraPlayer1");

                GameController gc = new GameController(2, name);
                DaraGameClientImpl impl = new DaraGameClientImpl(gc, name);

                // Registra a si mesmo no registry do host
                registry.rebind("DaraPlayer2", impl);

                // Handshake — entrega referência ao Jogador 1
                p1.registerPeer(impl, name);

                // Configura o peer local
                gc.onPeerConnected(p1, p1.getPlayerName());

                SwingUtilities.invokeLater(() -> {
                    controller = gc;
                    confirmed  = true;
                    openMainWindow();
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setStatus("Falha na conexão: " + ex.getMessage(), ERROR_COL);
                    setButtonsEnabled(true);
                });
            }
        }, "rmi-connect-thread").start();
    }

    // -------------------------------------------------------
    // Abertura da janela principal
    // -------------------------------------------------------

    /** Chamado pelo onPeerConnected (host) ou pelo doConnect (client). */
    public void openMainWindow() {
        if (controller == null) return;
        MainWindow mw = new MainWindow(controller);
        controller.setMainWindow(mw);
        mw.setVisible(true);
        confirmed = true;
        dispose();
    }

    // -------------------------------------------------------
    // Helpers de UI
    // -------------------------------------------------------

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(FG_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JTextField makeTextField(String hint) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 30, 55));
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setForeground(FG);
        tf.setCaretColor(FG);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 100), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        tf.setToolTipText(hint);
        return tf;
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed()
                    ? color.darker()
                    : getModel().isRollover() ? color.brighter() : color;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 44));
        return btn;
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void setButtonsEnabled(boolean enabled) {
        hostButton.setEnabled(enabled);
        connectButton.setEnabled(enabled);
    }

    // -------------------------------------------------------
    // Resultado
    // -------------------------------------------------------

    public GameController getController() { return controller; }
    public boolean isConfirmed()          { return confirmed; }
}
