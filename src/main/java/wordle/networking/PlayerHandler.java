package wordle.networking;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class PlayerHandler implements Runnable {

    private Socket playerOneSocket;
    private Socket playerTwoSocket;

    public PlayerHandler(Socket playerOneSocket, Socket playerTwoSocket) {
        this.playerOneSocket = playerOneSocket;
        this.playerTwoSocket = playerTwoSocket;
    }

    public void run() {
        try (
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(playerOneSocket.getInputStream()));
            PrintWriter writer = new PrintWriter(playerTwoSocket.getOutputStream(), true);
        ) {
        
        }
         catch (Exception e) {
        }
    }
    
}
