package org.example;

import com.sun.net.httpserver.HttpServer;
import io.prometheus.client.Counter;
import io.prometheus.client.exporter.HTTPServer;
import io.prometheus.client.hotspot.DefaultExports;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class Main {
    static final Counter requestCount = Counter.build()
            .name("sentiment_requests_total")
            .help("Total number of sentiment analysis requests.")
            .register();

    public static void main(String[] args) throws IOException {
        DefaultExports.initialize();
        var prometheusServer = new HTTPServer(8081);
        var server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/v1/sentiment", exchange -> {
            requestCount.inc();
            var query = exchange.getRequestURI().getQuery();
            var text = query.split("=")[1];
            var sentiment = analyzeSentiment(text);
            var response = String.format("{\"sentiment\": \"%s\"}", sentiment);

            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length());
            try (var os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        });

        server.start();
        System.out.println("Server started on port 8080");
        System.out.println("Prometheus metrics available on port 8081");
    }

    private static String analyzeSentiment(String text) {
        if (text.contains("hello") || text.contains("happy") || text.contains("good")) {
            return "positive";
        } else if (text.contains("sad") || text.contains("bad")) {
            return "negative";
        } else {
            return "neutral";
        }
    }
}
