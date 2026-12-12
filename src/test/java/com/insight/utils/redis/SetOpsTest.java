package com.insight.utils.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link SetOps} 单元测试
 */
class SetOpsTest {

    @BeforeEach
    void setUp() {
        TestRedis.reset();
    }

    @Test
    void members() {
        when(TestRedis.SET.members("k")).thenReturn(Set.of("a", "b"));
        var members = SetOps.members("k");
        assertEquals(2, members.size());
        assertTrue(members.containsAll(List.of("a", "b")));

        when(TestRedis.SET.members("missing")).thenReturn(null);
        assertTrue(SetOps.members("missing").isEmpty());
    }

    @Test
    void add() {
        SetOps.add("k", "v");
        verify(TestRedis.SET).add("k", "v");
    }

    @Test
    void remove() {
        when(TestRedis.SET.remove("k", "v")).thenReturn(1L);
        assertEquals(1L, SetOps.remove("k", "v").longValue());
    }
}
