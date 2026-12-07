//Q18 done
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class ChatServer {
    static final int PORT = 5000;

    static CopyOnWriteArraySet<ClientHandler> clients =
            new CopyOnWriteArraySet<>();

    static void broadcast(String msg) {
        for (ClientHandler c : clients)
            c.send(msg);
    }

    static class ClientHandler extends Thread {
        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String name;

        ClientHandler(Socket s) throws Exception {
            socket = s;
            in = new BufferedReader(
                new InputStreamReader(s.getInputStream()));
            out = new PrintWriter(s.getOutputStream(), true);
        }

        synchronized void send(String msg) {
            out.println(msg);
        }

        public void run() {
            try {
                name = in.readLine();
                clients.add(this);

                System.out.println(name + " connected.");
                broadcast(name + " joined the chat!");

                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.equalsIgnoreCase("/quit"))
                        break;

                    broadcast(name + ": " + msg);
                }
            } catch (Exception e) {
                System.out.println("Client disconnected.");
            } finally {
                clients.remove(this);
                if (name != null)
                    broadcast(name + " left the chat!");

                try {
                    socket.close();
                } catch (Exception e) {
                    // Ignore close error
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Chat Server started on port " + PORT);

        while (true) {
            Socket s = server.accept();
            System.out.println("New client connected.");

            new ClientHandler(s).start();
        }
    }
}
