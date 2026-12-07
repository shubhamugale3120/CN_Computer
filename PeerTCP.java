
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class PeerTCP {
    static final int PORT = 5000;

    // Server: receives message and file
    static void server() throws Exception {
        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Server waiting for connection...");

        Socket s = ss.accept();
        System.out.println("Client connected!");

        DataInputStream in = new DataInputStream(
            new BufferedInputStream(s.getInputStream()));
        DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(s.getOutputStream()));

        // Receive and reply to Hello
        System.out.println("Client: " + in.readUTF());
        out.writeUTF("Hello Client! Connection successful.");
        out.flush();

        // Receive file details
        String type = in.readUTF();

        if (type.equals("FILE")) {
            String name = new File(in.readUTF()).getName();
            long size = in.readLong();

            FileOutputStream file = new FileOutputStream("received_" + name);
            byte[] buffer = new byte[4096];
            long remaining = size;

            while (remaining > 0) {
                int count = in.read(buffer, 0,
                    (int)Math.min(buffer.length, remaining));
                if (count == -1) throw new EOFException("File transfer interrupted");
                file.write(buffer, 0, count);
                remaining -= count;
            }

            file.close();
            System.out.println("File received: received_" + name);

            out.writeUTF("File received successfully!");
            out.flush();
        }

        s.close();
        ss.close();
    }

    // Client: sends message and file
    static void client() throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter server IP: ");
        String ip = sc.nextLine();

        Socket s = new Socket(ip, PORT);

        DataInputStream in = new DataInputStream(
            new BufferedInputStream(s.getInputStream()));
        DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(s.getOutputStream()));

        // Send and receive Hello
        out.writeUTF("Hello Server!");
        out.flush();

        System.out.println("Server: " + in.readUTF());

        // Select file
        System.out.print("Enter file path: ");
        File f = new File(sc.nextLine());

        if (!f.isFile()) {
            System.out.println("File not found!");
            s.close();
            return;
        }

        // Send file name, size and contents
        out.writeUTF("FILE");
        out.writeUTF(f.getName());
        out.writeLong(f.length());

        FileInputStream file = new FileInputStream(f);
        byte[] buffer = new byte[4096];
        int count;

        while ((count = file.read(buffer)) != -1) {
            out.write(buffer, 0, count);
        }

        out.flush();
        file.close();

        System.out.println(in.readUTF());

        s.close();
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("1. Server");
        System.out.println("2. Client");
        System.out.print("Enter choice: ");

        int choice = sc.nextInt();

        if (choice == 1)
            server();
        else if (choice == 2)
            client();
        else
            System.out.println("Invalid choice!");
    }
}
