package com.example.workshop.module6;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TicketHandler {

    static final String SCHEDULES = "data/schedules.csv";
    static final String ORDERS = "data/orders.csv";

    public void handleTrains(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
            send(exchange, 405, "{\"error\":\"use GET\"}");
            return;
        }
        Map<String, String> params = parse(exchange.getRequestURI().getRawQuery());
        String from = params.get("from");
        String to = params.get("to");
        if (from == null || to == null) {
            send(exchange, 400, "{\"error\":\"from and to are required\"}");
            return;
        }

        List<String> lines = Files.readAllLines(Path.of(SCHEDULES));
        StringBuilder json = new StringBuilder("[");
        for (String line : lines.subList(1, lines.size())) {
            String[] f = line.split(",");
            if (!f[1].equalsIgnoreCase(from) || !f[2].equalsIgnoreCase(to)) {
                continue;
            }
            LocalDateTime departure = LocalDateTime.parse(f[3]);
            // booking closes 30 minutes before departure
            if (LocalDateTime.now().isAfter(departure.minusMinutes(30))) {
                continue;
            }
            int left = Integer.parseInt(f[4]) - seatsTaken(f[0]);
            if (left <= 0) {
                continue;
            }
            if (json.length() > 1) {
                json.append(",");
            }
            json.append("{\"trainId\":\"").append(f[0])
                    .append("\",\"departure\":\"").append(f[3])
                    .append("\",\"seatsLeft\":").append(left)
                    .append(",\"priceCents\":").append(f[5])
                    .append("}");
        }
        send(exchange, 200, json.append("]").toString());
    }

    public void handleOrders(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            send(exchange, 405, "{\"error\":\"use POST\"}");
            return;
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = parse(body);
        String trainId = form.get("trainId");
        String passenger = form.get("passenger");
        int seats;
        try {
            seats = Integer.parseInt(form.getOrDefault("seats", ""));
        } catch (NumberFormatException e) {
            send(exchange, 400, "{\"error\":\"seats must be a number\"}");
            return;
        }
        if (passenger == null || passenger.isBlank()) {
            send(exchange, 400, "{\"error\":\"passenger is required\"}");
            return;
        }
        if (seats < 1 || seats > 6) {
            send(exchange, 400, "{\"error\":\"you can order 1 to 6 seats\"}");
            return;
        }

        String[] train = null;
        for (String line : Files.readAllLines(Path.of(SCHEDULES))) {
            String[] f = line.split(",");
            if (f[0].equals(trainId)) {
                train = f;
            }
        }
        if (train == null) {
            send(exchange, 404, "{\"error\":\"no such train\"}");
            return;
        }

        LocalDateTime departure = LocalDateTime.parse(train[3]);
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(departure.minusMinutes(30))) {
            send(exchange, 409, "{\"error\":\"booking is closed\"}");
            return;
        }
        int left = Integer.parseInt(train[4]) - seatsTaken(trainId);
        if (seats > left) {
            send(exchange, 409, "{\"error\":\"only " + left + " seats left\"}");
            return;
        }

        int price = Integer.parseInt(train[5]) * seats;
        if (ChronoUnit.DAYS.between(now, departure) >= 14) {
            price = price * 80 / 100;
        }
        if (seats >= 4) {
            price = price * 90 / 100;
        }

        String orderId = "O" + System.currentTimeMillis();
        String record = String.join(",", orderId, trainId, passenger, String.valueOf(seats),
                String.valueOf(price), now.truncatedTo(ChronoUnit.MINUTES).toString());
        Files.writeString(Path.of(ORDERS), record + "\n", StandardOpenOption.APPEND);

        send(exchange, 201, "{\"orderId\":\"" + orderId + "\",\"trainId\":\"" + trainId
                + "\",\"seats\":" + seats + ",\"priceCents\":" + price + "}");
    }

    private int seatsTaken(String trainId) throws IOException {
        int taken = 0;
        for (String line : Files.readAllLines(Path.of(ORDERS))) {
            String[] f = line.split(",");
            if (f[1].equals(trainId)) {
                taken += Integer.parseInt(f[3]);
            }
        }
        return taken;
    }

    private Map<String, String> parse(String encoded) {
        Map<String, String> values = new HashMap<>();
        if (encoded == null || encoded.isEmpty()) {
            return values;
        }
        for (String pair : encoded.split("&")) {
            String[] kv = pair.split("=", 2);
            values.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return values;
    }

    private void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
