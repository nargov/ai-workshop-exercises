package com.example.workshop.module6;

import com.sun.net.httpserver.HttpServer;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class TicketHandlerTest {

    private HttpServer server;
    private byte[] ordersBackup;
    private final HttpClient http = HttpClient.newHttpClient();

    @BeforeClass
    public void startServer() throws Exception {
        server = TrainTicketApp.start(8089);
        Thread.sleep(500); // give the server time to start
    }

    @AfterClass
    public void stopServer() {
        server.stop(0);
    }

    @BeforeMethod
    public void backupOrders() throws Exception {
        ordersBackup = Files.readAllBytes(Path.of(TicketHandler.ORDERS));
    }

    @AfterMethod
    public void restoreOrders() throws Exception {
        Files.write(Path.of(TicketHandler.ORDERS), ordersBackup);
    }

    @Test
    public void test1() throws Exception {
        HttpResponse<String> response = get("/trains?from=Dublin&to=Cork");
        assertEquals(response.statusCode(), 200);
        assertTrue(response.body().contains("T100"));
        assertTrue(response.body().contains("T101"));
    }

    @Test
    public void testSoldOut() throws Exception {
        HttpResponse<String> response = get("/trains?from=Cork&to=Dublin");
        assertEquals(response.body(), "[]");
    }

    @Test
    public void testOrder() throws Exception {
        HttpResponse<String> response = post("trainId=T200&passenger=Test+User&seats=2");
        assertEquals(response.statusCode(), 201);
        assertTrue(response.body().contains("\"priceCents\":5760"));
    }

    @Test
    public void testOrderIsSaved() throws Exception {
        int before = Files.readAllLines(Path.of(TicketHandler.ORDERS)).size();
        post("trainId=T200&passenger=Test+User&seats=2");
        List<String> after = Files.readAllLines(Path.of(TicketHandler.ORDERS));
        assertEquals(after.size(), before + 1);
        assertTrue(after.get(after.size() - 1).contains("T200,Test User,2"));
    }

    @Test
    public void testTooManySeats() throws Exception {
        HttpResponse<String> response = post("trainId=T200&passenger=Test+User&seats=7");
        assertEquals(response.statusCode(), 400);
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:8089" + path)).GET().build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String form) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:8089/orders"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
