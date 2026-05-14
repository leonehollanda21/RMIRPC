package game;

import gui.CaptureDialog;
import gui.MainWindow;
import model.Board;
import model.GamePhase;
import model.GameState;
import rmi.DaraGameClient;

import javax.swing.*;
import java.rmi.RemoteException;
import java.util.List;


public class GameController {

    private final Board board = new Board();
    private final GameState state = new GameState();

    private final int localPlayer;         // 1 ou 2
    private final String localPlayerName;

    private DaraGameClient remotePeer;
    private String remotePeerName = "Adversário";

    private MainWindow mainWindow;

    // Peça selecionada na fase de movimentação
    private int selectedRow = -1;
    private int selectedCol = -1;


    public GameController(int localPlayer, String localPlayerName) {
        this.localPlayer = localPlayer;
        this.localPlayerName = localPlayerName;
    }

    public void setMainWindow(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
    }

    // Conexão P2P

    /**
     * Dispara o início da partida na thread da GUI.
     */
    public void onPeerConnected(DaraGameClient peer, String peerName) {
        this.remotePeer = peer;
        this.remotePeerName = peerName;
        SwingUtilities.invokeLater(() -> {
            if (mainWindow != null) {
                mainWindow.onGameStart(peerName);
            }
        });
    }

    // -------------------------------------------------------
    // Ações locais (chamadas pela GUI)
    // -------------------------------------------------------

    /**
     * Processa o clique do jogador local em uma célula do tabuleiro.
     */
    public void handleCellClick(int row, int col) {
        if (state.gameOver) return;
        if (remotePeer == null) return;
        if (state.currentPlayer != localPlayer) return; 
        if (state.waitingForCapture) return;           
        if (state.phase == GamePhase.PLACEMENT) {
            handlePlacementClick(row, col);
        } else {
            handleMovementClick(row, col);
        }
    }

    // --- Fase de Colocação ---

    private void handlePlacementClick(int row, int col) {
        if (!board.isValidPlacement(row, col, localPlayer)) {
            mainWindow.showWarning("Posição inválida!\nNão é permitido formar 3 em linha na colocação.");
            return;
        }

        board.placePiece(row, col, localPlayer);
        incrementPlaced(localPlayer);
        state.currentPlayer = GameState.opponentOf(localPlayer);

        try {
            remotePeer.receivePlacement(row, col);
        } catch (RemoteException e) {
            handleConnectionError(e);
            return;
        }

        refreshUI();
    }

    // --- Fase de Movimentação ---

    private void handleMovementClick(int row, int col) {
        int cellValue = board.getCell(row, col);

        if (selectedRow == -1) {
            // Nenhuma peça selecionada — tentar selecionar
            if (cellValue == localPlayer) {
                selectedRow = row;
                selectedCol = col;
                List<int[]> validMoves = board.getAdjacentEmpty(row, col);
                mainWindow.setSelection(row, col, validMoves);
            }
            return;
        }

        // Já há uma peça selecionada
        if (row == selectedRow && col == selectedCol) {
            // Clicou na mesma — desseleciona
            clearSelection();
            return;
        }

        if (cellValue == localPlayer) {
            // Seleciona outra peça própria
            selectedRow = row;
            selectedCol = col;
            List<int[]> validMoves = board.getAdjacentEmpty(row, col);
            mainWindow.setSelection(row, col, validMoves);
            return;
        }

        // Tentar mover
        if (!board.isValidMove(selectedRow, selectedCol, row, col, localPlayer)) {
            mainWindow.showWarning("Movimento inválido!\nMova apenas para casas adjacentes vazias.");
            return;
        }

        int fromRow = selectedRow;
        int fromCol = selectedCol;
        clearSelection();

        board.movePiece(fromRow, fromCol, row, col);

        if (board.checkThreeInLine(row, col, localPlayer)) {
            // Formou 3 em linha — precisa capturar
            state.waitingForCapture = true;
            refreshUI();
            performCapture(fromRow, fromCol, row, col);
        } else {
            // Movimento normal
            state.currentPlayer = GameState.opponentOf(localPlayer);
            sendMovement(fromRow, fromCol, row, col);
            refreshUI();
        }
    }

    /** Abre o diálogo de captura e aplica o resultado. */
    private void performCapture(int fromRow, int fromCol, int toRow, int toCol) {
        int opponentPlayer = GameState.opponentOf(localPlayer);
        List<int[]> capturable = board.getPiecesOf(opponentPlayer);

        // Diálogo modal — bloqueia até o jogador escolher
        CaptureDialog dialog = new CaptureDialog(mainWindow, capturable, board);
        dialog.setVisible(true);
        int[] chosen = dialog.getChosenPiece();

        if (chosen == null) {
            // Não deveria acontecer — usa primeiro disponível como fallback
            chosen = capturable.get(0);
        }

        board.removePiece(chosen[0], chosen[1]);
        syncPieceCounts();

        final int captureRow = chosen[0];
        final int captureCol = chosen[1];

        // Envia movimento + resultado da captura ao adversário
        try {
            remotePeer.receiveMovement(fromRow, fromCol, toRow, toCol);
            remotePeer.receiveCaptureResult(captureRow, captureCol);
        } catch (RemoteException e) {
            handleConnectionError(e);
            return;
        }

        state.waitingForCapture = false;
        state.currentPlayer = GameState.opponentOf(localPlayer);

        // Verificar condição de vitória
        if (state.piecesOf(opponentPlayer) <= 2) {
            state.gameOver = true;
            state.winner = localPlayer;
            refreshUI();
            mainWindow.showVictory(localPlayerName);
            return;
        }

        refreshUI();
    }

