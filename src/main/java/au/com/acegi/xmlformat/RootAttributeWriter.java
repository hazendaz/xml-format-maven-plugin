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
import org.dom4j.Node;
import org.dom4j.io.XMLWriter;

/** Optionally aligns namespace declarations and attributes in the root start tag. */
class RootAttributeWriter extends XMLWriter {

    /** The wrap root attributes. */
    private final boolean wrapRootAttributes;
    /** The continuation indent. */
    private String continuationIndent;
    /** The first attribute. */
    private boolean firstAttribute;
    /** The root start tag needs no separator when it starts the document. */
    private boolean skipRootSeparator;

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
        skipRootSeparator = element.isRootElement() && getOutputFormat().isSuppressDeclaration()
                && lastOutputNodeType == 0;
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
    protected void writePrintln() throws IOException {
        if (skipRootSeparator) {
            skipRootSeparator = false;
        } else {
            super.writePrintln();
        }
    }

    @Override
    protected void writeCDATA(final String text) throws IOException {
        super.writeCDATA(normalizeLineEndings(text));
    }

    @Override
    protected void writeNodeText(final Node node) throws IOException {
        final String text = node.getText();
        lastOutputNodeType = Node.TEXT_NODE;
        writer.write(normalizeLineEndings(isEscapeText() ? escapeElementEntities(text) : text));
    }

    /** XML parsing normalizes source line breaks to LF.
     *
     * @param text the text
     * @return the string
     */
    private String normalizeLineEndings(final String text) {
        return text.replace("\n", getOutputFormat().getLineSeparator());
    }

    @Override
    protected void writeElementContent(final Element element) throws IOException {
        // Pretty printing supplies indentation. Replaying it as untrimmed text adds lines on every pass.
        if (getOutputFormat().isTrimText() || !getOutputFormat().isNewlines()) {
            super.writeElementContent(element);
            return;
        }
        final boolean previous = preserve;
        preserve = isElementSpacePreserved(element);
        try {
            if (preserve || element.elements().isEmpty() || element.content().stream().anyMatch(node ->
                    node.getNodeType() == Node.CDATA_SECTION_NODE
                            || node.getNodeType() == Node.TEXT_NODE && !node.getText().trim().isEmpty())) {
                super.writeElementContent(element);
                return;
            }
            for (final Node node : element.content()) {
                if (node.getNodeType() == Node.TEXT_NODE) {
                    writeBlankLine(node.getText());
                } else {
                    writeNode(node);
                }
            }
        } finally {
            preserve = previous;
        }
    }

    /** Discard existing indentation unless blank lines are requested.
     *
     * @param text the text
     * @throws IOException the io exception
     */
    protected void writeBlankLine(final String text) throws IOException {
        // Only BlankLinesWriter preserves blank lines.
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
