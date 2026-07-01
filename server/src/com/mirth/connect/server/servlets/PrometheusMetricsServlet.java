/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.server.servlets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mirth.connect.server.controllers.ConfigurationController;
import com.mirth.connect.server.controllers.ControllerFactory;
import com.mirth.connect.server.controllers.EngineController;

public class PrometheusMetricsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String CONTENT_TYPE = "text/plain; version=0.0.4; charset=utf-8";

    private final String bearerToken;
    private final EngineController engineController;
    private final ConfigurationController configurationController;

    public PrometheusMetricsServlet(String bearerToken) {
        this(bearerToken, ControllerFactory.getFactory().createEngineController(),
                ControllerFactory.getFactory().createConfigurationController());
    }

    PrometheusMetricsServlet(String bearerToken, EngineController engineController,
            ConfigurationController configurationController) {
        this.bearerToken = bearerToken == null ? "" : bearerToken.trim();
        this.engineController = engineController;
        this.configurationController = configurationController;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!isAuthorized(request.getHeader("Authorization"))) {
            response.setHeader("WWW-Authenticate", "Bearer");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            String metrics = PrometheusMetricsFormatter.format(engineController.isRunning(),
                    configurationController.getServerId(), engineController.getChannelStatusList(null, true),
                    engineController.getChannelStatisticsList(null, true));
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(CONTENT_TYPE);
            response.setHeader("Cache-Control", "no-store");
            response.getWriter().write(metrics);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "BridgeLink metrics are temporarily unavailable");
        }
    }

    boolean isAuthorized(String authorizationHeader) {
        if (bearerToken.isEmpty()) {
            return true;
        }
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return false;
        }
        byte[] expected = bearerToken.getBytes(StandardCharsets.UTF_8);
        byte[] supplied = authorizationHeader.substring("Bearer ".length()).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, supplied);
    }
}
