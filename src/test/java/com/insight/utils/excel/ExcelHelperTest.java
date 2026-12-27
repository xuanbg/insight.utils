package com.insight.utils.excel;

import com.insight.utils.pojo.base.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link ExcelHelper} 单元测试
 */
class ExcelHelperTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorsAndSheets() {
        assertThrows(BusinessException.class, () -> new ExcelHelper((ExcelVer) null));

        var helper = new ExcelHelper();
        assertFalse(helper.sheetIsExist(-1));
        assertFalse(helper.sheetIsExist(0));
        assertFalse(helper.sheetIsExist("Sheet1"));
        assertFalse(helper.verifyColumns(-1, "姓名"));
        assertFalse(helper.verifyColumns(-1, Row.class));

        helper.createTemplate(Row.class);
        assertTrue(helper.sheetIsExist(0));
        assertTrue(helper.sheetIsExist("Sheet1"));

        helper.createTemplate("Custom", Row.class);
        assertTrue(helper.sheetIsExist("Custom"));

        var xls = new ExcelHelper(ExcelVer.XLS);
        xls.createTemplate(Row.class);
        assertTrue(xls.sheetIsExist(0));
    }

    @Test
    void verifyColumns() {
        var helper = new ExcelHelper();
        helper.createTemplate(Row.class);

        assertTrue(helper.verifyColumns(0, "姓名,年龄"));
        assertTrue(helper.verifyColumns("Sheet1", "姓名"));
        assertFalse(helper.verifyColumns(0, "姓名,不存在"));
        assertFalse(helper.verifyColumns("none", "姓名"));
        assertTrue(helper.verifyColumns(0, (String) null));

        assertTrue(helper.verifyColumns(0, Row.class));
        assertTrue(helper.verifyColumns("Sheet1", Row.class));
        assertFalse(helper.verifyColumns(0, MissingRow.class));
        assertFalse(helper.verifyColumns("none", Row.class));
        assertFalse(helper.verifyColumns(0, (Class<?>) null));
    }

    @Test
    void exportAndImportStream() throws Exception {
        var rows = List.of(
                new Row("张三", 30, LocalDate.of(2024, 1, 2), "note"),
                new Row("李四", 18, LocalDate.of(2023, 12, 31), null));

        var helper = new ExcelHelper();
        var stream = helper.exportStream(rows);
        var bytes = ((ByteArrayOutputStream) stream).toByteArray();
        assertTrue(bytes.length > 0);

        var imported = new ExcelHelper(bytes).importSheet(Row.class);
        assertEquals(2, imported.size());
        assertEquals("张三", imported.get(0).getName());
        assertEquals(30, imported.get(0).getAge().intValue());
        assertEquals(LocalDate.of(2024, 1, 2), imported.get(0).getBirthday());
        assertNull(imported.get(0).getNote());
        assertEquals("李四", imported.get(1).getName());
    }

    @Test
    void exportAndImportNamedSheet() throws Exception {
        var rows = List.of(new Row("王五", 20, LocalDate.of(2024, 3, 4), null));

        var helper = new ExcelHelper();
        OutputStream stream = helper.exportStream(rows, "Students");
        assertNotNull(stream);
        assertTrue(helper.sheetIsExist("Students"));

        var bytes = ((ByteArrayOutputStream) stream).toByteArray();
        var imported = new ExcelHelper(new ByteArrayInputStream(bytes)).importSheet("Students", Row.class);
        assertEquals(1, imported.size());
        assertEquals("王五", imported.get(0).getName());
    }

    @Test
    void exportFile() throws Exception {
        var rows = List.of(new Row("赵六", 25, LocalDate.of(2024, 5, 6), null));

        var helper = new ExcelHelper();
        helper.createTemplate(Row.class);
        var path = helper.exportFile(tempDir.toString(), "plain");
        assertTrue(Files.exists(Path.of(path)));
        assertTrue(path.endsWith(".xlsx"));

        var helper2 = new ExcelHelper();
        var path2 = helper2.exportFile(tempDir.toString(), "rows", rows);
        assertTrue(Files.exists(Path.of(path2)));

        var helper3 = new ExcelHelper();
        var path3 = helper3.exportFile(tempDir.toString(), "named", rows, "Data");
        assertTrue(Files.exists(Path.of(path3)));

        var imported = new ExcelHelper(path3).importSheet("Data", Row.class);
        assertEquals(1, imported.size());
        assertEquals("赵六", imported.get(0).getName());
    }

    @Test
    void exportFileErrors() throws Exception {
        var helper = new ExcelHelper();
        helper.createTemplate(Row.class);

        assertThrows(BusinessException.class, () -> helper.exportFile(null, "x"));
        assertThrows(BusinessException.class, () -> helper.exportFile("", "x"));

        var file = Files.createFile(tempDir.resolve("not-a-dir"));
        assertThrows(BusinessException.class, () -> helper.exportFile(file.toString(), "x"));

        var nested = tempDir.resolve("a/b/c");
        var path = helper.exportFile(nested.toString(), "x");
        assertTrue(Files.exists(Path.of(path)));
    }

    @Test
    void xlsRoundTrip() throws Exception {
        var rows = List.of(new Row("xls", 1, LocalDate.of(2024, 1, 1), null));

        var helper = new ExcelHelper(ExcelVer.XLS);
        var stream = helper.exportStream(rows, "Xls");
        var bytes = ((ByteArrayOutputStream) stream).toByteArray();

        var imported = new ExcelHelper(bytes).importSheet(0, Row.class);
        assertEquals(1, imported.size());
        assertEquals("xls", imported.get(0).getName());
        assertEquals(1, imported.get(0).getAge().intValue());
    }

    @Test
    void emptyAndNullLists() throws Exception {
        var helper = new ExcelHelper();
        helper.createSheet(null);
        helper.createSheet(List.of());
        helper.createSheet(Arrays.asList(null, null));
        assertFalse(helper.sheetIsExist(0));

        helper.createTemplate(Row.class);
        assertTrue(helper.exportStream().toByteArray().length > 0);
    }

    @Test
    void createSheetSkipsLeadingNullRow() throws Exception {
        var rows = Arrays.asList(null, new Row("a", 1, LocalDate.of(2024, 1, 1), null));
        var bytes = ((ByteArrayOutputStream) new ExcelHelper().exportStream(rows)).toByteArray();

        var imported = new ExcelHelper(bytes).importSheet(Row.class);
        assertEquals(1, imported.size());
        assertEquals("a", imported.get(0).getName());
    }

    @Test
    void importSheetVariants() throws Exception {
        var rows = List.of(new Row("a", 1, LocalDate.of(2024, 1, 1), null));
        var bytes = ((ByteArrayOutputStream) new ExcelHelper().exportStream(rows)).toByteArray();

        var helper = new ExcelHelper(bytes);
        assertEquals(1, helper.importSheet(Row.class).size());
        assertEquals(1, helper.importSheet(0, Row.class).size());
        assertEquals(1, helper.importSheet("Sheet1", Row.class).size());
        assertTrue(helper.importSheet(-1, Row.class).isEmpty());
        assertTrue(helper.importSheet(99, Row.class).isEmpty());
    }

    public static class Row {
        @ColumnName("姓名")
        private String name;

        @ColumnName(value = "年龄", polic = ColumnName.Policy.Required)
        private Integer age;

        @ColumnName(value = "生日", dateFormat = "yyyy/MM/dd")
        private LocalDate birthday;

        @ColumnName(value = "备注", polic = ColumnName.Policy.Ignorable)
        private String note;

        public Row() {
        }

        public Row(String name, Integer age, LocalDate birthday, String note) {
            this.name = name;
            this.age = age;
            this.birthday = birthday;
            this.note = note;
        }

        public String getName() {
            return name;
        }

        public Integer getAge() {
            return age;
        }

        public LocalDate getBirthday() {
            return birthday;
        }

        public String getNote() {
            return note;
        }
    }

    public static class MissingRow {
        @ColumnName(value = "缺失列", polic = ColumnName.Policy.Required)
        private String missing;
    }
}
