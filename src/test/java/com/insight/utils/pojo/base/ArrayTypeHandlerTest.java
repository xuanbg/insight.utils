package com.insight.utils.pojo.base;

import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ArrayTypeHandler} 单元测试
 */
class ArrayTypeHandlerTest {

    @Test
    void constructor() {
        assertThrows(IllegalArgumentException.class, () -> new ArrayTypeHandler<>(null));
        assertNotNull(new ArrayTypeHandler<>(Bean.class));
    }

    @Test
    void setParameter() throws Exception {
        var ps = mock(PreparedStatement.class);
        new ArrayTypeHandler<>(Bean.class).setNonNullParameter(ps, 1, List.of(bean("n")), JdbcType.VARCHAR);

        verify(ps).setString(eq(1), argThat(s -> s.contains("\"name\":\"n\"")));
    }

    @Test
    void getByColumnName() throws Exception {
        var rs = mock(ResultSet.class);
        when(rs.getString("data")).thenReturn("[{\"name\":\"n\"}]");

        var result = new ArrayTypeHandler<>(Bean.class).getNullableResult(rs, "data");
        assertEquals(1, result.size());
        assertEquals("n", result.get(0).getName());

        when(rs.getString("data")).thenReturn(null);
        assertNull(new ArrayTypeHandler<>(Bean.class).getNullableResult(rs, "data"));
    }

    @Test
    void getByColumnIndex() throws Exception {
        var rs = mock(ResultSet.class);
        when(rs.getString(2)).thenReturn("[{\"name\":\"m\"}]");

        var result = new ArrayTypeHandler<>(Bean.class).getNullableResult(rs, 2);
        assertEquals("m", result.get(0).getName());
    }

    @Test
    void getByCallableStatement() throws Exception {
        var cs = mock(CallableStatement.class);
        when(cs.getString(3)).thenReturn("[{\"name\":\"c\"}]");

        var result = new ArrayTypeHandler<>(Bean.class).getNullableResult(cs, 3);
        assertEquals("c", result.get(0).getName());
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
