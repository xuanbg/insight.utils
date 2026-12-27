package com.insight.utils.http;

import com.insight.utils.Json;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link HttpUtil} 单元测试
 */
class HttpUtilTest {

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
        var result = HttpUtil.get(url, Echo.class);
        assertEquals("GET", result.getMethod());
        assertEquals("", result.getBody());
        assertNull(result.getHeader());

        result = HttpUtil.get(url, Map.of("X-Test", "h"), Echo.class);
        assertEquals("h", result.getHeader());

        result = HttpUtil.get(url, "UTF-8", Echo.class);
        assertEquals("GET", result.getMethod());

        result = HttpUtil.get(url, Map.of("X-Test", "h2"), "UTF-8", Echo.class);
        assertEquals("h2", result.getHeader());
    }

    @Test
    void post() {
        var url = HttpTestServer.url("/echo");

        var result = HttpUtil.post(url, Echo.class);
        assertEquals("POST", result.getMethod());
        assertEquals("", result.getBody());

        result = HttpUtil.post(url, Map.of("a", "b"), Echo.class);
        assertTrue(result.getBody().contains("\"a\":\"b\""));

        result = HttpUtil.post(url, Map.of("a", "b"), "UTF-8", Echo.class);
        assertEquals("POST", result.getMethod());

        result = HttpUtil.post(url, Map.of("a", "b"), Map.of("X-Test", "h"), Echo.class);
        assertEquals("h", result.getHeader());

        result = HttpUtil.post(url, Map.of("a", "b"), Map.of("X-Test", "h3"), "UTF-8", Echo.class);
        assertEquals("h3", result.getHeader());
    }

    @Test
    void postFormUrlEncoded() {
        var url = HttpTestServer.url("/echo");
        var headers = Map.of("Content-Type", "application/x-www-form-urlencoded");
        var result = HttpUtil.post(url, Map.of("a", "1", "b", "2"), headers, Echo.class);

        assertTrue(result.getBody().contains("a=1"));
        assertTrue(result.getBody().contains("b=2"));
    }

    @Test
    void postMultipart() {
        var url = HttpTestServer.url("/echo");
        var headers = Map.of("Content-Type", "multipart/form-data");
        var result = HttpUtil.post(url, Map.of("a", "b"), headers, Echo.class);

        assertTrue(result.getBody().contains("name=\"a\""));
        assertTrue(result.getBody().contains("b"));
    }

    @Test
    void postRejectsUnsupportedContentTypeAndInvalidFormBody() {
        var url = HttpTestServer.url("/echo");
        assertThrows(com.insight.utils.pojo.base.BusinessException.class,
                () -> HttpUtil.post(url, Map.of("a", "b"),
                        Map.of("Content-Type", "text/plain"), Echo.class));
        assertThrows(com.insight.utils.pojo.base.BusinessException.class,
                () -> HttpUtil.post(url, "raw",
                        Map.of("Content-Type", "application/x-www-form-urlencoded"), Echo.class));
        assertThrows(com.insight.utils.pojo.base.BusinessException.class,
                () -> HttpUtil.post(url, List.of("a"),
                        Map.of("Content-Type", "multipart/form-data"), Echo.class));
    }

    @Test
    void put() {
        var url = HttpTestServer.url("/echo");

        var result = HttpUtil.put(url, Echo.class);
        assertEquals("PUT", result.getMethod());
        assertEquals("", result.getBody());

        result = HttpUtil.put(url, Map.of("a", "b"), Echo.class);
        assertTrue(result.getBody().contains("\"a\":\"b\""));

        result = HttpUtil.put(url, Map.of("a", "b"), Map.of("X-Test", "h"), Echo.class);
        assertEquals("h", result.getHeader());

        result = HttpUtil.put(url, Map.of("a", "b"), "UTF-8", Echo.class);
        assertEquals("PUT", result.getMethod());

        result = HttpUtil.put(url, Map.of("a", "b"), Map.of("X-Test", "h4"), "UTF-8", Echo.class);
        assertEquals("h4", result.getHeader());
    }

    @Test
    void delete() {
        var url = HttpTestServer.url("/echo");

        var result = HttpUtil.delete(url, Echo.class);
        assertEquals("DELETE", result.getMethod());
        assertEquals("", result.getBody());

        result = HttpUtil.delete(url, Map.of("a", "b"), Echo.class);
        assertTrue(result.getBody().contains("\"a\":\"b\""));

        result = HttpUtil.delete(url, Map.of("a", "b"), Map.of("X-Test", "h"), Echo.class);
        assertEquals("h", result.getHeader());

        result = HttpUtil.delete(url, Map.of("a", "b"), "UTF-8", Echo.class);
        assertEquals("DELETE", result.getMethod());

        result = HttpUtil.delete(url, Map.of("a", "b"), Map.of("X-Test", "h5"), "UTF-8", Echo.class);
        assertEquals("h5", result.getHeader());
    }

    @Test
    void jsonResult() {
        var url = HttpTestServer.url("/echo");
        var result = Json.toBean(Json.toJson(Map.of("x", 1)), Map.class);
        assertEquals(1, ((Number) result.get("x")).intValue());
    }

    public static class Echo {
        private String method;
        private String body;
        private String header;
        private String contentType;

        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public String getBody() {
            return body;
        }

        public void setBody(String body) {
            this.body = body;
        }

        public String getHeader() {
            return header;
        }

        public void setHeader(String header) {
            this.header = header;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }
}
