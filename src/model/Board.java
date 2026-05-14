package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Lógica do tabuleiro Dara (5 linhas × 6 colunas).
 * Células: 0 = vazio, 1 = Jogador 1, 2 = Jogador 2.
 */
public class Board {

    public static final int ROWS = 5;
    public static final int COLS = 6;

    private final int[][] cells = new int[ROWS][COLS];

    // -------------------------------------------------------
    // Acesso às células
    // -------------------------------------------------------

    public int getCell(int row, int col) {
        return cells[row][col];
    }

    public boolean isEmpty(int row, int col) {
        return cells[row][col] == 0;
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    /** Sincroniza o estado interno com um array bidimensional externo. */
    public void loadFrom(int[][] board) {
        for (int r = 0; r < ROWS; r++) {
            System.arraycopy(board[r], 0, cells[r], 0, COLS);
        }
    }

    /** Exporta o tabuleiro como array (para serialização). */
    public int[][] toArray() {
        int[][] copy = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            System.arraycopy(cells[r], 0, copy[r], 0, COLS);
        }
        return copy;
    }

    // -------------------------------------------------------
    // Colocação de peças
    // -------------------------------------------------------


    public boolean isValidPlacement(int row, int col, int player) {
        if (!inBounds(row, col)) return false;
        if (!isEmpty(row, col)) return false;
        // Verifica se formaria 3 em linha (proibido na fase de colocação)
        cells[row][col] = player;
        boolean forms3 = checkThreeInLine(row, col, player);
        cells[row][col] = 0;
        return !forms3;
    }

    /** Coloca uma peça no tabuleiro sem validação. */
    public void placePiece(int row, int col, int player) {
        cells[row][col] = player;
    }

    // -------------------------------------------------------
    // Movimentação de peças
    // -------------------------------------------------------

    
    public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol, int player) {
        if (!inBounds(fromRow, fromCol) || !inBounds(toRow, toCol)) return false;
        if (cells[fromRow][fromCol] != player) return false;
        if (!isEmpty(toRow, toCol)) return false;
        // Deve ser adjacente ortogonalmente (distância Manhattan = 1)
        int dr = Math.abs(toRow - fromRow);
        int dc = Math.abs(toCol - fromCol);
        return dr + dc == 1;
    }

    /** Move uma peça sem validação. */
    public void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        cells[toRow][toCol] = cells[fromRow][fromCol];
        cells[fromRow][fromCol] = 0;
    }

    // -------------------------------------------------------
    // Captura
    // -------------------------------------------------------

    /** Remove uma peça do tabuleiro. */
    public void removePiece(int row, int col) {
        cells[row][col] = 0;
    }

    /**
     * Retorna a lista de posições das peças do jogador indicado.
     * Usado para exibir candidatos à captura.
     */
    public List<int[]> getPiecesOf(int player) {
        List<int[]> result = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (cells[r][c] == player) {
                    result.add(new int[]{r, c});
                }
            }
        }
        return result;
    }

    /**
     * Retorna todas as casas vazias adjacentes (ortogonalmente) a (row, col).
     * Útil para destacar movimentos válidos na GUI.
     */
    public List<int[]> getAdjacentEmpty(int row, int col) {
        List<int[]> result = new ArrayList<>();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : dirs) {
            int nr = row + d[0];
            int nc = col + d[1];
            if (inBounds(nr, nc) && isEmpty(nr, nc)) {
                result.add(new int[]{nr, nc});
            }
        }
        return result;
    }

    // -------------------------------------------------------
    // Verificação de 3 em linha
    // -------------------------------------------------------

    /**
     * Verifica se a posição (row, col) pertence a uma sequência de
     * 3 ou mais peças do mesmo jogador na horizontal ou vertical.
     */
    public boolean checkThreeInLine(int row, int col, int player) {
        return countInLine(row, col, player, 0, 1) >= 3   // horizontal
            || countInLine(row, col, player, 1, 0) >= 3;  // vertical
    }

    private int countInLine(int row, int col, int player, int dr, int dc) {
        int count = 1;
        // Direção positiva
        for (int step = 1; step < 6; step++) {
            int nr = row + dr * step;
            int nc = col + dc * step;
            if (!inBounds(nr, nc) || cells[nr][nc] != player) break;
            count++;
        }
        // Direção negativa
        for (int step = 1; step < 6; step++) {
            int nr = row - dr * step;
            int nc = col - dc * step;
            if (!inBounds(nr, nc) || cells[nr][nc] != player) break;
            count++;
        }
        return count;
    }

    // -------------------------------------------------------
    // Contagem
    // -------------------------------------------------------

    /** Conta quantas peças do jogador estão no tabuleiro. */
    public int countPieces(int player) {
        int count = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (cells[r][c] == player) count++;
            }
        }
        return count;
    }

    /**
     * Verifica se o jogador tem algum movimento válido disponível.
     * Se não tiver, o jogo deve passar a vez.
     */
    public boolean hasValidMove(int player) {
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (cells[r][c] == player) {
                    for (int[] d : dirs) {
                        int nr = r + d[0];
                        int nc = c + d[1];
                        if (inBounds(nr, nc) && isEmpty(nr, nc)) return true;
                    }
                }
            }
        }
        return false;
    }
}
