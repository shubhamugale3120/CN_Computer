// Done Q5
import java.net.*;
import java.util.Scanner;

public class OneBitARQ {

    static int PORT = 5000;

    // RECEIVER
    static void receiver() throws Exception {

        DatagramSocket ds = new DatagramSocket(PORT);
        int expected = 0;
        boolean dropped = false;

        System.out.println("Receiver started...");

        while (true) {

            byte[] b = new byte[100];
            DatagramPacket p = new DatagramPacket(b, b.length);
            ds.receive(p);

            String msg = new String(b, 0, p.getLength());
            String[] parts = msg.split(":");

            int seq = Integer.parseInt(parts[1]);

            // Intentionally drop first transmission of frame 1
            if (seq == 1 && !dropped) {
                dropped = true;
                System.out.println("Frame 1 lost!");
                continue;
            }

            if (seq == expected) {
                System.out.println("Received Frame: " + seq);
                expected = 1 - expected;
            } else {
                System.out.println("Duplicate frame discarded: " + seq);
            }

            // Send ACK for next expected sequence number
            byte[] ack = ("ACK:" + expected).getBytes();

            ds.send(new DatagramPacket(
                ack, ack.length, p.getAddress(), p.getPort()
            ));

            System.out.println("Sent ACK: " + expected);
        }
    }

    // SENDER
    static void sender(String host) throws Exception {

        DatagramSocket ds = new DatagramSocket();
        ds.setSoTimeout(2000);

        InetAddress ip = InetAddress.getByName(host);

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();

        int seq = 0;

        for (int i = 0; i < n; i++) {

            while (true) {

                // Send frame
                String data = "FRAME:" + seq;
                byte[] b = data.getBytes();

                ds.send(new DatagramPacket(
                    b, b.length, ip, PORT
                ));

                System.out.println("Sent Frame: " + seq);

                try {

                    byte[] ackData = new byte[100];
                    DatagramPacket ackPacket =
                        new DatagramPacket(ackData, ackData.length);

                    ds.receive(ackPacket);

                    String ackMsg = new String(
                        ackData, 0, ackPacket.getLength()
                    );

                    int ack = Integer.parseInt(
                        ackMsg.split(":")[1]
                    );

                    if (ack == 1 - seq) {
                        System.out.println("Received ACK: " + ack);
                        seq = 1 - seq;
                        break;
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println("Timeout! Retransmitting Frame: " + seq);
                }
            }
        }

        System.out.println("All frames transmitted successfully.");
        ds.close();
        sc.close();
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("1. Receiver");
        System.out.println("2. Sender");
        System.out.print("Enter choice: ");

        int choice = sc.nextInt();

        if (choice == 1) {
            receiver();
        } else if (choice == 2) {
            String host = args.length > 0 ? args[0] : "127.0.0.1";
            sender(host);
        } else {
            System.out.println("Invalid choice");
        }
    }
}
