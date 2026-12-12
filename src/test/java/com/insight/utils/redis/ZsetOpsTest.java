package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ZsetOps} 单元测试
 */
class ZsetOpsTest {

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void range() {
        Set<String> values = new LinkedHashSet<>(List.of("a", "b"));
        when(TestRedis.ZSET.range("k", 0L, -1L)).thenReturn(values);
        assertEquals(List.of("a", "b"), ZsetOps.range("k"));

        when(TestRedis.ZSET.range("k", 0L, 5L)).thenReturn(values);
        assertEquals(List.of("a", "b"), ZsetOps.range("k", 5L));

        when(TestRedis.ZSET.range("k", 1L, 2L)).thenReturn(values);
        assertEquals(List.of("a", "b"), ZsetOps.range("k", 1L, 2L));

        when(TestRedis.ZSET.range("missing", 0L, -1L)).thenReturn(null);
        assertTrue(ZsetOps.range("missing").isEmpty());

        when(TestRedis.ZSET.range("empty", 0L, -1L)).thenReturn(Set.of());
        assertTrue(ZsetOps.range("empty").isEmpty());
    }

    @Test
    void reverseRange() {
        Set<String> values = new LinkedHashSet<>(List.of("b", "a"));
        when(TestRedis.ZSET.reverseRange("k", 0L, -1L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k"));

        when(TestRedis.ZSET.reverseRange("k", 0L, 5L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k", 5L));

        when(TestRedis.ZSET.reverseRange("k", 1L, 2L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k", 1L, 2L));

        when(TestRedis.ZSET.reverseRange("missing", 0L, -1L)).thenReturn(null);
        assertTrue(ZsetOps.reverseRange("missing").isEmpty());
    }

    @Test
    void add() {
        ZsetOps.add("k", "v");
        verify(TestRedis.ZSET).add("k", "v", 0.001);
    }

    @Test
    void incrementScore() {
        ZsetOps.incrementScore("k", "v");
        verify(TestRedis.ZSET).incrementScore("k", "v", 0.001);
    }

    @Test
    void score() {
        when(TestRedis.ZSET.score("k", "v")).thenReturn(0.5);
        assertEquals(0.5, ZsetOps.score("k", "v"));
    }

    @Test
    void rank() {
        when(TestRedis.ZSET.rank("k", "v")).thenReturn(1L);
        assertEquals(1L, ZsetOps.rank("k", "v").longValue());
    }

    @Test
    void remove() {
        when(TestRedis.ZSET.remove("k", "v")).thenReturn(1L);
        assertEquals(1L, ZsetOps.remove("k", "v").longValue());
    }
}
