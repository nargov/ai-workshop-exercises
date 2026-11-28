package com.example.workshop.module6;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class TrainTicketApp {

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8089;
        start(port);
        System.out.println("Train tickets running on http://localhost:" + port);
        System.out.println("  GET  /trains?from=Dublin&to=Cork");
        System.out.println("  POST /orders   body: trainId=T100&passenger=Your+Name&seats=2");
    }

    public static HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        TicketHandler handler = new TicketHandler();
        server.createContext("/trains", handler::handleTrains);
        server.createContext("/orders", handler::handleOrders);
        server.start();
        return server;
    }
}
