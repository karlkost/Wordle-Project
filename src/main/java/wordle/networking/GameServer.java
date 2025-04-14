package wordle.networking;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {

    public static final int PORT = 12345;

    public static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {  

            // printing out a success message
            System.out.println("Server Started! Waiting for connections!");

            // accepting connections from both players
            Socket player1 = serverSocket.accept();
            System.out.println("Player 1 has connected!");

            Socket player2 = serverSocket.accept();
            System.out.println("Player 2 has connected!");

            // creating threads for both players
            new Thread(new PlayerHandler(player1, player2)).start();
            new Thread(new PlayerHandler(player2, player1)).start();


        } catch (IOException e) {
            e.printStackTrace();  
        }
    }
}
