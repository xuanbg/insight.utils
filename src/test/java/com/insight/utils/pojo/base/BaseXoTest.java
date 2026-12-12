package com.insight.utils.pojo.base;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link BaseXo} 单元测试
 */
class BaseXoTest {

    @Test
    void convert() {
        var bean = new Source();
        bean.setName("n");
        bean.setAge(1);

        var target = bean.convert(Target.class);
        assertEquals("n", target.getName());
        assertEquals(1, target.getAge().intValue());
    }

    @Test
    void toMap() {
        var bean = new Source();
        bean.setName("n");

        Map<String, Object> map = bean.toMap();
        assertEquals("n", map.get("name"));

        TreeMap<String, Object> treeMap = bean.toTreeMap();
        assertEquals("n", treeMap.get("name"));
    }

    @Test
    void testToString() {
        var bean = new Source();
        bean.setName("n");
        var json = bean.toString();
        assertTrue(json.contains("\"name\":\"n\""));
        assertTrue(json.contains("\"age\":null"));
    }

    public static class Source extends BaseXo {
        private String name;
        private Integer age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }
    }

    public static class Target extends BaseXo {
        private String name;
        private Integer age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }
    }
}
