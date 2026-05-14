package model;

import java.io.Serializable;

/**
 * Estado serializável do jogo, trafegado via RMI.
 */
public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MAX_PIECES = 12;

    /** Tabuleiro: 0 = vazio, 1 = jogador 1, 2 = jogador 2 */
    public int[][] board = new int[Board.ROWS][Board.COLS];

    /** Jogador com turno atual (1 ou 2). */
    public int currentPlayer = 1;

    /** Fase atual do jogo. */
    public GamePhase phase = GamePhase.PLACEMENT;

    /** Peças já colocadas por cada jogador na fase de colocação. */
    public int piecesPlaced1 = 0;
    public int piecesPlaced2 = 0;

    /** Peças atualmente no tabuleiro (decrementam com capturas). */
    public int piecesOnBoard1 = 0;
    public int piecesOnBoard2 = 0;

    /**
     * Indica que o jogador que acabou de mover formou 3 em linha
     * e está prestes a realizar uma captura (o adversário aguarda).
     */
    public boolean waitingForCapture = false;

    /** Jogo encerrado. */
    public boolean gameOver = false;

    /** Número do vencedor (1 ou 2), 0 se jogo em curso. */
    public int winner = 0;

    // -------------------------------------------------------
    // Helpers
    // -------------------------------------------------------

    /** Retorna o número do oponente do jogador dado. */
    public static int opponentOf(int player) {
        return player == 1 ? 2 : 1;
    }

    /** Retorna quantas peças o jogador dado tem no tabuleiro. */
    public int piecesOf(int player) {
        return player == 1 ? piecesOnBoard1 : piecesOnBoard2;
    }

    /** Retorna quantas peças o jogador já colocou (fase PLACEMENT). */
    public int placedOf(int player) {
        return player == 1 ? piecesPlaced1 : piecesPlaced2;
    }

    /** Verifica se todos as peças de ambos os jogadores foram colocadas. */
    public boolean allPiecesPlaced() {
        return piecesPlaced1 >= MAX_PIECES && piecesPlaced2 >= MAX_PIECES;
    }

    /** Copia superficial do estado (para referência histórica). */
    public GameState copy() {
        GameState s = new GameState();
        s.board = new int[Board.ROWS][Board.COLS];
        for (int r = 0; r < Board.ROWS; r++) {
            System.arraycopy(this.board[r], 0, s.board[r], 0, Board.COLS);
        }
        s.currentPlayer = this.currentPlayer;
        s.phase = this.phase;
        s.piecesPlaced1 = this.piecesPlaced1;
        s.piecesPlaced2 = this.piecesPlaced2;
        s.piecesOnBoard1 = this.piecesOnBoard1;
        s.piecesOnBoard2 = this.piecesOnBoard2;
        s.waitingForCapture = this.waitingForCapture;
        s.gameOver = this.gameOver;
        s.winner = this.winner;
        return s;
    }
}
