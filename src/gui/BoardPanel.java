package gui;

import game.GameController;
import model.Board;
import model.GameState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Painel gráfico do tabuleiro Dara (5×6).
 * Renderiza peças, seleção, movimentos válidos e captura via clique do mouse.
 */
public class BoardPanel extends JPanel {

    private final GameController controller;

    // Layout
    private static final int CELL_SIZE  = 88;
    private static final int MARGIN     = 36;
    private static final int PIECE_R    = 30;

    // Estado visual
    private int selectedRow = -1, selectedCol = -1;
    private List<int[]> validMoves = new ArrayList<>();
    private int hoverRow = -1, hoverCol = -1;

    // Referência ao estado (atualizada externamente)
    private Board board;
    private GameState state;

    // Cores tema
    private static final Color BOARD_BG    = new Color(30, 20, 10);
    private static final Color BOARD_LINE  = new Color(110, 80, 40);
    private static final Color DOT_EMPTY   = new Color(55, 40, 20);
    private static final Color P1_FILL     = new Color(245, 240, 220);
    private static final Color P1_BORDER   = new Color(200, 180, 120);
    private static final Color P2_FILL     = new Color(200, 50, 50);
    private static final Color P2_BORDER   = new Color(140, 20, 20);
    private static final Color SEL_GLOW    = new Color(255, 210, 0, 200);
    private static final Color MOVE_HINT   = new Color(80, 220, 120, 160);
    private static final Color HOVER_RING  = new Color(255, 255, 255, 80);

