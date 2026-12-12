package com.insight.utils.common;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link MultiDateDeserializer} 单元测试
 */
class MultiDateDeserializerTest {

    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new SimpleModule().addDeserializer(LocalDateTime.class, new MultiDateDeserializer()))
            .build();

    @Test
    void deserialize() {
        assertEquals(LocalDateTime.of(2024, 1, 2, 0, 0),
                mapper.readValue("\"2024-01-02\"", LocalDateTime.class));
        assertEquals(LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                mapper.readValue("\"2024-01-02 03:04:05\"", LocalDateTime.class));
    }
}
