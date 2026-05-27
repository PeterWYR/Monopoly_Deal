package com.monopolydeal.app;

import com.monopolydeal.network.server.GameServer;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        GameServer server = new GameServer(port);
        server.start();
        System.out.println("Press Ctrl+C to stop");
        server.getServer().join();
    }
}
