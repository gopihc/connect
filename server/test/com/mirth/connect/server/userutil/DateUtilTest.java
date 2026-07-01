/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.server.userutil;

import static org.junit.Assert.assertEquals;

import java.text.ParseException;

import org.junit.Test;

public class DateUtilTest {

    private static final String HL7_TIMESTAMP_PATTERN = "yyyyMMddHHmmss";
    private static final String INVALID_HL7_TIMESTAMP = "20260528390000";

    @Test
    public void existingGetDateRemainsLenient() throws Exception {
        assertEquals("20260529150000", DateUtil.formatDate(HL7_TIMESTAMP_PATTERN,
                DateUtil.getDate(HL7_TIMESTAMP_PATTERN, INVALID_HL7_TIMESTAMP)));
    }

    @Test(expected = ParseException.class)
    public void strictGetDateRejectsOutOfRangeFields() throws Exception {
        DateUtil.getDate(HL7_TIMESTAMP_PATTERN, INVALID_HL7_TIMESTAMP, false);
    }

    @Test
    public void strictGetDateAcceptsValidTimestamp() throws Exception {
        String timestamp = "20260528235959";
        assertEquals(timestamp, DateUtil.formatDate(HL7_TIMESTAMP_PATTERN,
                DateUtil.getDate(HL7_TIMESTAMP_PATTERN, timestamp, false)));
    }

    @Test(expected = ParseException.class)
    public void strictConvertDateRejectsOutOfRangeFields() throws Exception {
        DateUtil.convertDate(HL7_TIMESTAMP_PATTERN, "yyyy-MM-dd HH:mm:ss",
                INVALID_HL7_TIMESTAMP, false);
    }
}
