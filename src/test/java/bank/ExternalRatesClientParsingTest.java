package bank;

import bank.adapters.ExternalRatesClient;
import bank.dto.RateDto;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExternalRatesClientParsingTest {

    @Test
    void parsesBodyIntoRateDto() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/rate", exchange -> {
            byte[] body = "{\"currency\":\"USD\",\"value\":91.5}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            String url = "http://localhost:" + server.getAddress().getPort() + "/rate";

            RateDto rate = new ExternalRatesClient().getRate(url);

            assertEquals(new RateDto("USD", 91.5), rate);
        } finally {
            server.stop(0);
        }
    }
}
