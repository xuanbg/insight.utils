package com.insight.utils.common;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link JsonConfig} 单元测试
 */
class JsonConfigTest {

    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JsonConfig().localDateTimeModule())
            .build();

    @Test
    void longAsString() {
        assertEquals("\"1\"", mapper.writeValueAsString(1L));
        assertEquals("\"2\"", mapper.writeValueAsString(2L));
    }

    @Test
    void serializeTimeTypes() {
        assertEquals("\"2024-01-02\"", mapper.writeValueAsString(LocalDate.of(2024, 1, 2)));
        assertEquals("\"2024-01-02 03:04:05\"",
                mapper.writeValueAsString(LocalDateTime.of(2024, 1, 2, 3, 4, 5)));
        assertEquals("\"06:07:08\"", mapper.writeValueAsString(LocalTime.of(6, 7, 8)));
    }

    @Test
    void deserializeTimeTypes() {
        assertEquals(LocalDate.of(2024, 1, 2), mapper.readValue("\"2024-01-02\"", LocalDate.class));
        assertEquals(LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                mapper.readValue("\"2024-01-02 03:04:05\"", LocalDateTime.class));
        assertEquals(LocalTime.of(6, 7, 8), mapper.readValue("\"06:07:08\"", LocalTime.class));
    }
}
