//Q16 Done==>16.	Write a program for DNS lookup. Given an IP address as input, it should return URL and vice Versa.

import java.net.*;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter domain name or IP address: ");
            String input = sc.nextLine();

            InetAddress address = InetAddress.getByName(input);

            System.out.println("IP Address: " 
                    + address.getHostAddress());

            System.out.println("Host Name: " 
                    + address.getCanonicalHostName());

        } catch (UnknownHostException e) {
            System.out.println("Host not found!");
        }

        sc.close();
    }
}