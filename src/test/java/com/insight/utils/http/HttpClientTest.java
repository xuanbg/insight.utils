package com.insight.utils.http;

import com.insight.utils.Json;
import com.insight.utils.pojo.base.BusinessException;
import org.apache.http.entity.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link HttpClient} 单元测试
 */
class HttpClientTest {

    @TempDir
    Path tempDir;

    @BeforeAll
    static void start() throws IOException {
        HttpTestServer.start();
    }

    @AfterAll
    static void stop() {
        HttpTestServer.stop();
    }

    @Test
    void get() {
        var url = HttpTestServer.url("/echo");

        var result = echo(HttpClient.get(url));
        assertEquals("GET", result.getMethod());
        assertNull(result.getHeader());

        result = echo(HttpClient.get(url, Map.of("X-Test", "h")));
        assertEquals("h", result.getHeader());

        result = echo(HttpClient.get(url, Map.of("X-Test", "h2"), "UTF-8"));
        assertEquals("h2", result.getHeader());
    }

    @Test
    void post() {
        var url = HttpTestServer.url("/echo");

        var result = echo(HttpClient.post(url, Map.of("a", "1", "b", "2")));
        assertEquals("POST", result.getMethod());
        assertTrue(result.getBody().contains("a=1"));
        assertTrue(result.getBody().contains("b=2"));

        result = echo(HttpClient.post(url, Map.of("X-Test", "h"), Map.of("a", "1")));
        assertEquals("h", result.getHeader());

        result = echo(HttpClient.post(url, Map.of("X-Test", "h2"), Map.of("a", "1"), "UTF-8", "UTF-8"));
        assertEquals("h2", result.getHeader());
    }

    @Test
    void postJson() {
        var url = HttpTestServer.url("/echo");

        var result = echo(HttpClient.postJson(url, Map.of("a", "b")));
        assertEquals("POST", result.getMethod());
        assertTrue(result.getBody().contains("\"a\":\"b\""));

        result = echo(HttpClient.postJson(url, Map.of("X-Test", "h"), Map.of("a", "b")));
        assertEquals("h", result.getHeader());

        result = echo(HttpClient.postJson(url, Map.of("X-Test", "h2"), Map.of("a", "b"),
                ContentType.APPLICATION_JSON, "UTF-8"));
        assertEquals("h2", result.getHeader());
    }

    @Test
    void postFormData() {
        var url = HttpTestServer.url("/echo");

        var result = echo(HttpClient.postFormData(url, Map.of("a", "b")));
        assertTrue(result.getBody().contains("name=\"a\""));
        assertTrue(result.getBody().contains("b"));

        result = echo(HttpClient.postFormData(url, Map.of("X-Test", "h"), Map.of("a", "b")));
        assertEquals("h", result.getHeader());
    }

    @Test
    void postFormDataWithFile() throws IOException {
        var url = HttpTestServer.url("/echo");
        var file = tempDir.resolve("upload.txt");
        Files.writeString(file, "hello-file");

        var result = echo(HttpClient.postFormData(url, null, Map.of("a", "b"), "file", file.toFile()));
        assertTrue(result.getBody().contains("hello-file"));
        assertTrue(result.getBody().contains("filename="));

        result = echo(HttpClient.postFormData(url, Map.of("X-Test", "h"), Map.of("a", "b"),
                "file", file.toFile(), "UTF-8", "UTF-8"));
        assertEquals("h", result.getHeader());
    }

    @Test
    void getByteFromUrl() {
        var binary = HttpClient.getByteFromUrl(HttpTestServer.url("/binary"));
        assertArrayEquals(new byte[]{1, 2, 3}, binary);

        assertThrows(BusinessException.class,
                () -> HttpClient.getByteFromUrl(HttpTestServer.url("/error")));
    }

    @Test
    void buildUrl() {
        assertEquals("http://x", HttpClient.buildUrl("http://x", null));
        assertEquals("http://x", HttpClient.buildUrl("http://x", new TreeMap<>()));

        var params = new TreeMap<String, Object>();
        params.put("b", "2");
        params.put("a", "1");
        params.put("c", null);
        assertEquals("http://x?a=1&b=2", HttpClient.buildUrl("http://x", params));

        var existing = new TreeMap<String, Object>();
        existing.put("q", "a b");
        assertEquals("http://x?k=v&q=a+b", HttpClient.buildUrl("http://x?k=v", existing));
        assertEquals("http://x?q=a+b", HttpClient.buildUrl("http://x?", existing));
        assertEquals("http://x?k=v&q=a+b", HttpClient.buildUrl("http://x?k=v&", existing));

        var onlyNull = new TreeMap<String, Object>();
        onlyNull.put("c", null);
        assertEquals("http://x?", HttpClient.buildUrl("http://x?", onlyNull));
    }

    @Test
    void clientConfig() {
        var config = HttpClient.createDefaultHttpClientConfig();
        assertEquals(HttpClient.SOCKET_TIMEOUT, config.getSocketTimeout());
        assertEquals(HttpClient.CONNECT_TIMEOUT, config.getConnectTimeout());
        assertEquals(HttpClient.CONNECTION_REQUEST_TIMEOUT, config.getConnectionRequestTimeout());
        assertFalse(config.isRedirectsEnabled());

        try (var client = HttpClient.createDefaultHttpClient(config)) {
            assertNotNull(client);
        } catch (IOException e) {
            fail(e);
        }

        assertNotNull(HttpClient.getHttpClient());
        assertSame(HttpClient.getHttpClient(), HttpClient.getHttpClient());
    }

    private static HttpUtilTest.Echo echo(String json) {
        return Json.toBean(json, HttpUtilTest.Echo.class);
    }
}
