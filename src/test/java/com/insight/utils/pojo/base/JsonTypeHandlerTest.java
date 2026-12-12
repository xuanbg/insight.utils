package com.insight.utils.pojo.base;

import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link JsonTypeHandler} 单元测试
 */
class JsonTypeHandlerTest {

    @Test
    void constructor() {
        assertThrows(IllegalArgumentException.class, () -> new JsonTypeHandler<>(null));
        assertNotNull(new JsonTypeHandler<>(Bean.class));
    }

    @Test
    void setParameter() throws Exception {
        var ps = mock(PreparedStatement.class);
        new JsonTypeHandler<>(Bean.class).setNonNullParameter(ps, 1, bean("n"), JdbcType.VARCHAR);

        verify(ps).setString(eq(1), argThat(s -> s.contains("\"name\":\"n\"")));
    }

    @Test
    void getByColumnName() throws Exception {
        var rs = mock(ResultSet.class);
        when(rs.getString("data")).thenReturn("{\"name\":\"n\"}");

        var result = new JsonTypeHandler<>(Bean.class).getNullableResult(rs, "data");
        assertEquals("n", result.getName());

        when(rs.getString("data")).thenReturn(null);
        assertNull(new JsonTypeHandler<>(Bean.class).getNullableResult(rs, "data"));
    }

    @Test
    void getByColumnIndex() throws Exception {
        var rs = mock(ResultSet.class);
        when(rs.getString(2)).thenReturn("{\"name\":\"m\"}");

        var result = new JsonTypeHandler<>(Bean.class).getNullableResult(rs, 2);
        assertEquals("m", result.getName());
    }

    @Test
    void getByCallableStatement() throws Exception {
        var cs = mock(CallableStatement.class);
        when(cs.getString(3)).thenReturn("{\"name\":\"c\"}");

        var result = new JsonTypeHandler<>(Bean.class).getNullableResult(cs, 3);
        assertEquals("c", result.getName());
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
