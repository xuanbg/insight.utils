package com.insight.utils.http;

import org.apache.http.client.methods.HttpUriRequest;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link HttpDeleteWithBody} 单元测试
 */
class HttpDeleteWithBodyTest {

    @Test
    void methodName() {
        assertEquals("DELETE", new HttpDeleteWithBody().getMethod());
    }

    @Test
    void constructors() {
        var byString = new HttpDeleteWithBody("http://example.com/a");
        assertEquals(URI.create("http://example.com/a"), byString.getURI());
        assertEquals("DELETE", byString.getMethod());

        var uri = URI.create("http://example.com/b");
        var byUri = new HttpDeleteWithBody(uri);
        assertEquals(uri, byUri.getURI());

        HttpUriRequest request = byUri;
        assertEquals("DELETE", request.getMethod());
    }
}
