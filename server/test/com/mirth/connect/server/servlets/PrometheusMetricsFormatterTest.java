/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.server.servlets;

import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

import com.mirth.connect.donkey.model.channel.DeployedState;
import com.mirth.connect.model.ChannelStatistics;
import com.mirth.connect.model.DashboardStatus;

public class PrometheusMetricsFormatterTest {

    @Test
    public void formatsChannelStateAndStatistics() {
        DashboardStatus status = new DashboardStatus();
        status.setChannelId("channel-1");
        status.setName("ADT \"Inbound\"\\Primary");
        status.setState(DeployedState.STARTED);

        ChannelStatistics statistics = new ChannelStatistics();
        statistics.setChannelId("channel-1");
        statistics.setReceived(12);
        statistics.setFiltered(2);
        statistics.setSent(9);
        statistics.setError(1);
        statistics.setQueued(3);

        String metrics = PrometheusMetricsFormatter.format(true, "bridge-1", Arrays.asList(status),
                Arrays.asList(statistics));

        assertTrue(metrics.contains("bridgelink_server_up{instance=\"bridge-1\"} 1"));
        assertTrue(metrics.contains("channelName=\"ADT \\\"Inbound\\\"\\\\Primary\""));
        assertTrue(metrics.contains("state=\"STARTED\"} 1"));
        assertTrue(metrics.contains("bridgelink_messages_received_total{instance=\"bridge-1\",channelId=\"channel-1\""));
        assertTrue(metrics.contains("} 12"));
        assertTrue(metrics.endsWith("\n"));
    }

    @Test
    public void handlesUnavailableCollections() {
        String metrics = PrometheusMetricsFormatter.format(false, null, null, null);
        assertTrue(metrics.contains("bridgelink_server_up{instance=\"\"} 0"));
    }
}
