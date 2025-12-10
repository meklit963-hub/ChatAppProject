import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ChatServer {

    private static final int PORT = 5000;

    // keep clients as objects instead of raw writers
    private static final List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Chat server running on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket);

                ClientHandler handler = new ClientHandler(socket);

                synchronized (clients) {
                    clients.add(handler);
                }

                new Thread(handler).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    // send message to all clients
    private static void broadcast(String message) {
        synchronized (clients) {
            Iterator<ClientHandler> iterator = clients.iterator();

            while (iterator.hasNext()) {
                ClientHandler client = iterator.next();

                if (!client.send(message)) {
                    // remove disconnected/broken client
                    iterator.remove();
                }
            }
        }
    }

    // inner class to handle one client
    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String name = "Anonymous";

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                out.println("Enter your name:");
                String inputName = in.readLine();

                if (inputName != null && !inputName.trim().isEmpty()) {
                    name = inputName.trim();
                }

                broadcast(">> " + name + " joined the chat.");

                String msg;
                while ((msg = in.readLine()) != null) {

                    if (msg.equalsIgnoreCase("/quit")) {
                        break;
                    }

                    broadcast(name + ": " + msg);
                }

            } catch (IOException e) {
                System.out.println("Client lost: " + name);
            } finally {

                broadcast(">> " + name + " left the chat.");

                synchronized (clients) {
                    clients.remove(this);
                }

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        // returns false if the write fails → means remove client
        public boolean send(String message) {
            if (out != null) {
                out.println(message);
                return !out.checkError();
            }
            return false;
        }
    }
}
