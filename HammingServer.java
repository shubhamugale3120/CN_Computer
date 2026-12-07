
import java.io.*;
import java.net.*;

public class HammingServer {

    public static void main(String[] args) {

        final int PORT = 5000;

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Hamming Server started...");
            System.out.println("Waiting for client...");

            try (
                Socket socket = serverSocket.accept();

                BufferedReader input = new BufferedReader(  
                    new InputStreamReader(
                        socket.getInputStream()//use to read data from the client
                    )
                );

                PrintWriter output = new PrintWriter(   //use to send data to the client
                    socket.getOutputStream(), true
                )
            ) {

                System.out.println("Client connected: " +
                                   socket.getInetAddress());        // Receive message from client

                // Receive encoded blocks
                String received = input.readLine();

                System.out.println("\nReceived encoded data:");
                System.out.println(received);

                String[] blocks = received.trim().split("\\s+");

                StringBuilder originalMessage =
                    new StringBuilder();

                System.out.println("\nDecoding each block:");

                for (int i = 0; i < blocks.length; i++) {

                    System.out.println(
                        "\nCharacter " + (i + 1)
                    );

                    String decoded =
                        HammingUtil.decode(blocks[i]);

                    originalMessage.append(decoded);
                }

                System.out.println("\nOriginal message: " +
                                   originalMessage);

                output.println(
                    "Decoded message: " + originalMessage
                );
            }

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
