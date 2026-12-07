//Q19 done

import java.net.*;
import java.util.Scanner;

public class UDPChatClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter server IP: ");
        InetAddress ip = InetAddress.getByName(sc.nextLine());//use InetAddress to get the server IP address

        DatagramSocket socket = new DatagramSocket();

        // Thread to receive messages
        Thread receiver = new Thread(() -> {
            try {
                while (true) {
                    byte[] data = new byte[1024];
                    DatagramPacket packet =
                            new DatagramPacket(data, data.length);

                    socket.receive(packet);//use the same socket to receive messages from the server

                    String msg = new String(
                        packet.getData(), 0, packet.getLength());

                    System.out.println("\n" + msg);
                }
            } catch (Exception e) {
                System.out.println("Receiver stopped.");
            }
        });

        receiver.start();

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        System.out.println("Chat started. Type /quit to exit.");

        while (true) {
            String msg = sc.nextLine();

            String message = name + ": " + msg;
            byte[] data = message.getBytes();

            DatagramPacket packet =
                new DatagramPacket(data, data.length, ip, 5000);

            socket.send(packet);//use the same socket to send messages to the server

            if (msg.equalsIgnoreCase("/quit"))
                break;
        }

        socket.close();
        sc.close();
    }
}
