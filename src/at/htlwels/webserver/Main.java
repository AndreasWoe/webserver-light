package at.htlwels.webserver;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {

        try {
            final int SERVER_PORT = 80;

            System.out.println("[WebServer] initializing ...");

            //max. 20 connections
            ExecutorService threadPool = Executors.newFixedThreadPool(20);
            try (ServerSocket welcomeSocket = new ServerSocket(SERVER_PORT)) {

                System.out.println("[WebServer] listening on port: " + welcomeSocket.getLocalSocketAddress());

                while (!Thread.currentThread().isInterrupted()) {
                    System.out.println("[WebServer] waiting for requests...");

                    Socket clientSocket = welcomeSocket.accept();
                    System.out.println("[WebServer] established connection to: " + clientSocket.getInetAddress());

                    // ClientHandler is responsible for a client -> start thread
                    threadPool.execute(new ClientHandler(clientSocket, "./www"));
                }
                System.out.println("[WebServer] stopped!");
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}