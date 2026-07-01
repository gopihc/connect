/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.server.servlets;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mirth.connect.model.ChannelStatistics;
import com.mirth.connect.model.DashboardStatus;

final class PrometheusMetricsFormatter {

    private PrometheusMetricsFormatter() {}

    static String format(boolean engineRunning, String instance, List<DashboardStatus> statuses,
            List<ChannelStatistics> statistics) {
        List<DashboardStatus> safeStatuses = statuses == null ? Collections.<DashboardStatus> emptyList() : statuses;
        List<ChannelStatistics> safeStatistics = statistics == null ? Collections.<ChannelStatistics> emptyList() : statistics;
        Map<String, String> channelNames = new HashMap<String, String>();
        StringBuilder output = new StringBuilder(2048);
        String instanceLabel = escapeLabel(instance);

        output.append("# HELP bridgelink_server_up Whether the BridgeLink engine is running.\n");
        output.append("# TYPE bridgelink_server_up gauge\n");
        output.append("bridgelink_server_up{instance=\"").append(instanceLabel).append("\"} ")
                .append(engineRunning ? 1 : 0).append('\n');

        output.append("# HELP bridgelink_channel_state Current channel deployment state.\n");
        output.append("# TYPE bridgelink_channel_state gauge\n");
        for (DashboardStatus status : safeStatuses) {
            if (status == null || status.getChannelId() == null) {
                continue;
            }
            String channelName = status.getName() == null ? "" : status.getName();
            channelNames.put(status.getChannelId(), channelName);
            output.append("bridgelink_channel_state");
            appendChannelLabels(output, instanceLabel, status.getChannelId(), channelName);
            output.setLength(output.length() - 1);
            output.append(",state=\"").append(escapeLabel(status.getState() == null ? "UNKNOWN" : status.getState().name()))
                    .append("\"} 1\n");
        }

        appendMessageCountHeader(output, "received", "Messages received by the channel.");
        appendMessageCountHeader(output, "filtered", "Messages filtered by the channel.");
        appendMessageCountHeader(output, "sent", "Messages sent by the channel.");
        appendMessageCountHeader(output, "error", "Message errors recorded by the channel.");
        output.append("# HELP bridgelink_messages_queued Messages currently queued by the channel.\n");
        output.append("# TYPE bridgelink_messages_queued gauge\n");

        for (ChannelStatistics channelStatistics : safeStatistics) {
            if (channelStatistics == null || channelStatistics.getChannelId() == null) {
                continue;
            }
            String channelId = channelStatistics.getChannelId();
            String channelName = channelNames.containsKey(channelId) ? channelNames.get(channelId) : "";
            appendChannelMetric(output, "bridgelink_messages_received_total", instanceLabel, channelId,
                    channelName, channelStatistics.getReceived());
            appendChannelMetric(output, "bridgelink_messages_filtered_total", instanceLabel, channelId,
                    channelName, channelStatistics.getFiltered());
            appendChannelMetric(output, "bridgelink_messages_sent_total", instanceLabel, channelId,
                    channelName, channelStatistics.getSent());
            appendChannelMetric(output, "bridgelink_messages_error_total", instanceLabel, channelId,
                    channelName, channelStatistics.getError());
            appendChannelMetric(output, "bridgelink_messages_queued", instanceLabel, channelId,
                    channelName, channelStatistics.getQueued());
        }

        return output.toString();
    }

    private static void appendMessageCountHeader(StringBuilder output, String status, String help) {
        output.append("# HELP bridgelink_messages_").append(status).append("_total ").append(help).append('\n');
        // Channel statistics can be cleared administratively, so expose the current totals as gauges.
        output.append("# TYPE bridgelink_messages_").append(status).append("_total gauge\n");
    }

    private static void appendChannelMetric(StringBuilder output, String metric, String instance,
            String channelId, String channelName, long value) {
        output.append(metric);
        appendChannelLabels(output, instance, channelId, channelName);
        output.append(' ').append(value).append('\n');
    }

    private static void appendChannelLabels(StringBuilder output, String instance, String channelId,
            String channelName) {
        output.append("{instance=\"").append(instance).append("\",channelId=\"")
                .append(escapeLabel(channelId)).append("\",channelName=\"")
                .append(escapeLabel(channelName)).append("\"}");
    }

    static String escapeLabel(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\n", "\\n").replace("\"", "\\\"");
    }
}
