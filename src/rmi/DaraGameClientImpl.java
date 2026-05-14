package rmi;

import game.GameController;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementação da interface RMI {@link DaraGameClient}.
 * Cada instância é exportada como objeto remoto e recebe
 * as chamadas do adversário, delegando-as ao {@link GameController}.
 */
public class DaraGameClientImpl extends UnicastRemoteObject implements DaraGameClient {

    private final GameController controller;
    private final String playerName;

    public DaraGameClientImpl(GameController controller, String playerName) throws RemoteException {
        super();
        this.controller = controller;
        this.playerName = playerName;
    }

    // -------------------------------------------------------
    // Handshake
    // -------------------------------------------------------

    @Override
    public void registerPeer(DaraGameClient peer, String peerName) throws RemoteException {
        controller.onPeerConnected(peer, peerName);
    }

    @Override
    public String getPlayerName() throws RemoteException {
        return playerName;
    }

    // -------------------------------------------------------
    // Fase de Colocação
    // -------------------------------------------------------

    @Override
    public void receivePlacement(int row, int col) throws RemoteException {
        controller.onReceivePlacement(row, col);
    }

    // -------------------------------------------------------
    // Fase de Movimentação
    // -------------------------------------------------------

    @Override
    public void receiveMovement(int fromRow, int fromCol, int toRow, int toCol) throws RemoteException {
        controller.onReceiveMovement(fromRow, fromCol, toRow, toCol);
    }

    // -------------------------------------------------------
    // Captura
    // -------------------------------------------------------

    @Override
    public void receiveCaptureResult(int row, int col) throws RemoteException {
        controller.onReceiveCaptureResult(row, col);
    }

    // -------------------------------------------------------
    // Chat
    // -------------------------------------------------------

    @Override
    public void receiveChatMessage(String senderName, String message) throws RemoteException {
        controller.onReceiveChatMessage(senderName, message);
    }

    // -------------------------------------------------------
    // Desistência
    // -------------------------------------------------------

    @Override
    public void receiveResign() throws RemoteException {
        controller.onReceiveResign();
    }
}
