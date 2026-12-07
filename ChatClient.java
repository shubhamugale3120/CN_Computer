//Q18 done
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter server IP: ");
        String ip = sc.nextLine();

        Socket socket = new Socket(ip, 5000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        out.println(name);

        // Thread to receive messages
        Thread receiver = new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null)
                    System.out.println("\n" + msg);
            } catch (Exception e) {
                System.out.println("Connection closed.");
            }
        });

        receiver.start();

        System.out.println("Chat started. Type /quit to exit.");

        // Main thread sends messages
        while (true) {
            String msg = sc.nextLine();
            out.println(msg);

            if (msg.equalsIgnoreCase("/quit"))
                break;
        }

        socket.close();
        sc.close();
    }
}
