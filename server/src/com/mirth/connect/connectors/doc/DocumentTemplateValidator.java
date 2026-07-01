/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.connectors.doc;

import java.io.Reader;
import java.io.StringReader;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public final class DocumentTemplateValidator {

    private DocumentTemplateValidator() {}

    public static boolean isValid(String template) {
        try {
            parse(new StringReader(wrapTemplate(template)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static org.w3c.dom.Document parse(Reader reader) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler() {
            @Override
            public void error(SAXParseException exception) throws SAXException {
                throw exception;
            }

            @Override
            public void fatalError(SAXParseException exception) throws SAXException {
                throw exception;
            }
        });
        return builder.parse(new InputSource(reader));
    }

    public static String wrapTemplate(String template) {
        if (template == null || template.lastIndexOf("<html") >= 0) {
            return template;
        }
        if (template.lastIndexOf("<body") >= 0) {
            return "<html>" + template + "</html>";
        }
        return "<html><body>" + template + "</body></html>";
    }
}
