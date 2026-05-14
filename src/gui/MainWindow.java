package gui;

import game.GameController;
import model.Board;
import model.GamePhase;
import model.GameState;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Janela principal do jogo Dara.
 * Contém: barra de status, tabuleiro, painel lateral (info + chat) e botão de desistência.
 */
public class MainWindow extends JFrame {

    private final GameController controller;

    // Componentes
    private BoardPanel   boardPanel;
    private ChatPanel    chatPanel;
    private JLabel       statusLabel;
    private JLabel       phaseLabel;
    private JLabel       scoreP1Label;
    private JLabel       scoreP2Label;
    private JLabel       turnIndicator;
    private JButton      resignButton;

    // Cores tema
    private static final Color BG         = new Color(12, 12, 22);
    private static final Color SIDEBAR_BG  = new Color(18, 18, 32);
    private static final Color HEADER_BG   = new Color(22, 22, 42);
    private static final Color FG          = new Color(226, 232, 240);
    private static final Color FG_MUTED    = new Color(148, 163, 184);
    private static final Color ACCENT      = new Color(99, 102, 241);
    private static final Color P1_COLOR    = new Color(245, 240, 220);
    private static final Color P2_COLOR    = new Color(220, 80, 80);
    private static final Color SUCCESS     = new Color(34, 197, 94);
    private static final Color WARN_COLOR  = new Color(234, 179, 8);
    private static final Color DANGER      = new Color(239, 68, 68);

    public MainWindow(GameController controller) {
        super("Dara — Jogo de Estratégia Africano");
        this.controller = controller;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setBackground(BG);

        buildUI();

        pack();
        setLocationRelativeTo(null);
        setResizable(false);

        // Atualiza estado inicial
        updateBoard(controller.getBoard(), controller.getState());
    }

    // -------------------------------------------------------
    // Construção da UI
    // -------------------------------------------------------

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        // Título
        JLabel title = new JLabel("♟  DARA", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(FG);

        // Status / Turno
        statusLabel = new JLabel("Aguardando adversário...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setForeground(FG_MUTED);

        // Fase
        phaseLabel = new JLabel("FASE: COLOCAÇÃO", SwingConstants.RIGHT);
        phaseLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        phaseLabel.setForeground(ACCENT);

        header.add(title,       BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.CENTER);
        header.add(phaseLabel,  BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(BG);

        // Tabuleiro
        boardPanel = new BoardPanel(controller);
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(new Color(10, 8, 4));
        boardWrapper.setBorder(new EmptyBorder(16, 16, 16, 16));
        boardWrapper.add(boardPanel);
        center.add(boardWrapper, BorderLayout.CENTER);

        // Sidebar
        center.add(buildSidebar(), BorderLayout.EAST);

        return center;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Info players
        sidebar.add(buildPlayersPanel(), BorderLayout.NORTH);

        // Chat
        chatPanel = new ChatPanel(controller);
        sidebar.add(chatPanel, BorderLayout.CENTER);

        // Botão desistir
        resignButton = buildResignButton();
        JPanel btnWrapper = new JPanel(new BorderLayout());
        btnWrapper.setBackground(SIDEBAR_BG);
        btnWrapper.setBorder(new EmptyBorder(8, 16, 16, 16));
        btnWrapper.add(resignButton, BorderLayout.CENTER);
        sidebar.add(btnWrapper, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel buildPlayersPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 4));
        panel.setBackground(SIDEBAR_BG);
        panel.setBorder(new EmptyBorder(16, 14, 10, 14));

        // Turno indicator
        turnIndicator = new JLabel("", SwingConstants.CENTER);
        turnIndicator.setFont(new Font("Segoe UI", Font.BOLD, 13));
        turnIndicator.setForeground(FG_MUTED);
        panel.add(turnIndicator);

        // Pontuações
        scoreP1Label = makeScoreLabel("Jogador 1", "12", P1_COLOR);
        scoreP2Label = makeScoreLabel("Jogador 2", "12", P2_COLOR);
        panel.add(scoreP1Label);
        panel.add(scoreP2Label);

        return panel;
    }

    private JLabel makeScoreLabel(String name, String count, Color color) {
        JLabel l = new JLabel("●  " + name + ":  " + count + " peças", SwingConstants.LEFT) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(28, 28, 50));
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(color);
        l.setBorder(new EmptyBorder(6, 10, 6, 10));
        l.setOpaque(false);
        return l;
    }

