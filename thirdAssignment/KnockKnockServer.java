package java3;
import java.net.*;
import java.io.*;

public class KnockKnockServer {

    @SuppressWarnings("resource")
	public static void main(String[] args) throws IOException {

        ServerSocket serverSocket = null;
        
        try {
            // Create server socket on port 4444
            serverSocket = new ServerSocket(4444);
            serverSocket.setReuseAddress(true); 
            System.out.println("KnockKnock Server is listening on port 4444...");
            
        } catch (IOException e) {
            System.err.println("Could not listen on port: 4444.");
            System.exit(1);
        }

        // Main loop to accept multiple clients
        while(true) {
            try {
                System.out.println("Waiting for client connection...");
                
                // Accept a new client connection
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected! Creating new thread...");
                
                // Create a ClientHandler and run it in a new thread
                // This allows multiple clients to connect at the same time
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start(); 
                
                System.out.println("Thread created. Server ready for next client.");
                
            } catch (IOException e) {
                System.err.println("Accept failed: " + e.getMessage());
            }
        }
    }
}