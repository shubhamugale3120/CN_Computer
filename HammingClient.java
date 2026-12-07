
import java.io.*;
import java.net.*;
import java.util.*;

public class HammingClient {

    public static void main(String[] args) {

        final int PORT = 5000;

        String host = (args.length > 0)
                      ? args[0] : "127.0.0.1";

        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT)) {

            System.out.println("Connected to Hamming Server.");
            System.out.println("Enter your message: ");
            String message = sc.nextLine();

            if (message.isEmpty()) {
                System.out.println("Message cannot be empty.");
                return;
            }

            // Encode each character
            ArrayList<String> blocks = new ArrayList<>();

            for (int i = 0; i < message.length(); i++) {
                blocks.add(HammingUtil.encode(message.charAt(i)));
            }

            System.out.println("\nEncoded Hamming blocks:");

            for (int i = 0; i < blocks.size(); i++) {
                System.out.println(
                    message.charAt(i) + " = " + blocks.get(i)
                );
            }

            // Ask where to introduce an error
            System.out.print(
                "\nEnter character number for error (0 = no error): "
            );

            int charNumber = sc.nextInt();

            if (charNumber >= 1 && charNumber <= blocks.size()) {

                System.out.print(
                    "Enter bit position to flip (1-11): "
                );

                int bitPosition = sc.nextInt();

                if (bitPosition < 1 || bitPosition > 11) {
                    System.out.println("Invalid bit position.");
                    return;
                }

                String block = blocks.get(charNumber - 1);

                int index = bitPosition - 1;

                char oldBit = block.charAt(index);

                char newBit = (oldBit == '0') ? '1' : '0';

                StringBuilder changed =
                    new StringBuilder(block);

                changed.setCharAt(index, newBit);

                blocks.set(charNumber - 1, changed.toString());

                System.out.println("\nIntentional error introduced!");
                System.out.println("Character number: " + charNumber);
                System.out.println("Bit position: " + bitPosition);
                System.out.println("Corrupted block: " +
                                   blocks.get(charNumber - 1));
            } else if (charNumber != 0) {
                System.out.println("Invalid character number.");
                return;
            }

            // Prepare encoded message
            String encodedMessage = String.join(" ", blocks);

            System.out.println("\nSending data:");
            System.out.println(encodedMessage);

            // Send encoded data to server
            PrintWriter output = new PrintWriter(
                socket.getOutputStream(), true
            );

            BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            output.println(encodedMessage);

            // Receive server response
            String response = input.readLine();

            System.out.println("\nServer response:");
            System.out.println(response);

        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
