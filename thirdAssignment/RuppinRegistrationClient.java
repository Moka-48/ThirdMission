package java3;

import java.io.*;
import java.net.*;

public class RuppinRegistrationClient {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", 4445);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))) {

            String fromServer;
            while ((fromServer = in.readLine()) != null) {
                System.out.println("Server: " + fromServer);

                
                if (fromServer.equalsIgnoreCase("Bye.") ||
                    fromServer.equalsIgnoreCase("Registration complete.") ||
                    fromServer.startsWith("Thanks.")) {
                    break;
                }

                String fromUser = stdIn.readLine();
                if (fromUser == null) break;

                System.out.println("Client: " + fromUser);
                out.println(fromUser);
            }
        }
    }
}