// DOne Q6
import java.net.*;
import java.util.*;

public class GoBackN {

    static int PORT = 5000;
    static int N = 5, W = 4;// is the total number of frames and window size

    // RECEIVER
    static void receiver() throws Exception {

        DatagramSocket ds = new DatagramSocket(PORT);
        int expected = 0;
        boolean dropped = false;

        System.out.println("Receiver started...");

        while (expected < N) {

            byte[] b = new byte[100];
            DatagramPacket p = new DatagramPacket(b, b.length);
            ds.receive(p);

            String msg = new String(p.getData(), 0, p.getLength());
            int seq = Integer.parseInt(msg.split(":")[1]);

            if (seq == 2 && !dropped) {
                dropped = true;
                System.out.println("Frame 2 lost!");
            }
            else if (seq == expected) {
                System.out.println("Received Frame: " + seq);
                expected++;
            }
            else {
                System.out.println("Discarded Frame: " + seq);
            }

            // Send cumulative ACK (next expected frame)
            byte[] ack = ("ACK:" + expected).getBytes();
            ds.send(new DatagramPacket(
                ack, ack.length, p.getAddress(), p.getPort()
            ));
            System.out.println("Sent ACK: " + expected);
        }

        ds.close();
    }

    // SENDER
    static void sender(String host) throws Exception {

        DatagramSocket ds = new DatagramSocket();
        ds.setSoTimeout(1500);

        InetAddress ip = InetAddress.getByName(host);

        int base = 0, next = 0;

        System.out.println("Sender started...");

        while (base < N) {

            // Send frames within the window
            while (next < base + W && next < N) {

                byte[] data = ("DATA:" + next).getBytes();
                ds.send(new DatagramPacket(data, data.length, ip, PORT));

                System.out.println("Sent Frame: " + next);
                next++;
            }

            try {
                byte[] b = new byte[100];
                DatagramPacket p = new DatagramPacket(b, b.length);
                ds.receive(p);

                String msg = new String(b, 0, p.getLength());
                int ack = Integer.parseInt(msg.split(":")[1]);

                if (ack > base) {
                    base = ack;
                    System.out.println("Received ACK: " + ack);
                }

            } catch (SocketTimeoutException e) {

                System.out.println("Timeout! Resending from Frame " + base);

                // Go Back N: resend all outstanding frames
                for (int i = base; i < next; i++) {
                    byte[] data = ("DATA:" + i).getBytes();
                    ds.send(new DatagramPacket(data, data.length, ip, PORT));
                    System.out.println("Resent Frame: " + i);
                }
            }
        }

        System.out.println("All frames transmitted successfully.");
        ds.close();
    }

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("1. Receiver");
        System.out.println("2. Sender");
        System.out.print("Enter choice: ");

        int choice = sc.nextInt();

        if (choice == 1) {
            receiver();
        }
        else if (choice == 2) {
            String host = args.length > 0 ? args[0] : "127.0.0.1";
            sender(host);
        }
        else {
            System.out.println("Invalid choice");
        }

        sc.close();
    }
}
