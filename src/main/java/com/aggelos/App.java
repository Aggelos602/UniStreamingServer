package com.aggelos;

import java.io.*;
import java.net.*;
import java.util.*;

public class App {
    private static ApiHelper Api;

    public static void StartServer(int port) throws IOException {
        Api = new ApiHelper();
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
                Map<String, Object> response = Api.Handle(line);
                System.out.println("response " + response);

                out.println(response);
            }

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}