package com.insight.utils;

import com.insight.utils.pojo.auth.TokenKey;
import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Json} 单元测试
 */
class JsonTest {

    @Test
    void toJson() {
        assertNull(Json.toJson(null));
        assertEquals("abc", Json.toJson("abc"));

        var json = Json.toJson(bean());
        assertTrue(json.contains("\"id\":1"));
        assertTrue(json.contains("\"name\":\"n\""));
        assertTrue(json.contains("\"date\":\"2024-01-02\""));
        assertTrue(json.contains("\"time\":\"2024-01-02 03:04:05\""));
        assertTrue(json.contains("\"lt\":\"06:07:08\""));
    }

    @Test
    void toPrettyJson() {
        assertNull(Json.toPrettyJson(null));
        var json = Json.toPrettyJson(bean());
        assertTrue(json.contains("\n"));
        assertTrue(json.contains("\"name\" : \"n\""));
    }

    @Test
    void toBean() {
        var bean = bean();
        var clone = Json.toBean(bean, Bean.class);
        assertEquals(bean.getId(), clone.getId());
        assertEquals(bean.getName(), clone.getName());

        var parsed = Json.toBean("{\"id\":2,\"name\":\"x\"}", Bean.class);
        assertEquals(2L, parsed.getId());
        assertEquals("x", parsed.getName());

        assertNull(Json.toBean(null, Bean.class));
        assertNull(Json.toBean("", Bean.class));
        assertNull(Json.toBean("not-json", Bean.class));
        assertEquals("abc", Json.toBean("abc", String.class));
        assertThrows(BusinessException.class, () -> Json.toBean("{bad", Bean.class));
    }

    @Test
    void toList() {
        var list = Json.toList(List.of(bean()), Bean.class);
        assertEquals(1, list.size());
        assertEquals("n", list.get(0).getName());

        var parsed = Json.toList("[{\"name\":\"a\"},{\"name\":\"b\"}]", Bean.class);
        assertEquals(2, parsed.size());
        assertEquals("b", parsed.get(1).getName());

        assertNull(Json.toList(null, Bean.class));
        assertNull(Json.toList("", Bean.class));
        assertNull(Json.toList("{\"name\":\"a\"}", Bean.class));
        assertThrows(BusinessException.class, () -> Json.toList("[1,2", Bean.class));
    }

    @Test
    void toMap() {
        assertEquals(1, ((Number) Json.toMap("{\"a\":1}").get("a")).intValue());
        assertEquals("n", Json.toMap(bean()).get("name"));

        assertNull(Json.toMap(null));
        assertNull(Json.toMap(""));
        assertNull(Json.toMap("[]"));
        assertThrows(BusinessException.class, () -> Json.toMap("{bad"));
    }

    @Test
    void toTreeMap() {
        var map = Json.toTreeMap("{\"b\":2,\"a\":1}");
        assertEquals("a", map.firstKey());
        assertEquals("b", map.lastKey());

        assertNull(Json.toTreeMap(null));
        assertNull(Json.toTreeMap(""));
        assertNull(Json.toTreeMap("[]"));
        assertThrows(BusinessException.class, () -> Json.toTreeMap("{bad"));
    }

    @Test
    void toStringValueMap() {
        var map = Json.toStringValueMap("{\"a\":\"x\",\"b\":1,\"c\":null}");
        assertEquals("x", map.get("a"));
        assertEquals("1", map.get("b"));
        assertFalse(map.containsKey("c"));

        var tree = Json.toStringValueMap(bean());
        assertEquals("1", tree.get("id"));

        assertNull(Json.toStringValueMap(null));
        assertNull(Json.toStringValueMap(""));
        assertNull(Json.toStringValueMap("[]"));
        assertThrows(BusinessException.class, () -> Json.toStringValueMap("{bad"));
    }

    @Test
    void base64() {
        assertNull(Json.toBase64(null));

        var base64 = Json.toBase64(bean());
        var bean = Json.toBeanFromBase64(base64, Bean.class);
        assertEquals("n", bean.getName());

        assertNull(Json.toBeanFromBase64(null, Bean.class));
    }

    @Test
    void toToken() {
        var key = new TokenKey(1L, 2L, 3L);
        key.setSecret("s");

        var token = Json.toToken(Json.toBase64(key));
        assertEquals(1L, token.getAppId());
        assertEquals(2L, token.getTenantId());
        assertEquals(3L, token.getUserId());
        assertEquals("s", token.getSecret());
    }

    @Test
    void getValue() {
        var json = "{\"id\":1,\"name\":\"x\",\"list\":[1,2]}";
        assertEquals(1L, Json.getValue(json, "id", Long.class));
        assertEquals("x", Json.getValue(json, "name", String.class));
        assertEquals("x", Json.getValue(json, "name"));
        assertNull(Json.getValue(json, "missing"));
        assertNull(Json.getValue(json, "missing", String.class));
        assertEquals(List.of(1, 2), Json.getListValue(json, "list", Integer.class));
        assertNull(Json.getListValue(json, "missing", Integer.class));
        assertNull(Json.getValue("not-json", "id", Long.class));
    }

    static Bean bean() {
        var bean = new Bean();
        bean.setId(1L);
        bean.setName("n");
        bean.setDate(LocalDate.of(2024, 1, 2));
        bean.setTime(LocalDateTime.of(2024, 1, 2, 3, 4, 5));
        bean.setLt(LocalTime.of(6, 7, 8));
        bean.setTags(List.of("a", "b"));
        return bean;
    }

    public static class Bean implements Serializable {
        private Long id;
        private String name;
        private LocalDate date;
        private LocalDateTime time;
        private LocalTime lt;
        private List<String> tags;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public LocalDateTime getTime() {
            return time;
        }

        public void setTime(LocalDateTime time) {
            this.time = time;
        }

        public LocalTime getLt() {
            return lt;
        }

        public void setLt(LocalTime lt) {
            this.lt = lt;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }
    }
}
