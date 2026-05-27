package com.monopolydeal.network.server;

public final class ServerMain {
    private ServerMain() {
    }

    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port: " + args[0]);
                System.exit(1);
            }
        }

        GameServer server = new GameServer(port);
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            try {
                server.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));

        System.out.println("Press Ctrl+C to stop.");
        Thread.currentThread().join();
    }
}
