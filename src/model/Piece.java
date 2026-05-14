package model;

/**
 * Representa o conteúdo de uma célula do tabuleiro.
 */
public enum Piece {
    EMPTY(0),
    PLAYER1(1),
    PLAYER2(2);

    public final int value;

    Piece(int value) {
        this.value = value;
    }

    public static Piece fromValue(int v) {
        for (Piece p : values()) {
            if (p.value == v) return p;
        }
        return EMPTY;
    }

    /** Retorna o jogador adversário. */
    public Piece opponent() {
        if (this == PLAYER1) return PLAYER2;
        if (this == PLAYER2) return PLAYER1;
        return EMPTY;
    }

    /** Retorna true se esta peça pertence a um jogador (não é vazia). */
    public boolean isPlayer() {
        return this != EMPTY;
    }
}
