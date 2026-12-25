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

import org.apache.commons.lang3.StringUtils;

/**
 * Preserves at most one blank line between subsequent tags.
 */
class BlankLinesWriter extends RootAttributeWriter {

    /**
     * Instantiates a new blank lines writer.
     *
     * @param out the out
     * @param fmt the fmt
     * @throws UnsupportedEncodingException the unsupported encoding exception
     */
    BlankLinesWriter(final OutputStream out, final XmlOutputFormat fmt) throws UnsupportedEncodingException {
        super(out, fmt);
    }

    @Override
    protected void writeString(final String text) throws IOException {
        if (text == null || text.isEmpty()) {
            return;
        }

        // Let dom4j trim and escape the complete text so no multiline tokens are lost.
        super.writeString(text);
        if (getOutputFormat().isTrimText()) {
            writeBlankLine(text);
        }
    }

    @Override
    protected void writeBlankLine(final String text) throws IOException {
        if (StringUtils.countMatches(text.substring(text.stripTrailing().length()), '\n') > 1) {
            writer.write(getOutputFormat().getLineSeparator());
        }
    }
}
