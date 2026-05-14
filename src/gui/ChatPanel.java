package gui;

import game.GameController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ChatPanel extends JPanel {

    private final GameController controller;

    private final JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    private static final Color BG        = new Color(18, 18, 32);
    private static final Color AREA_BG   = new Color(12, 12, 22);
    private static final Color FG        = new Color(226, 232, 240);
    private static final Color FG_MUTED  = new Color(148, 163, 184);
    private static final Color ACCENT    = new Color(99, 102, 241);
    private static final Color INPUT_BG  = new Color(28, 28, 50);
    private static final Color P1_COLOR  = new Color(167, 243, 208);
    private static final Color P2_COLOR  = new Color(253, 186, 116);
    private static final Color SYS_COLOR = new Color(148, 163, 184);

    public ChatPanel(GameController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        // Título
        JLabel title = new JLabel("💬  Chat", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(FG_MUTED);
        title.setBackground(new Color(22, 22, 40));
        title.setOpaque(true);
        title.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Área de mensagens
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(AREA_BG);
        chatArea.setForeground(FG);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chatArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        chatArea.setCaretColor(FG);

        JScrollPane scroll = new JScrollPane(chatArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        // Linha de entrada
        JPanel inputRow = buildInputRow();
        add(inputRow, BorderLayout.SOUTH);

        // Enter para enviar
        inputField.getInputMap(JComponent.WHEN_FOCUSED)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "send");
        inputField.getActionMap().put("send", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { sendMessage(); }
        });

        sendButton.addActionListener(e -> sendMessage());
    }

    // -------------------------------------------------------
    // UI interna
    // -------------------------------------------------------

    private JPanel buildInputRow() {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        inputField = new JTextField();
        inputField.setBackground(INPUT_BG);
        inputField.setForeground(FG);
        inputField.setCaretColor(FG);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 100), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));

        sendButton = new JButton("➤") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? ACCENT.brighter() : ACCENT);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setOpaque(false);
        sendButton.setContentAreaFilled(false);
        sendButton.setBorderPainted(false);
        sendButton.setFocusPainted(false);
        sendButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendButton.setPreferredSize(new Dimension(40, 34));

        panel.add(inputField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        return panel;
    }

    // -------------------------------------------------------
    // Lógica de chat
    // -------------------------------------------------------

    private void sendMessage() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty()) return;
        inputField.setText("");
        controller.handleSendChat(msg);
    }

    /**
     * Adiciona uma mensagem ao histórico de chat.
     * Deve ser chamado na EDT.
     *
     * @param sender  nome do remetente
     * @param message conteúdo da mensagem
     */
    public void addMessage(String sender, String message) {
        String formatted = "[" + sender + "] " + message + "\n";
        chatArea.append(formatted);
        // Auto-scroll
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    /**
     * Adiciona uma mensagem de sistema (ex: "Jogo iniciado", "Adversário desistiu").
     */
    public void addSystemMessage(String message) {
        chatArea.append("⚙ " + message + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
