/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.model.filter;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.junit.Test;

import com.mirth.connect.model.ChannelTag;
import com.mirth.connect.model.DashboardStatus;

public class SearchFilterParserTest {

    @Test
    public void defaultOperatorRequiresAllTerms() {
        List<DashboardStatus> statuses = statuses("MDM Inbound", "ORU Inbound", "MDM ORU Bridge");
        apply("name:MDM,name:ORU", new HashSet<ChannelTag>(), statuses);
        assertEquals(Arrays.asList("MDM ORU Bridge"), names(statuses));
    }

    @Test
    public void orOperatorMatchesAnyNameTerm() {
        List<DashboardStatus> statuses = statuses("MDM Inbound", "ORU Inbound", "ADT Inbound");
        apply("operator:or,name:MDM,name:ORU", new HashSet<ChannelTag>(), statuses);
        assertEquals(Arrays.asList("MDM Inbound", "ORU Inbound"), names(statuses));
    }

    @Test
    public void orOperatorMatchesAcrossNameAndTagFilters() {
        List<DashboardStatus> statuses = statuses("ADT Inbound", "Lab Results", "Billing");
        ChannelTag tag = new ChannelTag("clinical");
        tag.setChannelIds(new HashSet<String>(Arrays.asList("channel-2")));
        apply("operator:or,name:ADT,tag:clinical", new HashSet<ChannelTag>(Arrays.asList(tag)), statuses);
        assertEquals(Arrays.asList("ADT Inbound", "Lab Results"), names(statuses));
    }

    private static void apply(String expression, HashSet<ChannelTag> tags, List<DashboardStatus> statuses) {
        for (SearchFilter filter : SearchFilterParser.parse(expression, tags)) filter.filterDashboardStatuses(statuses);
    }

    private static List<DashboardStatus> statuses(String... names) {
        List<DashboardStatus> statuses = new ArrayList<DashboardStatus>();
        for (int i = 0; i < names.length; i++) {
            DashboardStatus status = new DashboardStatus();
            status.setChannelId("channel-" + (i + 1));
            status.setName(names[i]);
            statuses.add(status);
        }
        return statuses;
    }

    private static List<String> names(List<DashboardStatus> statuses) {
        List<String> names = new ArrayList<String>();
        for (DashboardStatus status : statuses) names.add(status.getName());
        return names;
    }
}
