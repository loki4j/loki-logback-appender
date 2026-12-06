package com.github.loki4j.testkit.dummy;

import com.github.loki4j.client.http.HttpStatus;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class LokiHttpServerMock {

    public record Batch(Map<String, List<String>> headers, byte[] body) {}

    public final List<Batch> batches = new CopyOnWriteArrayList<>();
    public volatile Batch lastBatch;

    private final HttpServer server;

    public LokiHttpServerMock(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/loki/api/v1/push", httpExchange -> {
            var headers = httpExchange.getRequestHeaders();
            try (var is = httpExchange.getRequestBody()) {
                var body = bytesFromInputStream(is); //is.readAllBytes();
                var batch = new Batch(headers, body);
                batches.add(batch);
                lastBatch = batch;
            }
            httpExchange.sendResponseHeaders(HttpStatus.NO_CONTENT, -1);
        });
    }

    private static byte[] bytesFromInputStream(InputStream is) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        byte[] buffer = new byte[0xFFFF];
        for (int len = is.read(buffer); len != -1; len = is.read(buffer)) {
            os.write(buffer, 0, len);
        }
        return os.toByteArray();
    }

    public void start() {
        new Thread(server::start).start();
    }

    public void stop() {
        server.stop(0);
    }

    public void reset() {
        batches.clear();
        lastBatch = null;
    }
}
