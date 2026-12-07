
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class MediaTransfer {
    static final int PORT = 5000;

    // Server receives audio/video file
    static void server() throws Exception {
        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Media Server Waiting...");

        Socket s = ss.accept();
        System.out.println("Client Connected!");

        DataInputStream in = new DataInputStream(
            new BufferedInputStream(s.getInputStream()));

        DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(s.getOutputStream()));

        String type = in.readUTF();
        String name = new File(in.readUTF()).getName();
        long size = in.readLong();

        FileOutputStream file =
            new FileOutputStream("received_" + name);

        byte[] buffer = new byte[4096];
        long remaining = size;

        while (remaining > 0) {
            int count = in.read(buffer, 0,
                (int)Math.min(buffer.length, remaining));

            if (count == -1)
                throw new EOFException("Transfer interrupted");

            file.write(buffer, 0, count);
            remaining -= count;
        }

        file.close();

        System.out.println(type + " received: received_" + name);

        out.writeUTF("File transferred successfully!");
        out.flush();

        s.close();
        ss.close();
    }

    // Client sends audio/video file
    static void client() throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Server IP: ");
        String ip = sc.nextLine();

        Socket s = new Socket(ip, PORT);

        DataOutputStream out = new DataOutputStream(
            new BufferedOutputStream(s.getOutputStream()));

        DataInputStream in = new DataInputStream(
            new BufferedInputStream(s.getInputStream()));

        System.out.println("1. Audio File");
        System.out.println("2. Video File");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        String type = (choice == 1) ? "AUDIO" : "VIDEO";

        System.out.print("Enter file path: ");
        File f = new File(sc.nextLine());

        if (!f.isFile()) {
            System.out.println("File not found!");
            s.close();
            return;
        }

        // Send file information
        out.writeUTF(type);
        out.writeUTF(f.getName());
        out.writeLong(f.length());
        out.flush();

        // Send file contents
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
