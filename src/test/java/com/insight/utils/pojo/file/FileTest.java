package com.insight.utils.pojo.file;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link File} 单元测试
 */
class FileTest {

    @Test
    void emptyFile() {
        var file = new File();
        assertNull(file.getFullPath());
        assertNull(file.getName());
        assertNull(file.getExt());
        assertNull(file.getPath());
        assertNull(file.getUrl());
        assertEquals(0, file.getType().intValue());
        assertFalse(file.isEquals(null));
    }

    @Test
    void windowsPathAndType() {
        var file = new File();
        file.setFile("C:\\data\\pic.png");

        assertEquals("/data/pic.png", file.getFullPath());
        assertEquals("pic", file.getName());
        assertEquals("png", file.getExt());
        assertEquals(1, file.getType().intValue());
        assertNull(file.getPath());

        file.setOwnerId(7L);
        assertEquals("7/picture/pic.png", file.getPath());
        assertEquals("/upload/7/picture/pic.png", file.getUrl());

        file.setPath("custom/path");
        assertEquals("custom/path", file.getPath());
        assertEquals("/upload/custom/path", file.getUrl());
    }

    @Test
    void unixPathAndExplicitFields() {
        var file = new File();
        file.setFile("/data/report.docx");
        assertEquals("/data/report.docx", file.getFullPath());
        assertEquals("report", file.getName());
        assertEquals("docx", file.getExt());
        assertEquals(4, file.getType().intValue());

        file.setName("custom");
        file.setExt("MP4");
        assertEquals("custom", file.getName());
        assertEquals("MP4", file.getExt());
        assertEquals(3, file.getType().intValue());

        var noExt = new File();
        noExt.setFile("/data/readme");
        assertEquals("readme", noExt.getName());
        assertNull(noExt.getExt());
        assertEquals(0, noExt.getType().intValue());
        assertNull(noExt.getPath());
    }

    @Test
    void isEquals() {
        var first = new File();
        first.setFile("/a/x.png");
        first.setHash("h");

        var second = new File();
        second.setFile("/b/x.png");
        second.setHash("h");
        assertTrue(first.isEquals(second));

        second.setHash("h2");
        assertFalse(first.isEquals(second));

        second.setHash("h");
        second.setExt("jpg");
        assertFalse(first.isEquals(second));
    }
}
