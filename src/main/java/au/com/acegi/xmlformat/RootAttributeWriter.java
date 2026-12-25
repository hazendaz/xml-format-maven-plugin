/*
 * SPDX-License-Identifier: Apache-2.0
 * See LICENSE file for details.
 *
 * Copyright 2025-2026 Hazendaz
 * Copyright 2011-2025 Acegi Technology Pty Limited.
 */
package au.com.acegi.xmlformat;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;

import org.dom4j.Element;
import org.dom4j.io.XMLWriter;

/** Optionally aligns namespace declarations and attributes in the root start tag. */
class RootAttributeWriter extends XMLWriter {

    /** The wrap root attributes. */
    private final boolean wrapRootAttributes;
    /** The continuation indent. */
    private String continuationIndent;
    /** The first attribute. */
    private boolean firstAttribute;

    /**
     * Instantiates a new root attribute writer.
     *
     * @param out the out
     * @param fmt the fmt
     * @throws UnsupportedEncodingException the unsupported encoding exception
     */
    RootAttributeWriter(final OutputStream out, final XmlOutputFormat fmt) throws UnsupportedEncodingException {
        super(out, fmt);
        wrapRootAttributes = fmt.isWrapRootAttributes();
    }

    @Override
    protected void writeElement(final Element element) throws IOException {
        // All root attributes have been emitted by the time we enter a child.
        if (wrapRootAttributes && element.isRootElement()) {
            // dom4j supplies the remaining space before each attribute or namespace.
            continuationIndent = " ".repeat(element.getQualifiedName().length() + 1);
            firstAttribute = true;
        } else {
            continuationIndent = null;
        }
        super.writeElement(element);
    }

    @Override
    protected void writeNamespace(final String prefix, final String uri) throws IOException {
        beforeAttribute();
        super.writeNamespace(prefix, uri);
    }

    @Override
    protected void writeAttribute(final String qualifiedName, final String value) throws IOException {
        beforeAttribute();
        super.writeAttribute(qualifiedName, value);
    }

    /**
     * Before attribute.
     *
     * @throws IOException the io exception
     */
    private void beforeAttribute() throws IOException {
        if (continuationIndent != null) {
            if (!firstAttribute) {
                writer.write(getOutputFormat().getLineSeparator());
                writer.write(continuationIndent);
            }
            firstAttribute = false;
        }
    }
}
