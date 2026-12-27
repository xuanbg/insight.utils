package com.insight.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link IDValidator} 单元测试
 */
class IDValidatorTest {

    private static final String VALID_18 = "11010519491231002X";
    private static final String VALID_15 = "110105491231002";

    @Test
    void isValidIdcard() {
        assertTrue(IDValidator.isValidIdcard(VALID_18));
        assertTrue(IDValidator.isValidIdcard(VALID_15));
        assertFalse(IDValidator.isValidIdcard(null));
        assertFalse(IDValidator.isValidIdcard(""));
        assertFalse(IDValidator.isValidIdcard("123"));
    }

    @Test
    void validate18Idcard() {
        assertTrue(IDValidator.validate18Idcard(VALID_18));
        assertTrue(IDValidator.validate18Idcard("11010519491231002x"));

        assertFalse(IDValidator.validate18Idcard(null));
        assertFalse(IDValidator.validate18Idcard("11010519491231002"));
        assertFalse(IDValidator.validate18Idcard("99010519491231002X"));
        assertFalse(IDValidator.validate18Idcard("11010519491331002X"));
        assertFalse(IDValidator.validate18Idcard("11010519490230002X"));
        assertFalse(IDValidator.validate18Idcard("110105194912310020"));
        assertFalse(IDValidator.validate18Idcard("1101051949123100AX"));
        assertFalse(IDValidator.validate18Idcard("11010519491231002A"));
        assertFalse(IDValidator.validate18Idcard("1101051949123100AX"));
        assertFalse(IDValidator.validate18Idcard("11010519491231002 "));
    }

    @Test
    void validate15Idcard() {
        assertTrue(IDValidator.validate15Idcard(VALID_15));

        assertFalse(IDValidator.validate15Idcard(null));
        assertFalse(IDValidator.validate15Idcard("11010549123100"));
        assertFalse(IDValidator.validate15Idcard("990105491231002"));
        assertFalse(IDValidator.validate15Idcard("110105491332002"));
        assertFalse(IDValidator.validate15Idcard("110105490230002"));
        assertFalse(IDValidator.validate15Idcard("11010549123100A"));
    }

    @Test
    void convertIdcarBy15bit() {
        var converted = IDValidator.convertIdcarBy15bit(VALID_15);
        assertNotNull(converted);
        assertEquals(18, converted.length());
        assertTrue(converted.startsWith("110105"));
        assertTrue(IDValidator.isValidIdcard(converted));

        assertNull(IDValidator.convertIdcarBy15bit(null));
        assertNull(IDValidator.convertIdcarBy15bit("123"));
        assertNull(IDValidator.convertIdcarBy15bit("11010549123100A"));
        assertNull(IDValidator.convertIdcarBy15bit("990105491231002"));
        assertNull(IDValidator.convertIdcarBy15bit("110105491332002"));
        assertNull(IDValidator.convertIdcarBy15bit("110105490230002"));
    }
}
