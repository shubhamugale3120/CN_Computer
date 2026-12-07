package UDP_File_Transfer;


import java.io.*;       // File handling classes
import java.net.*;      // Networking classes for UDP

public class UDPFilePeer {

    // UDP port on which receiver waits
    static final int PORT = 5000;

    // Maximum file data read in one packet
    static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) throws Exception {

        // Reads user input from keyboard
        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in));

        // Menu repeats until user selects Exit
        while (true) {

            System.out.println("\n==============================");
            System.out.println("   UDP PEER-TO-PEER FILE APP");
            System.out.println("==============================");
            System.out.println("1. Send File");
            System.out.println("2. Receive File");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            // Read user's menu choice and convert String to int
            int choice = Integer.parseInt(br.readLine());

            if (choice == 1) {

                // Call method to send a file
                sendFile(br);

            } else if (choice == 2) {

                // Call method to receive a file
                receiveFile();

            } else if (choice == 3) {

                // Terminate the program
                System.out.println("Program terminated.");
                break;

            } else {

                System.out.println("Invalid choice.");
            }
        }
    }

    // ================= SEND FILE =================

    static void sendFile(BufferedReader br) throws Exception {

        // Ask for the receiver's IP address
        System.out.print("Enter receiver IP: ");
        String receiverIP = br.readLine();

        // Ask for the file location
        System.out.print("Enter file path: ");
        String filePath = br.readLine();

        // Create File object using the entered path
        File file = new File(filePath);

        // Check whether the file exists
        if (!file.exists()) {
            System.out.println("File not found!");
            return; // Exit sendFile method
        }

        // Create UDP socket
        // No fixed local port is specified, so OS selects one
        DatagramSocket socket = new DatagramSocket();

        // Convert receiver IP into InetAddress object
        InetAddress receiver = InetAddress.getByName(receiverIP);

        // ---------- SEND FILENAME ----------

        // Convert filename into byte array
        byte[] nameBytes = file.getName().getBytes();

        // Create UDP packet containing filename
        // Destination is receiver IP and port 5000
        DatagramPacket namePacket = new DatagramPacket(
                nameBytes, nameBytes.length, receiver, PORT);

        // Send filename packet
        socket.send(namePacket);

        System.out.println("Filename sent: " + file.getName());

        // ---------- SEND FILE DATA ----------

        // Open file for reading in byte format
        FileInputStream fis = new FileInputStream(file);

        // Create buffer to store file data temporarily
        byte[] buffer = new byte[BUFFER_SIZE];

        int bytesRead;
        int packetNumber = 0;

        // Read file repeatedly until end of file
        // Each read can contain maximum 1024 bytes
        while ((bytesRead = fis.read(buffer)) != -1) {

            // Create UDP packet containing file data
            // Only bytesRead bytes are included
            DatagramPacket packet = new DatagramPacket(
                    buffer, bytesRead, receiver, PORT);

            // Send the current file-data packet
            socket.send(packet);

            packetNumber++;

            System.out.println("Packet " + packetNumber +
                    " sent - " + bytesRead + " bytes");
        }

        // Close file input stream
        fis.close();

        // Close UDP socket
        socket.close();

        System.out.println("\nFile transfer completed.");
        System.out.println("Total packets sent: " + packetNumber);
    }

    // ================= RECEIVE FILE =================

    static void receiveFile() throws Exception {

        // Create UDP socket and bind it to port 5000
        // Receiver listens for incoming datagrams on this port
        DatagramSocket socket = new DatagramSocket(PORT);

        // Buffer for incoming packets
        byte[] buffer = new byte[BUFFER_SIZE];

        System.out.println("\nWaiting for file...");
        System.out.println("Listening on UDP port " + PORT);

        // ---------- RECEIVE FILENAME ----------

        // Create packet object to receive filename
        DatagramPacket namePacket = new DatagramPacket(
                buffer, buffer.length);

        // Wait until filename datagram arrives
        socket.receive(namePacket);

        // Convert received bytes into filename String
        // getLength() gives actual filename length
        String fileName = new String(
                namePacket.getData(), 0, namePacket.getLength());

        System.out.println("Receiving: " + fileName);

        // ---------- CREATE OUTPUT DIRECTORY ----------

        // Create directory named received
        File directory = new File("received");

        // Create directory if it does not exist
        if (!directory.exists()) {
            directory.mkdir();
        }

        // Create output file with received_ prefix
        File output = new File(
                directory, "received_" + fileName);

        // Open output file for writing binary data
        FileOutputStream fos = new FileOutputStream(output);

        int packetNumber = 0;

        // ---------- RECEIVE FILE DATA ----------

        while (true) {

            // Create packet object for incoming file data
            DatagramPacket packet = new DatagramPacket(
                    buffer, buffer.length);

            // Wait for next UDP datagram
            socket.receive(packet);

            // Get actual number of bytes received
            int length = packet.getLength();

            // Write received bytes into output file
            fos.write(packet.getData(), 0, length);

            packetNumber++;

            System.out.println("Packet " + packetNumber +
                    " received - " + length + " bytes");

            // If packet is smaller than 1024 bytes,
            // assume it is the final packet and stop receiving
            if (length < BUFFER_SIZE) {
                break;
            }
        }

        // Close output file
        fos.close();

        // Close UDP socket
        socket.close();

        System.out.println("\nFile received successfully.");
        System.out.println("Saved at: " +
                output.getAbsolutePath());
        System.out.println("Total packets received: " +
                packetNumber);
    }
}
