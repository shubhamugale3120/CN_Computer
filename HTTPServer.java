
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class HTTPServer {

    public static void main(String[] args) throws Exception {

        // Create server socket on port 8080
        ServerSocket server = new ServerSocket(8080);

        System.out.println("HTTP Server started...");
        System.out.println("Open Firefox: http://localhost:8080");

        while (true) {

            // Wait for client connection
            Socket client = server.accept();

            // Read HTTP request
            BufferedReader in = new BufferedReader(
                new InputStreamReader(client.getInputStream()));// use to read the request from the client

            OutputStream out = client.getOutputStream(); // use to send the response to the client

            String requestLine = in.readLine(); // Read the first line of the HTTP request

            if (requestLine == null) {
                client.close();
                continue;
            }

            System.out.println("\nRequest: " + requestLine);

            // Read and display HTTP headers
            String line;
            while ((line = in.readLine()) != null && !line.isEmpty()) {
                System.out.println(line);
            }

            // Extract method, path and HTTP version
            String[] parts = requestLine.split(" ");

            String method = parts[0];
            String path = parts[1];
            String version = parts[2];

            int status;
            String statusMessage;
            String body;

            if (!method.equals("GET")) {

                status = 405;
                statusMessage = "Method Not Allowed";
                body = "<h1>405 Method Not Allowed</h1>";

            } else if (path.equals("/")) {

                status = 200;
                statusMessage = "OK";

                body = """
                    <html>
                    <head><title>Java HTTP Server</title></head>
                    <body>
                    <h1>Welcome to Java HTTP Server</h1>
                    <p>HTTP Client-Server Demonstration</p>
                    <p>Available pages:</p>
                    <a href="/">Home</a><br>
                    <a href="/about">About</a><br>
                    <a href="/error">Error demonstration</a>
                    </body>
                    </html>
                    """;

            } else if (path.equals("/about")) {

                status = 200;
                statusMessage = "OK";
                body = "<h1>About Page</h1><p>HTTP practical using Java.</p>";

            } else {

                status = 404;
                statusMessage = "Not Found";
                body = "<h1>404 Not Found</h1><p>Requested page does not exist.</p>";
            }

            // Convert response body into bytes
            byte[] data = body.getBytes(StandardCharsets.UTF_8);

            // Create HTTP response
            String response =
                version + " " + status + " " + statusMessage + "\r\n" +
                "Content-Type: text/html; charset=UTF-8\r\n" +
                "Content-Length: " + data.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

            // Send response headers
            out.write(response.getBytes(StandardCharsets.UTF_8));

            // Send response body
            out.write(data);
            out.flush();

            System.out.println("Response: " +
                version + " " + status + " " + statusMessage);

            // Close client connection
            client.close();
        }
    }
}
