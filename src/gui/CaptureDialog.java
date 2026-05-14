package gui;

import model.Board;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;


public class CaptureDialog extends JDialog {

    private int[] chosenPiece = null;

    private static final Color BG       = new Color(15, 15, 26);
    private static final Color PANEL_BG = new Color(22, 22, 40);
    private static final Color FG       = new Color(226, 232, 240);
    private static final Color FG_MUTED = new Color(148, 163, 184);
    private static final Color ACCENT   = new Color(239, 68, 68);

    public CaptureDialog(JFrame parent, List<int[]> capturable, Board board) {
        super(parent, "Capturar Peça Adversária", true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(BG);

        // Header
        JLabel header = new JLabel("⚔  Capture uma peça do adversário", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(ACCENT);
        header.setBackground(PANEL_BG);
        header.setOpaque(true);
        header.setBorder(new EmptyBorder(18, 20, 18, 20));
        mainPanel.add(header, BorderLayout.NORTH);

        // Instrução
        JLabel instr = new JLabel("Clique em uma peça vermelha no mini-tabuleiro abaixo:", SwingConstants.CENTER);
        instr.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instr.setForeground(FG_MUTED);
        instr.setBorder(new EmptyBorder(12, 0, 8, 0));
        mainPanel.add(instr, BorderLayout.CENTER);

        // Mini-tabuleiro
        CaptureBoardPanel capBoard = new CaptureBoardPanel(board, capturable, this);
        capBoard.setPreferredSize(new Dimension(360, 300));
        mainPanel.add(capBoard, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    public int[] getChosenPiece() {
        return chosenPiece;
    }

    void choose(int[] piece) {
        this.chosenPiece = piece;
        dispose();
    }

    // -------------------------------------------------------
    // Mini-tabuleiro de captura
    // -------------------------------------------------------

    private static class CaptureBoardPanel extends JPanel {
        private final Board board;
        private final List<int[]> capturable;
        private final CaptureDialog dialog;
        private int hoverRow = -1, hoverCol = -1;

        private static final int CELL = 52;
        private static final int MARGIN = 18;

        CaptureBoardPanel(Board board, List<int[]> capturable, CaptureDialog dialog) {
            this.board = board;
            this.capturable = capturable;
            this.dialog = dialog;
            setBackground(new Color(15, 15, 26));
            setOpaque(true);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int[] cell = pixelToCell(e.getX(), e.getY());
                    if (cell == null) return;
                    for (int[] cap : capturable) {
                        if (cap[0] == cell[0] && cap[1] == cell[1]) {
                            dialog.choose(cap);
                            return;
                        }
                    }
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    int[] cell = pixelToCell(e.getX(), e.getY());
                    hoverRow = cell == null ? -1 : cell[0];
                    hoverCol = cell == null ? -1 : cell[1];
                    repaint();
                }
            });
        }

        private int[] pixelToCell(int px, int py) {
            int col = (px - MARGIN) / CELL;
            int row = (py - MARGIN) / CELL;
            if (row >= 0 && row < Board.ROWS && col >= 0 && col < Board.COLS) {
                return new int[]{row, col};
            }
            return null;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Grid
            g2.setColor(new Color(60, 60, 90));
            for (int r = 0; r <= Board.ROWS; r++) {
                g2.drawLine(MARGIN, MARGIN + r * CELL,
                    MARGIN + Board.COLS * CELL, MARGIN + r * CELL);
            }
            for (int c = 0; c <= Board.COLS; c++) {
                g2.drawLine(MARGIN + c * CELL, MARGIN,
                    MARGIN + c * CELL, MARGIN + Board.ROWS * CELL);
            }

            int r0 = 10, pad = 4;
            // Células
            for (int r = 0; r < Board.ROWS; r++) {
                for (int c = 0; c < Board.COLS; c++) {
                    int cx = MARGIN + c * CELL + CELL / 2;
                    int cy = MARGIN + r * CELL + CELL / 2;
                    int val = board.getCell(r, c);

                    if (val == 0) continue;

                    boolean isCapturable = false;
                    for (int[] cap : capturable) {
                        if (cap[0] == r && cap[1] == c) { isCapturable = true; break; }
                    }

                    boolean isHover = (r == hoverRow && c == hoverCol && isCapturable);

                    if (val == 1) {
                        // Jogador 1 — marfim
                        g2.setColor(new Color(240, 230, 210));
                        g2.fillOval(cx - r0 + pad, cy - r0 + pad, (r0 - pad) * 2, (r0 - pad) * 2);
                    } else {
                        // Jogador 2 — vermelho
                        Color fill = isHover ? new Color(255, 100, 100) : new Color(220, 60, 60);
                        g2.setColor(fill);
                        g2.fillOval(cx - r0 + pad, cy - r0 + pad, (r0 - pad) * 2, (r0 - pad) * 2);
                        if (isCapturable) {
                            g2.setColor(Color.WHITE);
                            g2.setStroke(new BasicStroke(2f));
                            g2.drawOval(cx - r0 + pad, cy - r0 + pad, (r0 - pad) * 2, (r0 - pad) * 2);
                        }
                    }
                }
            }
            g2.dispose();
        }
    }
}
