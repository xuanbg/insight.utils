package com.insight.utils.excel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link ColumnName} 与 {@link FieldInfo} 单元测试
 */
class ColumnNameTest {

    @Test
    void annotationDefaults() throws Exception {
        var field = Sample.class.getDeclaredField("name");
        var annotation = field.getAnnotation(ColumnName.class);

        assertEquals("姓名", annotation.value());
        assertEquals("yyyy-MM-dd", annotation.dateFormat());
        assertEquals(ColumnName.Policy.None, annotation.polic());
    }

    @Test
    void annotationValues() throws Exception {
        var field = Sample.class.getDeclaredField("birthday");
        var annotation = field.getAnnotation(ColumnName.class);

        assertEquals("生日", annotation.value());
        assertEquals("yyyy/MM/dd", annotation.dateFormat());
        assertEquals(ColumnName.Policy.Required, annotation.polic());
    }

    @Test
    void fieldInfo() {
        var info = new FieldInfo();
        info.setFiledName("name");
        info.setTypeName("String");
        info.setColumnName("姓名");
        info.setDateFormat("yyyy-MM-dd");
        info.setColumnPolicy(ColumnName.Policy.Required);

        assertEquals("name", info.getFiledName());
        assertEquals("String", info.getTypeName());
        assertEquals("姓名", info.getColumnName());
        assertEquals("yyyy-MM-dd", info.getDateFormat());
        assertEquals(ColumnName.Policy.Required, info.getColumnPolicy());
    }

    @Test
    void excelVer() {
        assertArrayEquals(new ExcelVer[]{ExcelVer.XLS, ExcelVer.XLSX}, ExcelVer.values());
        assertEquals(ExcelVer.XLSX, ExcelVer.valueOf("XLSX"));
    }

    static class Sample {
        @ColumnName("姓名")
        private String name;

        @ColumnName(value = "生日", dateFormat = "yyyy/MM/dd", polic = ColumnName.Policy.Required)
        private String birthday;
    }
}
