import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {

    private static final String SERVER_HOST = "localhost"; // change to server IP if needed
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("Connecting to chat server " + SERVER_HOST + ":" + SERVER_PORT + "...");

        try (
                Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in))
        ) {

            System.out.println("Connected to chat server.");

            // Thread to listen for messages from server
            Thread listener = new Thread(() -> {
                try {
                    String msgFromServer;
                    while ((msgFromServer = serverIn.readLine()) != null) {
                        System.out.println(msgFromServer);
                    }
                } catch (IOException e) {
                    System.out.println("Connection closed by server.");
                }
            });
            listener.setDaemon(true); // exits when main thread exits
            listener.start();

            // Main loop: read from user and send to server
            String userInput;
            while ((userInput = userIn.readLine()) != null) {
                serverOut.println(userInput);
                if (userInput.equalsIgnoreCase("/quit")) {
                    break;
                }
            }

            System.out.println("Exiting chat...");

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
           System.err.println("Error: " + e.getMessage());
        }
    }
}