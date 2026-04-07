package com.aggelos;

import java.io.*;
import java.net.*;
import java.util.*;

public class App {
    public static void StartServer(int port) throws IOException {
        new Thread(() -> {
           try{
                spawnServer(port);
           }catch (IOException e){
               System.out.println("Failed to start server at port " + port);
           }
        }).start();
    }

    public static void spawnServer(Integer port) throws IOException {
        ServerSocket server = new ServerSocket(port);
        System.out.println("TCP API Server running on " + port);

        while (true) {
            Socket client = server.accept();
            new Thread(() -> handle(client)).start();
        }
    }

    static void handle(Socket socket) {
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;

            while ((line = in.readLine()) != null) {
                String action = extractAction(line);

                Map<String, Object> response = switch (action) {
                    case "getResolutions" -> handleGetResolutions();
                    case "getFormats" -> handleGetFormats();
                    default -> error("Unknown action");
                };

                out.println(response);
            }

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    static Map<String, Object> handleGetResolutions() {
        return Map.of(
                "status", "ok",
                "data", List.of("240p", "360p", "480p", "720p", "1080p")
        );
    }

    static Map<String, Object> handleGetFormats() {
        return Map.of(
                "status", "ok",
                "data", List.of("avi", "mp4", "mkv")
        );
    }

    static Map<String, Object> error(String msg) {
        return Map.of("status", "error", "message", msg);
    }

    static String extractAction(String json) {
        json = json.trim();

        // VERY simple parser for {"action":"value"}
        int keyIndex = json.indexOf("\"action\"");
        if (keyIndex == -1) return null;

        int colon = json.indexOf(":", keyIndex);
        int startQuote = json.indexOf("\"", colon + 1);
        int endQuote = json.indexOf("\"", startQuote + 1);

        if (startQuote == -1 || endQuote == -1) return null;

        return json.substring(startQuote + 1, endQuote);
    }
}