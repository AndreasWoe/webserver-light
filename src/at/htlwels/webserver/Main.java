package at.htlwels.webserver;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.LinkedList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class Main {
    public static void main(String[] args) {

        try {
            final int SERVER_PORT = 80;

            System.out.println("[WebServer] initializing ...");

            ReentrantLock lock = new ReentrantLock();
            final LinkedList<Integer> database = new LinkedList<>();

            //max. 20 connections
            ExecutorService threadPool = Executors.newFixedThreadPool(20);
            try (ServerSocket welcomeSocket = new ServerSocket(SERVER_PORT)) {
                System.out.println("[WebServer] listening on port: " + welcomeSocket.getLocalSocketAddress());
                while (!Thread.currentThread().isInterrupted()) {
                    Socket clientSocket = welcomeSocket.accept();
                    //System.out.println("[WebServer] established connection to: " + clientSocket.getInetAddress());
                    // ClientHandler is responsible for a client -> start thread
                    threadPool.execute(new ClientHandler(clientSocket, database, lock));
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}