    // -------------------------------------------------------
    // Chat e Desistência
    // -------------------------------------------------------

    /** Envia mensagem de chat para o adversário. */
    public void handleSendChat(String message) {
        mainWindow.addChatMessage(localPlayerName, message);
        try {
            remotePeer.receiveChatMessage(localPlayerName, message);
        } catch (RemoteException e) {
            handleConnectionError(e);
        }
    }

    /** Processa desistência local. */
    public void handleResign() {
        if (state.gameOver) return;
        int confirm = JOptionPane.showConfirmDialog(
            mainWindow,
            "Tem certeza que deseja desistir?",
            "Desistir",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        state.gameOver = true;
        try {
            if (remotePeer != null) remotePeer.receiveResign();
        } catch (RemoteException ignored) { }
        mainWindow.showDefeat("Você desistiu. " + remotePeerName + " venceu!");
    }

    // -------------------------------------------------------
    // Recebimento de eventos RMI (chamados pela DaraGameClientImpl)
    // -------------------------------------------------------

    /** Adversário colocou uma peça. */
    public void onReceivePlacement(int row, int col) {
        int remotePlayer = GameState.opponentOf(localPlayer);
        board.placePiece(row, col, remotePlayer);
        incrementPlaced(remotePlayer);
        state.currentPlayer = localPlayer;
        SwingUtilities.invokeLater(this::refreshUI);
    }

    /** Adversário moveu uma peça. */
    public void onReceiveMovement(int fromRow, int fromCol, int toRow, int toCol) {
        int remotePlayer = GameState.opponentOf(localPlayer);
        board.movePiece(fromRow, fromCol, toRow, toCol);

        // Se o adversário formou 3 em linha, a próxima chamada será receiveCaptureResult.
        // Por enquanto sinalizamos que estamos aguardando.
        if (board.checkThreeInLine(toRow, toCol, remotePlayer)) {
            state.waitingForCapture = true;
        } else {
            state.currentPlayer = localPlayer;
        }

        SwingUtilities.invokeLater(this::refreshUI);
    }

    /** Adversário removeu uma peça (resultado de captura dele). */
    public void onReceiveCaptureResult(int row, int col) {
        board.removePiece(row, col);
        syncPieceCounts();

        state.waitingForCapture = false;
        state.currentPlayer = localPlayer;

        SwingUtilities.invokeLater(() -> {
            // Verificar se perdemos (≤2 peças)
            if (state.piecesOf(localPlayer) <= 2) {
                state.gameOver = true;
                state.winner = GameState.opponentOf(localPlayer);
                refreshUI();
                mainWindow.showDefeat(remotePeerName + " venceu!");
                return;
            }
            refreshUI();
        });
    }

    /** Adversário enviou mensagem de chat. */
    public void onReceiveChatMessage(String senderName, String message) {
        SwingUtilities.invokeLater(() -> mainWindow.addChatMessage(senderName, message));
    }

    /** Adversário desistiu. */
    public void onReceiveResign() {
        state.gameOver = true;
        state.winner = localPlayer;
        SwingUtilities.invokeLater(() -> {
            refreshUI();
            mainWindow.showVictory(localPlayerName + " (adversário desistiu)");
        });
    }

    // -------------------------------------------------------
    // Helpers internos
    // -------------------------------------------------------

    private void incrementPlaced(int player) {
        if (player == 1) state.piecesPlaced1++;
        else             state.piecesPlaced2++;
        syncPieceCounts();
        if (state.allPiecesPlaced()) {
            state.phase = GamePhase.MOVEMENT;
        }
    }

    private void syncPieceCounts() {
        state.piecesOnBoard1 = board.countPieces(1);
        state.piecesOnBoard2 = board.countPieces(2);
        // Sincroniza o array do estado
        int[][] arr = board.toArray();
        for (int r = 0; r < Board.ROWS; r++) {
            System.arraycopy(arr[r], 0, state.board[r], 0, Board.COLS);
        }
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        mainWindow.clearSelection();
    }

    private void sendMovement(int fromRow, int fromCol, int toRow, int toCol) {
        try {
            remotePeer.receiveMovement(fromRow, fromCol, toRow, toCol);
        } catch (RemoteException e) {
            handleConnectionError(e);
        }
    }

    private void refreshUI() {
        syncPieceCounts();
        if (mainWindow != null) {
            mainWindow.updateBoard(board, state);
        }
    }

    private void handleConnectionError(Exception e) {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(
                mainWindow,
                "Erro de conexão com o adversário:\n" + e.getMessage(),
                "Erro RMI",
                JOptionPane.ERROR_MESSAGE
            )
        );
    }

    // -------------------------------------------------------
    // Getters para a GUI
    // -------------------------------------------------------

    public int getLocalPlayer()       { return localPlayer; }
    public String getLocalPlayerName(){ return localPlayerName; }
    public String getRemotePeerName() { return remotePeerName; }
    public GameState getState()       { return state; }
    public Board getBoard()           { return board; }
    public boolean isMyTurn()         { return state.currentPlayer == localPlayer && !state.gameOver; }
}
