/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.client.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

public class ConnectServiceUtilTest {

    @Test
    public void connectServiceIsDisabledByDefault() {
        assertFalse(ConnectServiceUtil.isConnectServiceEnabled());
    }

    @Test
    public void disabledConnectServiceReturnsWithoutNetworkAccess() throws Exception {
        ConnectServiceUtil.registerUser(null, null, null, null, null);

        assertTrue(ConnectServiceUtil.getNotifications(null, null, null, null, null).isEmpty());
        assertEquals(0, ConnectServiceUtil.getNotificationCount(null, null, null,
                Collections.<Integer> emptySet(), null, null));
        assertFalse(ConnectServiceUtil.sendStatistics(null, null, false, "usage", null, null));
    }
}
