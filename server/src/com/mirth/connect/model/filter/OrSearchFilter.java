/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.model.filter;

import java.util.ArrayList;
import java.util.List;

import com.mirth.connect.model.Channel;
import com.mirth.connect.model.ChannelStatus;
import com.mirth.connect.model.DashboardStatus;

public class OrSearchFilter extends SearchFilter {

    private final List<SearchFilter> filters;

    public OrSearchFilter(List<SearchFilter> filters) {
        this.filters = new ArrayList<SearchFilter>(filters);
    }

    @Override
    public List<String> getValues() {
        List<String> values = new ArrayList<String>();
        for (SearchFilter filter : filters) {
            values.addAll(filter.getValues());
        }
        return values;
    }

    @Override
    public boolean acceptChannelId(String channelId) {
        for (SearchFilter filter : filters) if (filter.acceptChannelId(channelId)) return true;
        return false;
    }

    @Override
    public boolean acceptChannelName(String channelName) {
        for (SearchFilter filter : filters) if (filter.acceptChannelName(channelName)) return true;
        return false;
    }

    @Override
    public boolean acceptChannel(Channel channel) {
        for (SearchFilter filter : filters) if (filter.acceptChannel(channel)) return true;
        return false;
    }

    @Override
    public boolean acceptDashboardStatus(DashboardStatus status) {
        for (SearchFilter filter : filters) if (filter.acceptDashboardStatus(status)) return true;
        return false;
    }

    @Override
    public boolean acceptChannelStatus(ChannelStatus status) {
        for (SearchFilter filter : filters) if (filter.acceptChannelStatus(status)) return true;
        return false;
    }

    @Override
    public String toDisplayString() {
        StringBuilder display = new StringBuilder();
        for (SearchFilter filter : filters) {
            if (display.length() > 0) display.append(" OR ");
            display.append(filter.toDisplayString());
        }
        return display.toString();
    }
}