    private JButton buildResignButton() {
        JButton btn = new JButton("⚑  Desistir") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isRollover() ? DANGER.brighter() : DANGER.darker();
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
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
        btn.setPreferredSize(new Dimension(0, 42));
        btn.setEnabled(false); // habilitado quando o jogo começar
        btn.addActionListener(e -> controller.handleResign());
        return btn;
    }

    // -------------------------------------------------------
    // Callbacks chamados pelo GameController
    // -------------------------------------------------------

    /** Chamado quando o adversário se conectou e o jogo pode começar. */
    public void onGameStart(String peerName) {
        resignButton.setEnabled(true);
        chatPanel.addSystemMessage("Jogo iniciado! " +
            controller.getLocalPlayerName() + " vs " + peerName);
        updateBoard(controller.getBoard(), controller.getState());
    }

    /** Atualiza o tabuleiro e todos os labels de status. */
    public void updateBoard(Board board, GameState state) {
        boardPanel.update(board, state);
        refreshStatus(state);
    }

    private void refreshStatus(GameState state) {
        // Fase
        String phaseText = state.phase == GamePhase.PLACEMENT ? "FASE: COLOCAÇÃO" : "FASE: MOVIMENTAÇÃO";
        phaseLabel.setText(phaseText);

        // Peças
        String p1Name = controller.getLocalPlayer() == 1
            ? controller.getLocalPlayerName() : controller.getRemotePeerName();
        String p2Name = controller.getLocalPlayer() == 2
            ? controller.getLocalPlayerName() : controller.getRemotePeerName();

        scoreP1Label.setText("●  " + p1Name + " (branco):  " + state.piecesOnBoard1 + " peças");
        scoreP2Label.setText("●  " + p2Name + " (vermelho):  " + state.piecesOnBoard2 + " peças");

        // Turno
        if (state.gameOver) {
            statusLabel.setForeground(WARN_COLOR);
            statusLabel.setText("Jogo encerrado!");
            turnIndicator.setText("");
        } else if (state.waitingForCapture) {
            boolean isMeCapturing = state.currentPlayer == controller.getLocalPlayer();
            if (isMeCapturing) {
                statusLabel.setForeground(WARN_COLOR);
                statusLabel.setText("Escolha uma peça para capturar!");
            } else {
                statusLabel.setForeground(FG_MUTED);
                statusLabel.setText("Adversário escolhendo captura...");
            }
        } else if (state.currentPlayer == controller.getLocalPlayer()) {
            statusLabel.setForeground(SUCCESS);
            statusLabel.setText("Sua vez!");
            turnIndicator.setText("▶  Seu turno — " +
                (state.phase == GamePhase.PLACEMENT ? "Coloque uma peça" : "Mova uma peça"));
            turnIndicator.setForeground(SUCCESS);
        } else {
            statusLabel.setForeground(FG_MUTED);
            statusLabel.setText("Vez do adversário...");
            turnIndicator.setText("⏳  Aguardando " + controller.getRemotePeerName() + "...");
            turnIndicator.setForeground(FG_MUTED);
        }
    }

    // -------------------------------------------------------
    // Seleção / movimentos
    // -------------------------------------------------------

    public void setSelection(int row, int col, List<int[]> validMoves) {
        boardPanel.setSelection(row, col, validMoves);
    }

    public void clearSelection() {
        boardPanel.clearSelection();
    }

    // -------------------------------------------------------
    // Chat
    // -------------------------------------------------------

    public void addChatMessage(String sender, String message) {
        chatPanel.addMessage(sender, message);
    }

    // -------------------------------------------------------
    // Alertas de fim de jogo
    // -------------------------------------------------------

    public void showVictory(String winnerDescription) {
        chatPanel.addSystemMessage("🏆 " + winnerDescription + " VENCEU!");
        JOptionPane.showMessageDialog(this,
            "🏆  Parabéns!\n\n" + winnerDescription + " venceu a partida!",
            "Vitória!", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showDefeat(String message) {
        chatPanel.addSystemMessage("💀 " + message);
        JOptionPane.showMessageDialog(this,
            "💀  " + message,
            "Fim de Jogo", JOptionPane.WARNING_MESSAGE);
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Jogada Inválida", JOptionPane.WARNING_MESSAGE);
    }
}
