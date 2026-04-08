package com.aggelos;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class LoadBalancer {

    static class ServerInfo {
        final AtomicInteger activeConnections = new AtomicInteger(0);
        volatile boolean isActive = true;
    }

    private static final int PORT = 8080;
    private static final int START_PORT = 9000;
    private static final int SERVER_COUNT = 5;

    private static final List<InetSocketAddress> SERVERS = new CopyOnWriteArrayList<>();
    private static final Map<InetSocketAddress, ServerInfo> serverMap = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        System.out.println("Starting TCP Load Balancer...");

        for (int i = 0; i < SERVER_COUNT; i++) {
            int port = START_PORT + i;

            App.StartServer(port);

            InetSocketAddress addr = new InetSocketAddress("localhost", port);
            SERVERS.add(addr);
            serverMap.put(addr, new ServerInfo());

            System.out.println("Backend started on " + addr);
        }

        ExecutorService pool = Executors.newFixedThreadPool(50);
        ServerSocket serverSocket = new ServerSocket(PORT);

//        startHealthChecker();

        System.out.println("TCP LB listening on port " + PORT);

        while (true) {
            Socket client = serverSocket.accept();
            pool.submit(() -> handleClient(client));
        }
    }

    static InetSocketAddress selectServer() {
        while (true) {
            InetSocketAddress best = null;
            int min = Integer.MAX_VALUE;

            for (InetSocketAddress addr : SERVERS) {
                ServerInfo info = serverMap.get(addr);
                if (!info.isActive) continue;

                int active = info.activeConnections.get();
                if (active < min) {
                    min = active;
                    best = addr;
                }
            }

            if (best == null) return null;

            ServerInfo info = serverMap.get(best);
            if (info.activeConnections.compareAndSet(min, min + 1)) {
                return best;
            }
        }
    }

    static void handleClient(Socket client) {
        InetSocketAddress target = selectServer();

        if (target == null) {
            closeQuietly(client);
            return;
        }

        ServerInfo info = serverMap.get(target);

        try (Socket backend = new Socket()) {
            backend.connect(target);

            System.out.printf("[LB] %s → %s (active=%d)%n",
                    client.getRemoteSocketAddress(),
                    target,
                    info.activeConnections.get());

            Thread clientToBackend = new Thread(() ->
                    forward(client, backend));

            Thread backendToClient = new Thread(() ->
                    forward(backend, client));

            clientToBackend.start();
            backendToClient.start();

            clientToBackend.join();

        } catch (Exception e) {
            System.err.println("[LB] Error: " + e.getMessage());
        } finally {
            info.activeConnections.decrementAndGet();
            closeQuietly(client);
        }
    }

    static void forward(Socket inSocket, Socket outSocket) {
        try (
                InputStream in = inSocket.getInputStream();
                OutputStream out = outSocket.getOutputStream()
        ) {
            byte[] buffer = new byte[8192];
            int len;


            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
                out.flush();
            }

        } catch (IOException ignored) {
        } finally {
            closeQuietly(outSocket);
        }
    }

    static void startHealthChecker() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(50000);

                    System.out.println("\n\n=======================");
                    for (InetSocketAddress addr : SERVERS) {
                        boolean ok = isReachable(addr);
                        serverMap.get(addr).isActive = ok;

                        System.out.println(addr + " → " + (ok ? "OK" : "DOWN") + " | " + serverMap.get(addr).activeConnections);
                    }
                    System.out.println("=======================\n\n");

                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    static boolean isReachable(InetSocketAddress addr) {
        try (Socket s = new Socket()) {
            s.connect(addr, 2000);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    static void closeQuietly(Socket s) {
        try { s.close(); } catch (Exception ignored) {}
    }
}