    public BoardPanel(GameController controller) {
        this.controller = controller;
        this.board = controller.getBoard();
        this.state = controller.getState();

        int w = MARGIN * 2 + Board.COLS * CELL_SIZE;
        int h = MARGIN * 2 + Board.ROWS * CELL_SIZE;
        setPreferredSize(new Dimension(w, h));
        setBackground(BOARD_BG);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int[] cell = pixelToCell(e.getX(), e.getY());
                if (cell != null) {
                    controller.handleCellClick(cell[0], cell[1]);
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

    // -------------------------------------------------------
    // Atualização pública
    // -------------------------------------------------------

    public void update(Board board, GameState state) {
        this.board = board;
        this.state = state;
        repaint();
    }

    public void setSelection(int row, int col, List<int[]> moves) {
        this.selectedRow = row;
        this.selectedCol = col;
        this.validMoves  = moves == null ? new ArrayList<>() : moves;
        repaint();
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        validMoves.clear();
        repaint();
    }

    // -------------------------------------------------------
    // Renderização
    // -------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (board == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,      RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        drawBackground(g2);
        drawGrid(g2);
        drawHints(g2);
        drawPieces(g2);

        g2.dispose();
    }

    private void drawBackground(Graphics2D g2) {
        // Gradiente de madeira
        GradientPaint wood = new GradientPaint(
            0, 0, new Color(55, 35, 15),
            getWidth(), getHeight(), new Color(30, 18, 5)
        );
        g2.setPaint(wood);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    private void drawGrid(Graphics2D g2) {
        g2.setStroke(new BasicStroke(1.5f));
        g2.setColor(BOARD_LINE);

        // Linhas horizontais
        for (int r = 0; r <= Board.ROWS; r++) {
            int y = MARGIN + r * CELL_SIZE;
            g2.drawLine(MARGIN, y, MARGIN + Board.COLS * CELL_SIZE, y);
        }
        // Linhas verticais
        for (int c = 0; c <= Board.COLS; c++) {
            int x = MARGIN + c * CELL_SIZE;
            g2.drawLine(x, MARGIN, x, MARGIN + Board.ROWS * CELL_SIZE);
        }

        // Rótulos das colunas (A-F)
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(150, 120, 70));
        for (int c = 0; c < Board.COLS; c++) {
            String lbl = String.valueOf((char) ('A' + c));
            int cx = MARGIN + c * CELL_SIZE + CELL_SIZE / 2 - 4;
            g2.drawString(lbl, cx, MARGIN - 10);
        }
        // Rótulos das linhas (1-5)
        for (int r = 0; r < Board.ROWS; r++) {
            int cy = MARGIN + r * CELL_SIZE + CELL_SIZE / 2 + 5;
            g2.drawString(String.valueOf(r + 1), MARGIN - 22, cy);
        }
    }

    private void drawHints(Graphics2D g2) {
        // Seleção
        if (selectedRow >= 0) {
            int cx = cellCX(selectedCol);
            int cy = cellCY(selectedRow);
            // Anel dourado
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(SEL_GLOW);
            g2.drawOval(cx - PIECE_R - 4, cy - PIECE_R - 4, (PIECE_R + 4) * 2, (PIECE_R + 4) * 2);
        }

        // Movimentos válidos
        for (int[] mv : validMoves) {
            int cx = cellCX(mv[1]);
            int cy = cellCY(mv[0]);
            g2.setColor(MOVE_HINT);
            g2.fillOval(cx - PIECE_R / 2, cy - PIECE_R / 2, PIECE_R, PIECE_R);
        }

        // Hover
        if (hoverRow >= 0 && board.isEmpty(hoverRow, hoverCol)) {
            int cx = cellCX(hoverCol);
            int cy = cellCY(hoverRow);
            g2.setColor(HOVER_RING);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(cx - PIECE_R, cy - PIECE_R, PIECE_R * 2, PIECE_R * 2);
        }
    }

    private void drawPieces(Graphics2D g2) {
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                int val = board.getCell(r, c);
                if (val == 0) continue;

                int cx = cellCX(c);
                int cy = cellCY(r);
                boolean selected = (r == selectedRow && c == selectedCol);

                if (val == 1) {
                    drawPiece(g2, cx, cy, P1_FILL, P1_BORDER, selected);
                } else {
                    drawPiece(g2, cx, cy, P2_FILL, P2_BORDER, selected);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2, int cx, int cy, Color fill, Color border, boolean selected) {
        int r = PIECE_R;

        // Sombra
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(cx - r + 3, cy - r + 4, r * 2, r * 2);

        // Corpo
        RadialGradientPaint grad = new RadialGradientPaint(
            new Point(cx - r / 4, cy - r / 4),
            r * 1.1f,
            new float[]{0f, 1f},
            new Color[]{fill.brighter(), fill.darker()}
        );
        g2.setPaint(grad);
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);

        // Borda
        g2.setStroke(new BasicStroke(selected ? 3f : 1.5f));
        g2.setColor(selected ? SEL_GLOW : border);
        g2.drawOval(cx - r, cy - r, r * 2, r * 2);

        // Reflexo
        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillOval(cx - r / 2, cy - r + 4, r / 2, r / 3);
    }

    // -------------------------------------------------------
    // Utilitários de coordenadas
    // -------------------------------------------------------

    private int cellCX(int col) { return MARGIN + col * CELL_SIZE + CELL_SIZE / 2; }
    private int cellCY(int row) { return MARGIN + row * CELL_SIZE + CELL_SIZE / 2; }

    private int[] pixelToCell(int px, int py) {
        int col = (px - MARGIN) / CELL_SIZE;
        int row = (py - MARGIN) / CELL_SIZE;
        // Tolerância: aceitar clique dentro do quadrante
        if (row >= 0 && row < Board.ROWS && col >= 0 && col < Board.COLS) {
            // Confirmar que o clique não foi na borda externa
            int leftEdge  = MARGIN + col * CELL_SIZE;
            int topEdge   = MARGIN + row * CELL_SIZE;
            if (px >= leftEdge && px <= leftEdge + CELL_SIZE
             && py >= topEdge  && py <= topEdge + CELL_SIZE) {
                return new int[]{row, col};
            }
        }
        return null;
    }
}
