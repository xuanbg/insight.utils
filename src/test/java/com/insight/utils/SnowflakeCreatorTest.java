package com.insight.utils;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link SnowflakeCreator} 单元测试
 */
class SnowflakeCreatorTest {

    @Test
    void constructor() {
        assertNotNull(new SnowflakeCreator(0));
        assertNotNull(new SnowflakeCreator(63));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeCreator(-1));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeCreator(64));
    }

    @Test
    void nextId() {
        var creator = new SnowflakeCreator(5);
        var id = creator.nextId(3);

        assertNotNull(id);
        assertTrue(id > 0);
        assertEquals(3L, id & 15L);
        assertEquals(5L, (id >> 16) & 63L);

        assertThrows(IllegalArgumentException.class, () -> creator.nextId(-1));
        assertThrows(IllegalArgumentException.class, () -> creator.nextId(16));
    }

    @Test
    void nextIdUnique() {
        var creator = new SnowflakeCreator(1);
        var ids = new HashSet<Long>();
        for (var i = 0; i < 1000; i++) {
            ids.add(creator.nextId(i & 15));
        }

        assertEquals(1000, ids.size());
    }
}
