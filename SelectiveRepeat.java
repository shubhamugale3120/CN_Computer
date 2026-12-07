// Done Q7
import java.net.*;
import java.util.*;

public class SelectiveRepeat {
    static final int PORT = 5000, N = 6, W = 4;

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("1. Receiver");
        System.out.println("2. Sender");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        if (choice == 1) receiver();
        else sender();
    }

    // RECEIVER
    static void receiver() throws Exception {
        DatagramSocket s = new DatagramSocket(PORT);
        boolean[] received = new boolean[N];
        boolean dropped = false;

        System.out.println("Receiver started...");

        while (true) {
            byte[] b = new byte[100];
            DatagramPacket p = new DatagramPacket(b, b.length);
            s.receive(p);

            String msg = new String(p.getData(), 0, p.getLength());
            String[] a = msg.split(":");
            int seq = Integer.parseInt(a[1]);

            // Intentionally drop frame 2 once
            if (seq == 2 && !dropped) {
                dropped = true;
                System.out.println("Frame 2 intentionally dropped");
                continue;
            }

            if (!received[seq]) {
                received[seq] = true;
                System.out.println("Frame " + seq + " received");
            } else {
                System.out.println("Duplicate frame " + seq);
            }

            // Send individual ACK
            byte[] ack = ("ACK:" + seq).getBytes();
            s.send(new DatagramPacket(
                ack, ack.length, p.getAddress(), p.getPort()));
        }
    }

    // SENDER
    static void sender() throws Exception {
        Scanner sc = new Scanner(System.in);
        DatagramSocket s = new DatagramSocket();
        s.setSoTimeout(1500);

        System.out.print("Enter receiver IP (127.0.0.1 for same PC): ");
        String host = sc.next();

        InetAddress ip = InetAddress.getByName(host);
        boolean[] acked = new boolean[N];
        boolean[] sent = new boolean[N];

        int base = 0, next = 0;

        while (base < N) {

            // Send frames within window
            while (next < base + W && next < N) {
                String msg = "FRAME:" + next;
                byte[] b = msg.getBytes();

                s.send(new DatagramPacket(b, b.length, ip, PORT));
                System.out.println("Sent frame " + next);

                sent[next] = true;
                next++;
            }

            // Receive individual ACK
            try {
                byte[] b = new byte[100];
                DatagramPacket p = new DatagramPacket(b, b.length);
                s.receive(p);

                String msg = new String(p.getData(), 0, p.getLength());
                int ack = Integer.parseInt(msg.split(":")[1]);

                if (ack >= 0 && ack < N) {
                    acked[ack] = true;
                    System.out.println("ACK received for frame " + ack);
                }

                // Slide window over consecutively ACKed frames
                while (base < N && acked[base]) {
                    base++;
                }

            } catch (SocketTimeoutException e) {
                // Retransmit only unacknowledged frames
                for (int i = base; i < next; i++) {
                    if (sent[i] && !acked[i]) {
                        String msg = "FRAME:" + i;
                        byte[] b = msg.getBytes();

                        s.send(new DatagramPacket(b, b.length, ip, PORT));
                        System.out.println("Retransmitting frame " + i);
                    }
                }
            }
        }

        System.out.println("All frames transmitted successfully!");
        s.close();
    }
}
