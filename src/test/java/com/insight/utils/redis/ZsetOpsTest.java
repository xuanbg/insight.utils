package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

        when(TestRedis.ZSET.range("k", 0L, 4L)).thenReturn(values);
        assertEquals(List.of("a", "b"), ZsetOps.range("k", 5L));

        when(TestRedis.ZSET.range("k", 1L, 2L)).thenReturn(values);
        assertEquals(List.of("a", "b"), ZsetOps.range("k", 1L, 2L));

        when(TestRedis.ZSET.range("k", -2L, -1L)).thenReturn(values);
        assertEquals(List.of("a", "b"), ZsetOps.range("k", -2L, -1L));

        when(TestRedis.ZSET.range("missing", 0L, -1L)).thenReturn(null);
        assertTrue(ZsetOps.range("missing").isEmpty());

        when(TestRedis.ZSET.range("empty", 0L, -1L)).thenReturn(Set.of());
        assertTrue(ZsetOps.range("empty").isEmpty());
    }

    @Test
    void rangeByCount() {
        Set<String> values = new LinkedHashSet<>(List.of("a", "b"));
        when(TestRedis.ZSET.range("all", 0L, -1L)).thenReturn(values);

        assertEquals(List.of("a", "b"), ZsetOps.range("all", -1L));

        assertTrue(ZsetOps.range("k", (Long) null).isEmpty());
        assertTrue(ZsetOps.range("k", 0L).isEmpty());
    }

    @Test
    void rangeInvalidArguments() {
        assertTrue(ZsetOps.range(null).isEmpty());
        assertTrue(ZsetOps.range("k", (Long) null, -1L).isEmpty());
        assertTrue(ZsetOps.range("k", 0L, null).isEmpty());
        assertTrue(ZsetOps.range("k", 2L, 1L).isEmpty());

        verifyNoInteractions(TestRedis.ZSET);
        verify(TestRedis.ZSET, never()).range("k", 2L, 1L);
    }

    @Test
    void reverseRange() {
        Set<String> values = new LinkedHashSet<>(List.of("b", "a"));
        when(TestRedis.ZSET.reverseRange("k", 0L, -1L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k"));

        when(TestRedis.ZSET.reverseRange("k", 0L, 4L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k", 5L));

        when(TestRedis.ZSET.reverseRange("k", 1L, 2L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k", 1L, 2L));

        when(TestRedis.ZSET.reverseRange("k", -2L, -1L)).thenReturn(values);
        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("k", -2L, -1L));

        when(TestRedis.ZSET.reverseRange("missing", 0L, -1L)).thenReturn(null);
        assertTrue(ZsetOps.reverseRange("missing").isEmpty());
    }

    @Test
    void reverseRangeByCount() {
        Set<String> values = new LinkedHashSet<>(List.of("b", "a"));
        when(TestRedis.ZSET.reverseRange("all", 0L, -1L)).thenReturn(values);

        assertEquals(List.of("b", "a"), ZsetOps.reverseRange("all", -1L));

        assertTrue(ZsetOps.reverseRange("k", (Long) null).isEmpty());
        assertTrue(ZsetOps.reverseRange("k", 0L).isEmpty());
    }

    @Test
    void reverseRangeInvalidArguments() {
        assertTrue(ZsetOps.reverseRange(null).isEmpty());
        assertTrue(ZsetOps.reverseRange("k", (Long) null, -1L).isEmpty());
        assertTrue(ZsetOps.reverseRange("k", 0L, null).isEmpty());
        assertTrue(ZsetOps.reverseRange("k", 2L, 1L).isEmpty());

        verifyNoInteractions(TestRedis.ZSET);
        verify(TestRedis.ZSET, never()).reverseRange("k", 2L, 1L);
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
