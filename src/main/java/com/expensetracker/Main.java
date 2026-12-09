package com.expensetracker;

import com.expensetracker.server.AppServer;

/**
 * Main application entrypoint.
 * Launches the Expense Tracker & DSA Management System on port 8080 (or custom port).
 */
public class Main {
    public static void main(String[] args) {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        try {
            AppServer server = new AppServer(port);
            server.start();

            // Keep main thread alive
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down Expense Tracker server...");
                server.stop();
            }));
        } catch (Exception e) {
            System.err.println("Failed to start server on port " + port + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
