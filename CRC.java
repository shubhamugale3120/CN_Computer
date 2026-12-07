
import java.net.*;
import java.util.*;
import java.util.Base64;

public class CRC {
    static final int PORT = 5000;

    // Calculate CRC-8
    static int calculateCRC(byte[] data) {
        int crc = 0;

        for (byte b : data) {
            crc ^= b & 255;

            for (int i = 0; i < 8; i++) {
                if ((crc & 128) != 0)
                    crc = (crc << 1) ^ 0x07;
                else
                    crc <<= 1;

                crc &= 255;
            }
        }
        return crc;
    }

    // Receiver
    static void receiver() throws Exception {
        DatagramSocket s = new DatagramSocket(PORT);
        boolean corrupt = true;

        System.out.println("Receiver started...");

        while (true) {
            byte[] b = new byte[2048];
            DatagramPacket p = new DatagramPacket(b, b.length);
            s.receive(p);

            String msg = new String(b, 0, p.getLength());
            String[] a = msg.split(":");

            byte[] data = Base64.getDecoder().decode(a[1]);
            int receivedCRC = Integer.parseInt(a[2], 16);

            // Simulate an error on first attempt
            if (corrupt) {
                data[0] ^= 1;
                corrupt = false;
                System.out.println("Error introduced in data!");
            }

            int calculatedCRC = calculateCRC(data);
            String reply;

            if (calculatedCRC == receivedCRC) {
                System.out.println("CRC matched. Data: "
                        + new String(data));
                reply = "ACK";
            } else {
                System.out.println("CRC mismatch! Error detected.");
                reply = "NACK";
            }

            byte[] ack = reply.getBytes();
            s.send(new DatagramPacket(
                ack, ack.length, p.getAddress(), p.getPort()));
        }
    }

    // Sender
    static void sender() throws Exception {
        Scanner sc = new Scanner(System.in);
        DatagramSocket s = new DatagramSocket();
        s.setSoTimeout(3000);

        System.out.print("Enter receiver IP: ");
        InetAddress ip = InetAddress.getByName(sc.next());

        sc.nextLine();
        System.out.print("Enter message: ");
        byte[] data = sc.nextLine().getBytes();

        int crc = calculateCRC(data);

        String frame = "DATA:"
                + Base64.getEncoder().encodeToString(data)
                + ":" + String.format("%02X", crc);

        System.out.println("Calculated CRC: "
                + String.format("%02X", crc));

        while (true) {
            byte[] b = frame.getBytes();
            s.send(new DatagramPacket(b, b.length, ip, PORT));
            System.out.println("Data sent...");

            try {
                byte[] ack = new byte[100];
                DatagramPacket p = new DatagramPacket(ack, ack.length);
                s.receive(p);

                String reply = new String(
                    p.getData(), 0, p.getLength());

                if (reply.equals("ACK")) {
                    System.out.println("ACK received. Transmission successful!");
                    break;
                } else {
                    System.out.println("NACK received. Retransmitting...");
                }

            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Retransmitting...");
            }
        }

        s.close();
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("1. Receiver");
        System.out.println("2. Sender");
        System.out.print("Enter choice: ");

        int choice = sc.nextInt();

        if (choice == 1)
            receiver();
        else
            sender();
    }
}
