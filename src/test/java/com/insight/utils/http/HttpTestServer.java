package com.insight.utils.http;

import com.insight.utils.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试用本地 HTTP 服务
 */
final class HttpTestServer {

    private static HttpServer server;
    private static String baseUrl;

    static void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/echo", HttpTestServer::echo);
        server.createContext("/binary", exchange -> write(exchange, 200, new byte[]{1, 2, 3}));
        server.createContext("/error", exchange -> write(exchange, 500,
                "error".getBytes(StandardCharsets.UTF_8)));
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    static void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    static String url(String path) {
        return baseUrl + path;
    }

    private static void echo(HttpExchange exchange) throws IOException {
        var body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, Object> result = new HashMap<>();
        result.put("method", exchange.getRequestMethod());
        result.put("body", body);
        result.put("header", exchange.getRequestHeaders().getFirst("X-Test"));
        result.put("contentType", exchange.getRequestHeaders().getFirst("Content-Type"));

        write(exchange, 200, Json.toJson(result).getBytes(StandardCharsets.UTF_8));
    }

    private static void write(HttpExchange exchange, int status, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    private HttpTestServer() {
    }
}
