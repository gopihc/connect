/*
 * Copyright (c) 2026 Innovar Healthcare. All rights reserved.
 *
 * This software is licensed under the Mozilla Public License 2.0.
 */

package com.mirth.connect.connectors.doc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DocumentTemplateValidatorTest {

    @Test
    public void acceptsWellFormedHtmlAndFragments() {
        assertTrue(DocumentTemplateValidator.isValid("<html><body><p>ADT</p></body></html>"));
        assertTrue(DocumentTemplateValidator.isValid("<p>${message}</p>"));
    }

    @Test
    public void rejectsMalformedHtml() {
        assertFalse(DocumentTemplateValidator.isValid("<html><body><p>ADT</body></html>"));
        assertFalse(DocumentTemplateValidator.isValid("<div><span>missing close</div>"));
    }

    @Test
    public void rejectsDoctypeDeclarations() {
        assertFalse(DocumentTemplateValidator.isValid("<!DOCTYPE html><html><body/></html>"));
    }
}
