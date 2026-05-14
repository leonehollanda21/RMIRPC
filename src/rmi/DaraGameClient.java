package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;


public interface DaraGameClient extends Remote {

    // -------------------------------------------------------
    // Handshake e registro
    // -------------------------------------------------------


    void registerPeer(DaraGameClient peer, String playerName) throws RemoteException;

    String getPlayerName() throws RemoteException;

    // -------------------------------------------------------
    // Fase de Colocação
    // -------------------------------------------------------


    void receivePlacement(int row, int col) throws RemoteException;

    // -------------------------------------------------------
    // Fase de Movimentação
    // -------------------------------------------------------


    void receiveMovement(int fromRow, int fromCol, int toRow, int toCol) throws RemoteException;

    // -------------------------------------------------------
    // Captura
    // -------------------------------------------------------


    void receiveCaptureResult(int row, int col) throws RemoteException;

    // -------------------------------------------------------
    // Chat
    // -------------------------------------------------------


    void receiveChatMessage(String playerName, String message) throws RemoteException;

    // -------------------------------------------------------
    // Desistência
    // -------------------------------------------------------


    void receiveResign() throws RemoteException;
}
