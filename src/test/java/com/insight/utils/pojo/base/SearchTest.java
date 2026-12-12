package com.insight.utils.pojo.base;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link Search} 单元测试
 */
class SearchTest {

    @Test
    void constructor() {
        assertNull(new Search().getId());
        assertEquals(7L, new Search(7L).getId().longValue());
    }

    @Test
    void ownerIsEmpty() {
        assertTrue(new Search().ownerIsEmpty());

        var search = new Search();
        search.setTenantId(1L);
        assertFalse(search.ownerIsEmpty());

        search = new Search();
        search.setOrgId(1L);
        assertFalse(search.ownerIsEmpty());

        search = new Search();
        search.setOrgCode("code");
        assertFalse(search.ownerIsEmpty());

        search = new Search();
        search.setOwnerId(1L);
        assertFalse(search.ownerIsEmpty());
    }

    @Test
    void orderByIsEmpty() {
        var search = new Search();
        assertTrue(search.orderByIsEmpty());
        search.setOrderBy("id");
        assertFalse(search.orderByIsEmpty());
        search.setOrderBy("");
        assertTrue(search.orderByIsEmpty());
    }

    @Test
    void pageNum() {
        var search = new Search();
        assertEquals(1, search.getPageNum().intValue());
        search.setPageNum(0);
        assertEquals(1, search.getPageNum().intValue());
        search.setPageNum(1);
        assertEquals(1, search.getPageNum().intValue());
        search.setPageNum(5);
        assertEquals(5, search.getPageNum().intValue());
        search.setPageNum(100_000);
        assertEquals(10_000, search.getPageNum().intValue());
    }

    @Test
    void pageSize() {
        var search = new Search();
        assertEquals(10, search.getPageSize().intValue());
        search.setPageSize(0);
        assertEquals(10, search.getPageSize().intValue());
        search.setPageSize(-5);
        assertEquals(10, search.getPageSize().intValue());
        search.setPageSize(20);
        assertEquals(20, search.getPageSize().intValue());
        search.setPageSize(100_000);
        assertEquals(10_000, search.getPageSize().intValue());
    }

    @Test
    void offset() {
        var search = new Search();
        search.setPageNum(2);
        search.setPageSize(10);
        assertEquals(10, search.getOffset().intValue());

        search.setOffset(-5);
        assertEquals(0, search.getOffset().intValue());
        search.setOffset(30);
        assertEquals(30, search.getOffset().intValue());
    }

    @Test
    void orderBy() {
        var search = new Search();
        assertEquals("id desc", search.getOrderBy());

        search.setOrderBy("id");
        assertEquals("id", search.getOrderBy());

        search.setOrderBy("userName");
        assertEquals("user_name", search.getOrderBy());

        search.setOrderBy("ID");
        assertEquals("id", search.getOrderBy());

        search.setOrderBy("id DESC");
        assertEquals("id desc", search.getOrderBy());

        search.setOrderBy("id desc, name");
        assertEquals("id desc, name", search.getOrderBy());

        search.setOrderBy("id; drop table");
        assertEquals("id desc", search.getOrderBy());
    }

    @Test
    void properties() {
        var search = new Search();
        search.setId(1L);
        search.setTenantId(2L);
        search.setOrgId(3L);
        search.setOrgCode("org");
        search.setAppId(4L);
        search.setOwnerId(5L);
        search.setOwner("owner");
        search.setType(6);
        search.setCode("code");
        search.setKeyword("keyword");
        search.setValue("value");
        search.setStatus(1);
        search.setInvalid(true);
        search.setStartDate(LocalDate.of(2024, 1, 1));
        search.setEndDate(LocalDate.of(2024, 1, 31));
        search.setYear("2024");
        search.setWeeks(2);
        search.setStringSet(List.of("a"));
        search.setLongSet(List.of(1L));
        search.setLastId(9L);

        assertEquals(1L, search.getId().longValue());
        assertEquals(2L, search.getTenantId().longValue());
        assertEquals(3L, search.getOrgId().longValue());
        assertEquals("org", search.getOrgCode());
        assertEquals(4L, search.getAppId().longValue());
        assertEquals(5L, search.getOwnerId().longValue());
        assertEquals("owner", search.getOwner());
        assertEquals(6, search.getType().intValue());
        assertEquals("code", search.getCode());
        assertEquals("keyword", search.getKeyword());
        assertEquals("value", search.getValue());
        assertEquals(1, search.getStatus().intValue());
        assertTrue(search.getInvalid());
        assertEquals(LocalDate.of(2024, 1, 1), search.getStartDate());
        assertEquals(LocalDate.of(2024, 2, 1), search.getEndDate());
        assertEquals("2024", search.getYear());
        assertEquals(2, search.getWeeks().intValue());
        assertEquals(List.of("a"), search.getStringSet());
        assertEquals(List.of(1L), search.getLongSet());
        assertEquals(9L, search.getLastId().longValue());
    }
}
