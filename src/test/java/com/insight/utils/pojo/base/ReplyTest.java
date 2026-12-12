package com.insight.utils.pojo.base;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Reply} 单元测试
 */
class ReplyTest {

    @Test
    void success() {
        var reply = new Reply();
        assertFalse(reply.getSuccess());

        reply.setCode(200);
        assertTrue(reply.getSuccess());
        reply.setCode(299);
        assertTrue(reply.getSuccess());
        reply.setCode(300);
        assertFalse(reply.getSuccess());
        reply.setCode(199);
        assertFalse(reply.getSuccess());
    }

    @Test
    void properties() {
        var reply = new Reply();
        reply.setCode(201);
        reply.setMessage("msg");
        reply.setData("data");
        reply.setOption("option");

        assertEquals(201, reply.getCode().intValue());
        assertEquals("msg", reply.getMessage());
        assertEquals("data", reply.getData());
        assertEquals("option", reply.getOption());
        assertEquals(201, reply.toMap().get("code"));
    }

    @Test
    void fromData() {
        var bean = bean("n");
        var reply = new Reply();
        reply.setData(bean);

        assertEquals("n", reply.getBeanFromData(Bean.class).getName());

        reply.setData(List.of(bean));
        var list = reply.getListFromData(Bean.class);
        assertEquals(1, list.size());
        assertEquals("n", list.get(0).getName());
    }

    @Test
    void fromOption() {
        var bean = bean("o");
        var reply = new Reply();
        reply.setOption(bean);

        assertEquals("o", reply.getBeanFromOption(Bean.class).getName());

        reply.setOption(List.of(bean, bean("p")));
        var list = reply.getListFromOption(Bean.class);
        assertEquals(2, list.size());
        assertEquals("p", list.get(1).getName());
    }

    private static Bean bean(String name) {
        var bean = new Bean();
        bean.setName(name);
        return bean;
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
}
