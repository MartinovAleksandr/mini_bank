package bank;

import bank.adapters.ExternalRatesClient;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExternalRatesClientTest {

    @Test
    void returnsBodyForSuccessfulResponse() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/ok", exchange -> {
            byte[] body = "{\"currency\":\"USD\",\"value\":91.5}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            String url = "http://localhost:" + server.getAddress().getPort() + "/ok";

            String body = new ExternalRatesClient().get(url);

            assertEquals("{\"currency\":\"USD\",\"value\":91.5}", body);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void rejectsNonSuccessStatus() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/fail", exchange -> {
            exchange.sendResponseHeaders(503, -1);
            exchange.close();
        });
        server.start();
        try {
            String url = "http://localhost:" + server.getAddress().getPort() + "/fail";

            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> new ExternalRatesClient().get(url));
            assertEquals("HTTP error: 503", error.getMessage());
        } finally {
            server.stop(0);
        }
    }
}
