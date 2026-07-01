/*
 * Copyright (c) Mirth Corporation. All rights reserved.
 * 
 * http://www.mirthcorp.com
 * 
 * The software in this package is published under the terms of the MPL license a copy of which has
 * been included with this distribution in the LICENSE.txt file.
 */

package com.mirth.connect.model.filter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import com.mirth.connect.model.ChannelTag;

public class SearchFilterParser {

    private static final String DEFAULT_FILTER_KEY = "name";
    private static final String NAME_FILTER_KEY = "channel";
    private static final String TAG_FILTER_KEY = "tag";
    private static final String OPERATOR_FILTER_KEY = "operator";
    private static final String OR_OPERATOR = "or";

    public static List<SearchFilter> parse(String filter, Set<ChannelTag> channelTags) {
        List<SearchFilter> searchFilters = new ArrayList<SearchFilter>();

        if (StringUtils.isNotBlank(filter)) {
            Map<String, List<String>> filterMap = new HashMap<String, List<String>>();

            for (String filterEntry : filter.split(",")) {
                String[] filterPair = filterEntry.split(":");

                if (ArrayUtils.isNotEmpty(filterPair) && filterPair.length == 2) {
                    String filterType = filterPair[0].trim().replace("\"", "");
                    String filterName = filterPair[1].trim().replace("\"", "");

                    List<String> list = filterMap.get(filterType);
                    if (list == null) {
                        list = new ArrayList<String>();
                        filterMap.put(filterType, list);
                    }
                    list.add(filterName);
                }
            }

            boolean matchAny = false;
            List<String> operators = filterMap.remove(OPERATOR_FILTER_KEY);
            if (operators != null) {
                for (String operator : operators) {
                    if (StringUtils.equalsIgnoreCase(operator, OR_OPERATOR)) {
                        matchAny = true;
                        break;
                    }
                }
            }

            for (Entry<String, List<String>> entry : filterMap.entrySet()) {
                String filterType = entry.getKey();
                if (StringUtils.equalsIgnoreCase(filterType, NAME_FILTER_KEY)) {
                    addNameFilters(searchFilters, entry.getValue(), false, matchAny);
                } else if (StringUtils.equalsIgnoreCase(filterType, TAG_FILTER_KEY)) {
                    addTagFilters(searchFilters, channelTags, entry.getValue(), matchAny);
                } else if (StringUtils.equalsIgnoreCase(filterType, DEFAULT_FILTER_KEY)) {
                    addNameFilters(searchFilters, entry.getValue(), true, matchAny);
                }
            }

            if (matchAny && searchFilters.size() > 1) {
                List<SearchFilter> alternatives = searchFilters;
                searchFilters = new ArrayList<SearchFilter>();
                searchFilters.add(new OrSearchFilter(alternatives));
            }
        }

        return searchFilters;
    }

    private static void addNameFilters(List<SearchFilter> filters, List<String> values, boolean fuzzy,
            boolean separateValues) {
        if (separateValues) {
            for (String value : values) {
                List<String> singleValue = new ArrayList<String>();
                singleValue.add(value);
                filters.add(new ChannelNameSearchFilter(singleValue, fuzzy));
            }
        } else {
            filters.add(new ChannelNameSearchFilter(values, fuzzy));
        }
    }

    private static void addTagFilters(List<SearchFilter> filters, Set<ChannelTag> channelTags,
            List<String> values, boolean separateValues) {
        if (separateValues) {
            for (String value : values) {
                List<String> singleValue = new ArrayList<String>();
                singleValue.add(value);
                filters.add(new ChannelTagSearchFilter(channelTags, singleValue));
            }
        } else {
            filters.add(new ChannelTagSearchFilter(channelTags, values));
        }
    }
}
