/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.server.servlets;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PrometheusMetricsServletTest {

    @Test
    public void emptyTokenAllowsScraping() {
        PrometheusMetricsServlet servlet = new PrometheusMetricsServlet("", null, null);
        assertTrue(servlet.isAuthorized(null));
    }

    @Test
    public void configuredTokenRequiresMatchingBearerCredential() {
        PrometheusMetricsServlet servlet = new PrometheusMetricsServlet("monitor-secret", null, null);

        assertFalse(servlet.isAuthorized(null));
        assertFalse(servlet.isAuthorized("Basic monitor-secret"));
        assertFalse(servlet.isAuthorized("Bearer wrong-secret"));
        assertTrue(servlet.isAuthorized("Bearer monitor-secret"));
    }
}
