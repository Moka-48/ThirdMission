package java3;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RuppinRegistrationServer {

    private static final int PORT = 4445;

    // Shared users across all threads
    private static final Map<String, Client> USERS = new ConcurrentHashMap<>();

    // Where we store the backups (creates folder if missing)
    private static final String BACKUP_DIR_NAME = "backups";

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("RuppinRegistrationServer listening on port " + PORT + " ...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(new Handler(clientSocket)).start();
            }

        } catch (IOException e) {
            System.err.println("Could not listen on port: " + PORT);
            e.printStackTrace();
        }
    }

    private static class Handler implements Runnable {
        private final Socket socket;

        Handler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (Socket s = socket;
                 PrintWriter out = new PrintWriter(s.getOutputStream(), true);
                 BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {

                RuppinRegistrationProtocol protocol = new RuppinRegistrationProtocol(USERS);

                // first server line
                out.println(protocol.processInput(null));

                String input;
                while ((input = in.readLine()) != null) {
                    String output = protocol.processInput(input);
                    out.println(output);

                    // If registration completed, maybe backup
                    if (output != null && output.equals("Registration complete.")) {
                        // Requirement: TOTAL clients divisible by 3
                        if (USERS.size() % 3 == 0) {
                            writeBackupCsv();
                        }
                        break; // disconnect after last message
                    }

                    if (protocol.isDone()) {
                        break;
                    }
                }

            } catch (IOException e) {
                System.err.println("Handler error: " + e.getMessage());
            }
        }
    }

    // CSV backup
    private static void writeBackupCsv() {
        // DATE format: day + time (safe for filenames)
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

        try {
            Path backupDir = Paths.get(BACKUP_DIR_NAME);
            Files.createDirectories(backupDir);

            Path filePath = backupDir.resolve("backup_" + ts + ".csv");

            // Requirement: CSV fields separated by comma ','
            try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8);
                 PrintWriter pw = new PrintWriter(bw)) {

                pw.println("username,password,academicStatus,yearsAtRuppin");
                for (Client c : USERS.values()) {
                    pw.println(escapeCsv(c.getUsername()) + "," +
                               escapeCsv(c.getPassword()) + "," +
                               escapeCsv(c.getAcademicStatus()) + "," +
                               c.getYearsAtRuppin());
                }
            }

            System.out.println("Backup created: " + filePath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Backup failed: " + e.getMessage());
        }
    }

    // Minimal CSV escaping (handles commas/quotes/newlines safely)
    private static String escapeCsv(String s) {
        if (s == null) return "";
        boolean mustQuote = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String out = s.replace("\"", "\"\"");
        return mustQuote ? ("\"" + out + "\"") : out;
    }
}
