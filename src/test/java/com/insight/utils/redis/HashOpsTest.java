package com.insight.utils.redis;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link HashOps} 单元测试
 */
class HashOpsTest {

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void hasKey() {
        when(TestRedis.HASH.hasKey("k", "f")).thenReturn(true);
        assertTrue(HashOps.hasKey("k", "f"));

        assertThrows(BusinessException.class, () -> HashOps.hasKey("k", null));
    }

    @Test
    void get() {
        when(TestRedis.HASH.get("k", "f")).thenReturn("v");
        assertEquals("v", HashOps.get("k", "f"));
        assertNull(HashOps.get("k", "missing"));

        assertThrows(BusinessException.class, () -> HashOps.get("k", null));
    }

    @Test
    void getTyped() {
        when(TestRedis.HASH.get("k", "f")).thenReturn("{\"name\":\"n\"}");
        var bean = HashOps.get("k", "f", Bean.class);
        assertEquals("n", bean.getName());

        assertNull(HashOps.get("k", "missing", Bean.class));
        assertThrows(BusinessException.class, () -> HashOps.get("k", null, Bean.class));
    }

    @Test
    void entries() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("name", "n");
        map.put("obj", "{\"a\":1}");
        map.put("list", "[1,2]");
        map.put("text", "  v  ");
        map.put("null", null);
        when(TestRedis.HASH.entries("k")).thenReturn(map);

        var entries = HashOps.entries("k");
        assertEquals("n", entries.get("name"));
        assertEquals(Map.of("a", 1), entries.get("obj"));
        assertEquals(List.of(1, 2), entries.get("list"));
        assertEquals("v", entries.get("text"));
        assertTrue(entries.containsKey("null"));
        assertNull(entries.get("null"));

        assertEquals("n", HashOps.entries("k", Bean.class).getName());

        when(TestRedis.HASH.entries("empty")).thenReturn(null);
        assertTrue(HashOps.entries("empty").isEmpty());
    }

    @Test
    void entriesDecodesNestedJson() {
        Map<Object, Object> map = new HashMap<>();
        map.put("name", "n");
        map.put("profile", "{\"city\":\"bj\"}");
        map.put("tags", "[\"a\",\"b\"]");
        when(TestRedis.HASH.entries("k")).thenReturn(map);

        var bean = HashOps.entries("k", ProfileBean.class);
        assertEquals("n", bean.getName());
        assertEquals("bj", bean.getProfile().getCity());
        assertEquals(List.of("a", "b"), bean.getTags());

        when(TestRedis.HASH.entries("missing")).thenReturn(Map.of());
        var empty = HashOps.entries("missing", ProfileBean.class);
        assertNotNull(empty);
        assertNull(empty.getName());
    }

    @Test
    void entriesKeepsMalformedJsonAsString() {
        when(TestRedis.HASH.entries("curly")).thenReturn(Map.of("name", "{bad"));
        assertEquals("{bad", HashOps.entries("curly", Bean.class).getName());

        when(TestRedis.HASH.entries("bracket")).thenReturn(Map.of("name", "[note"));
        assertEquals("[note", HashOps.entries("bracket", Bean.class).getName());
    }

    @Test
    void keys() {
        Set<Object> keys = new HashSet<>();
        keys.add("a");
        when(TestRedis.HASH.keys("k")).thenReturn(keys);

        assertEquals(List.of("a"), HashOps.keys("k"));
    }

    @Test
    void values() {
        List<Object> values = List.of("a", "b");
        when(TestRedis.HASH.values("k")).thenReturn(values);

        assertEquals(values, HashOps.values("k"));
    }

    @Test
    void valuesTyped() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("a", "{\"name\":\"n\"}");
        map.put("b", "{\"name\":\"m\"}");
        when(TestRedis.HASH.entries("k")).thenReturn(map);

        var beans = HashOps.values("k", Bean.class);
        assertEquals(2, beans.size());
        assertEquals("n", beans.get(0).getName());
        assertEquals("m", beans.get(1).getName());
    }

    @Test
    void put() {
        HashOps.put("k", "f", "v");
        verify(TestRedis.HASH).put("k", "f", "v");

        HashOps.put("k", "f", Map.of("a", 1));
        verify(TestRedis.HASH).put("k", "f", "{\"a\":1}");

        HashOps.put("k", 1, "v");
        verify(TestRedis.HASH).put("k", "1", "v");

        assertThrows(BusinessException.class, () -> HashOps.put("k", null, "v"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void putAll() {
        HashOps.putAll("k", Map.of("a", "x", "b", List.of(1, 2)));

        ArgumentCaptor<Map> captor = ArgumentCaptor.forClass(Map.class);
        verify(TestRedis.HASH).putAll(org.mockito.ArgumentMatchers.eq("k"), captor.capture());

        var captured = captor.getValue();
        assertEquals("x", captured.get("a"));
        assertEquals("[1,2]", captured.get("b"));

        HashOps.putAll("empty", Map.of());
        HashOps.putAll("null", null);
    }

    @Test
    void increment() {
        when(TestRedis.HASH.increment("k", "f", 1)).thenReturn(3L);
        assertEquals(3L, HashOps.increment("k", "f").longValue());
        verify(TestRedis.HASH).increment("k", "f", 1);

        when(TestRedis.HASH.increment("k", "1", 1)).thenReturn(4L);
        assertEquals(4L, HashOps.increment("k", 1).longValue());
        verify(TestRedis.HASH).increment("k", "1", 1);

        assertThrows(BusinessException.class, () -> HashOps.increment("k", null));
    }

    @Test
    void delete() {
        HashOps.delete("k", "f");
        verify(TestRedis.HASH).delete("k", "f");

        assertThrows(BusinessException.class, () -> HashOps.delete("k", null));
    }

    public static class Bean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class ProfileBean {
        private String name;
        private Profile profile;
        private List<String> tags;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Profile getProfile() {
            return profile;
        }

        public void setProfile(Profile profile) {
            this.profile = profile;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }
    }

    public static class Profile {
        private String city;

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }
    }
}
