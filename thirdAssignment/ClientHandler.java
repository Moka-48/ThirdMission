package java3;

import java.io.*;
import java.net.*;

// ClientHandler class implements Runnable to handle each client in a separate thread
public class ClientHandler implements Runnable {
    private Socket clientSocket;

    // Constructor to initialize the handler with socket
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    // The run method is executed when the thread starts
    @Override
    public void run() {
        try {
            // Create input and output streams to communicate with the client
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()));

            String inputLine, outputLine;

            // Use KnockKnockProtocol
            KnockKnockProtocol kkp = new KnockKnockProtocol();
            outputLine = kkp.processInput(null);
            out.println(outputLine);

            // Loop to read client input and send responses
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equals("q")) break; // Exit if client sends 'q'
                outputLine = kkp.processInput(inputLine);
                out.println(outputLine);
            }

            // Close all connections
            out.close();
            in.close();
            clientSocket.close();
            System.out.println("Client disconnected from KnockKnock server.");

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        }
    }
}