package com.monopolydeal.network.server;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.websocket.server.WebSocketUpgradeHandler;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The Jetty WebSocket server that hosts multiplayer games. It listens on a port and routes each
 * incoming connection to a {@link ServerGameSession} keyed by "room id" (taken from the URL query),
 * creating the room on first join and cleaning it up when the last player leaves. Also discovers
 * the host's LAN IPs so players on the same network know which address to connect to.
 */
public class GameServer {
    private final int port;
    // One game room per id; ConcurrentHashMap because connections arrive on multiple threads.
    private final Map<String, ServerGameSession> sessions = new ConcurrentHashMap<>();
    private Server server;

    public GameServer(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(port);
        connector.setIdleTimeout(180_000);
        server.addConnector(connector);

        WebSocketUpgradeHandler wsHandler = WebSocketUpgradeHandler.from(server, container -> {
            container.addMapping("/", (upgradeRequest, upgradeResponse, callback) -> {
                String query = upgradeRequest.getHttpURI().getQuery();
                final String roomId = (query == null || query.isBlank()) ? "default" : query;
                ServerGameSession session = sessions.computeIfAbsent(roomId, k -> new ServerGameSession());
                return new GameWebSocket(session, () -> cleanupSession(roomId, session));
            });
        });

        server.setHandler(wsHandler);
        server.start();
        System.out.println("Monopoly Deal server started on port " + port);
        System.out.println("WebSocket endpoints:");
        List<String> lanIps = getLanIpAddresses();
        if (lanIps.isEmpty()) {
            System.out.println("  ws://localhost:" + port + "/");
        } else {
            for (String ip : lanIps) {
                System.out.println("  ws://" + ip + ":" + port + "/");
            }
            System.out.println("  (ws://localhost:" + port + "/ on this machine)");
        }
    }

    private void cleanupSession(String roomId, ServerGameSession session) {
        if (session.playerCount() == 0) {
            session.shutdown();
            sessions.remove(roomId);
            System.out.println("Room '" + roomId + "' cleaned up (no players remaining)");
        }
    }

    public void stop() throws Exception {
        for (ServerGameSession session : sessions.values()) {
            session.shutdown();
        }
        sessions.clear();
        if (server != null) {
            server.stop();
        }
    }

    public int getPort() {
        return port;
    }

    /**
     * Addresses (host:port) other players can use to connect, with LAN IPs first
     * and localhost last. Useful for displaying connection info when hosting in-app.
     */
    public List<String> getConnectAddresses() {
        List<String> addresses = new ArrayList<>();
        for (String ip : getLanIpAddresses()) {
            addresses.add(ip + ":" + port);
        }
        addresses.add("localhost:" + port);
        return addresses;
    }

    public Server getServer() {
        return server;
    }

    private static List<String> getLanIpAddresses() {
        List<String> ips = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp()) continue;
                if (iface.isVirtual() || iface.getName().startsWith("docker")
                        || iface.getName().startsWith("veth") || iface.getName().startsWith("vmnet")) {
                    continue;
                }
                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr.isLoopbackAddress() || addr.isLinkLocalAddress()) continue;
                    if (addr instanceof java.net.Inet4Address && addr.isSiteLocalAddress()) {
                        ips.add(addr.getHostAddress());
                    }
                }
            }
        } catch (SocketException ignored) {
        }
        return ips;
    }
}