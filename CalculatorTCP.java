//Q11 done
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class CalculatorTCP {

    static final int PORT = 5000;

    // Server performs calculations
    static void server() throws Exception {
        ServerSocket ss = new ServerSocket(PORT);
        System.out.println("Calculator Server Started...");

        Socket s = ss.accept();
        System.out.println("Client Connected!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String request;

        while ((request = in.readLine()) != null) {
            if (request.equalsIgnoreCase("exit"))
                break;

            String[] a = request.split(" ");
            String type = a[0];
            String op = a[1];
            double x = Double.parseDouble(a[2]);
            double result = 0;

            if (type.equals("A")) {
                switch (op) {
                    case "+": result = x + Double.parseDouble(a[3]); break;
                    case "-": result = x - Double.parseDouble(a[3]); break;
                    case "*": result = x * Double.parseDouble(a[3]); break;
                    case "/":
                        double y = Double.parseDouble(a[3]);
                        if (y == 0) {
                            out.println("Error: Division by zero");
                            continue;
                        }
                        result = x / y;
                        break;
                }
            } else if (type.equals("T")) {
                double r = Math.toRadians(x);

                switch (op) {
                    case "sin": result = Math.sin(r); break;
                    case "cos": result = Math.cos(r); break;
                    case "tan":
                        if (Math.abs(Math.cos(r)) < 1e-10) {
                            out.println("Error: Tangent undefined");
                            continue;
                        }
                        result = Math.tan(r);
                        break;
                }
            }

            out.println("Result = " + result);
        }

        s.close();
        ss.close();
    }

    // Client sends calculation requests
    static void client() throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Server IP: ");
        String ip = sc.nextLine();

        Socket s = new Socket(ip, PORT);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        while (true) {
            System.out.println("\n1. Arithmetic");
            System.out.println("2. Trigonometry");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            int choice = sc.nextInt();

            if (choice == 3) {
                out.println("exit");
                break;
            }

            if (choice == 1) {
                System.out.print("Enter operator (+ - * /): ");
                String op = sc.next();

                System.out.print("Enter two numbers: ");
                double x = sc.nextDouble();
                double y = sc.nextDouble();

                out.println("A " + op + " " + x + " " + y);

            } else if (choice == 2) {
                System.out.print("Enter function (sin/cos/tan): ");
                String op = sc.next();

                System.out.print("Enter angle in degrees: ");
                double x = sc.nextDouble();

                out.println("T " + op + " " + x);
            } else {
                System.out.println("Invalid choice!");
                continue;
            }

            System.out.println("Server: " + in.readLine());
        }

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
    }
}
