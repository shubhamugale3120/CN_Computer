
import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class UDPFileTransfer {
    static final int PORT = 5000;
    static final int SIZE = 1024;
    static Scanner sc = new Scanner(System.in);

    // Create a packet: type + sequence number + data
    static byte[] makePacket(int type, int seq, byte[] data)
            throws Exception {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(b);
        d.writeByte(type);
        d.writeInt(seq);
        d.write(data);
        return b.toByteArray();
    }

    // Send one packet and wait for its ACK
    static void sendPacket(DatagramSocket s, InetAddress ip,
                           int type, int seq, byte[] data)
            throws Exception {
        byte[] b = makePacket(type, seq, data);
        DatagramPacket p = new DatagramPacket(b, b.length, ip, PORT);

        s.setSoTimeout(1000);

        for (int i = 0; i < 10; i++) {
            s.send(p);
            try {
                byte[] ack = new byte[4];
                DatagramPacket a = new DatagramPacket(ack, ack.length);
                s.receive(a);

                int receivedAck = new DataInputStream(
                    new ByteArrayInputStream(ack, 0, a.getLength())
                ).readInt();

                if (receivedAck == seq) return;
            } catch (SocketTimeoutException e) {
                System.out.println("Timeout: Resending packet " + seq);
            }
        }
        throw new IOException("Receiver not responding!");
    }

    static void sender() throws Exception {
        DatagramSocket s = new DatagramSocket();

        System.out.print("Enter receiver IP: ");
        InetAddress ip = InetAddress.getByName(sc.nextLine());

        String[] types = {"Script", "Text", "Audio", "Video"};

        for (String type : types) {
            System.out.print("Enter " + type + " file path: ");
            File file = new File(sc.nextLine());

            if (!file.isFile()) {
                System.out.println("File not found: " + file);
                continue;
            }

            int seq = 0;
            String name = type + "|" + file.getName();

            // Type 0: Start of file
            sendPacket(s, ip, 0, seq++, name.getBytes());

            // Type 1: File data
            try (FileInputStream in = new FileInputStream(file)) {
                byte[] data = new byte[SIZE];
                int n;

                while ((n = in.read(data)) != -1) {
                    sendPacket(s, ip, 1, seq++,
                               Arrays.copyOf(data, n));
                    System.out.println("Sent packet " + (seq - 1));
                }
            }

            // Type 2: End of file
            sendPacket(s, ip, 2, seq, new byte[0]);
            System.out.println(type + " file sent successfully!");
        }

        s.close();
    }

    static void receiver() throws Exception {
        DatagramSocket s = new DatagramSocket(PORT);
        int completed = 0, expected = 0;
        FileOutputStream out = null;

        System.out.println("Receiver waiting on port " + PORT);

        while (completed < 4) {
            byte[] b = new byte[1200];
            DatagramPacket p = new DatagramPacket(b, b.length);
            s.receive(p);

            DataInputStream d = new DataInputStream(
                new ByteArrayInputStream(b, 0, p.getLength())
            );

            int type = d.readUnsignedByte();
            int seq = d.readInt();
            byte[] data = d.readAllBytes();

            if (seq == expected) {
                if (type == 0) {
                    String name = new String(data);
                    String safeName = name.substring(
                        name.indexOf('|') + 1
                    ).replaceAll("[^a-zA-Z0-9._-]", "_");

                    out = new FileOutputStream("received_" + safeName);
                    System.out.println("Receiving: " + name);
                } else if (type == 1 && out != null) {
                    out.write(data);
                } else if (type == 2 && out != null) {
                    out.close();
                    out = null;
                    completed++;
                    System.out.println("File received successfully!");
                }
                expected++;
            }

            // ACK the accepted packet or the last accepted packet
            int ackNo = (seq < expected) ? seq : expected - 1;
            byte[] ack = new byte[4];
            new DataOutputStream(new ByteArrayOutputStream());

            ByteArrayOutputStream ab = new ByteArrayOutputStream();
            new DataOutputStream(ab).writeInt(ackNo);
            ack = ab.toByteArray();

            s.send(new DatagramPacket(
                ack, ack.length, p.getAddress(), p.getPort()
            ));
        }

        s.close();
        System.out.println("All four files received!");
    }

    public static void main(String[] args) throws Exception {
        System.out.println("1. Receiver");
        System.out.println("2. Sender");
        System.out.print("Enter choice: ");

        int choice = Integer.parseInt(sc.nextLine());

        if (choice == 1)
            receiver();
        else if (choice == 2)
            sender();
        else
            System.out.println("Invalid choice!");
    }
}
