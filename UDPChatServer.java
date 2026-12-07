//Q19 done

import java.net.*;
import java.util.concurrent.*;

public class UDPChatServer {
    static final int PORT = 5000;

    static DatagramSocket socket; //use a single DatagramSocket for the server
    static CopyOnWriteArraySet<String> clients =
            new CopyOnWriteArraySet<>();  //use a thread-safe set to store client addresses

    public static void main(String[] args) throws Exception {
        socket = new DatagramSocket(PORT);
        System.out.println("UDP Chat Server started...");

        while (true) {
            byte[] data = new byte[1024]; //use for receiving messages
            DatagramPacket packet =
                    new DatagramPacket(data, data.length);//receive a packet from any client

            socket.receive(packet); //use the same socket to receive messages from clients

            String msg = new String(
                    packet.getData(), 0, packet.getLength());

            String address = packet.getAddress().getHostAddress();
            int port = packet.getPort();

            String client = address + ":" + port;
            clients.add(client);

            System.out.println(msg);

            // Broadcast message to all clients
            for (String c : clients) {
                String[] a = c.split(":");
                InetAddress ip = InetAddress.getByName(a[0]);
                int p = Integer.parseInt(a[1]);

                byte[] reply = msg.getBytes();
                DatagramPacket response =
                    new DatagramPacket(reply, reply.length, ip, p);

                socket.send(response);
            }
        }
    }
}
