package com.insight.utils.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link IDGenderConfig} 单元测试
 */
class IDGenderConfigTest {

    @Test
    void machineId() {
        var config = new IDGenderConfig();
        assertEquals(0L, config.getMachineId());

        config.setMachineId(5);
        assertEquals(5L, config.getMachineId());

        var creator = config.getSnowFlakeFactory();
        assertNotNull(creator);
        assertNotNull(creator.nextId(1));
    }
}
