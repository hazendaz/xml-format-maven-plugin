/*
 * SPDX-License-Identifier: Apache-2.0
 * See LICENSE file for details.
 *
 * Copyright 2025-2026 Hazendaz
 * Copyright 2011-2025 Acegi Technology Pty Limited.
 */
package au.com.acegi.xmlformat;

import static java.nio.charset.StandardCharsets.UTF_8;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

import org.junit.jupiter.api.Test;

/** Tests text handling in {@link BlankLinesWriter}. */
class BlankLinesWriterTest {

    /**
     * Instantiates a new blank lines writer test.
     */
    BlankLinesWriterTest() {
    }

    /**
     * Empty and null text are ignored.
     *
     * @throws Exception the exception
     */
    @Test
    void emptyAndNullTextAreIgnored() throws Exception {
        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        final ExposedWriter writer = new ExposedWriter(output, new XmlOutputFormat());

        writer.writeText(null);
        writer.writeText("");
        writer.flush();

        assertThat(output.toString(UTF_8), is(""));
    }

    /**
     * Untrimmed text is written verbatim.
     *
     * @throws Exception the exception
     */
    @Test
    void untrimmedTextIsWrittenVerbatim() throws Exception {
        final XmlOutputFormat format = new XmlOutputFormat();
        format.setTrimText(false);
        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        final ExposedWriter writer = new ExposedWriter(output, format);

        writer.writeText("  alpha\n\n  beta  ");
        writer.flush();

        assertThat(output.toString(UTF_8), is("  alpha\n\n  beta  "));
    }

    /**
     * Trimmed text keeps the last newline token.
     *
     * @throws Exception the exception
     */
    @Test
    void trimmedTextKeepsTheLastNewlineToken() throws Exception {
        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        final ExposedWriter writer = new ExposedWriter(output, new XmlOutputFormat());

        writer.writeText("alpha\n\n");
        writer.flush();

        assertThat(output.toString(UTF_8), is("alpha\n"));
    }

    /**
     * Text can be written without entity escaping.
     *
     * @throws Exception the exception
     */
    @Test
    void textCanBeWrittenWithoutEntityEscaping() throws Exception {
        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        final ExposedWriter writer = new ExposedWriter(output, new XmlOutputFormat());
        writer.setEscapeText(false);

        writer.writeText("<literal>  text  </literal>");
        writer.flush();

        assertThat(output.toString(UTF_8), is("<literal> text </literal>"));
    }

    /**
     * One trailing newline is not expanded to a blank line.
     *
     * @throws Exception the exception
     */
    @Test
    void oneTrailingNewlineIsNotExpandedToABlankLine() throws Exception {
        final ByteArrayOutputStream output = new ByteArrayOutputStream();
        final ExposedWriter writer = new ExposedWriter(output, new XmlOutputFormat());

        writer.writeText("alpha\n");
        writer.flush();

        assertThat(output.toString(UTF_8), is("alpha"));
    }

    /**
     * The Class ExposedWriter.
     */
    private static final class ExposedWriter extends BlankLinesWriter {

        /**
         * Instantiates a new exposed writer.
         *
         * @param output the output
         * @param format the format
         * @throws UnsupportedEncodingException the unsupported encoding exception
         */
        private ExposedWriter(final ByteArrayOutputStream output, final XmlOutputFormat format)
                throws UnsupportedEncodingException {
            super(output, format);
        }

        /**
         * Write text.
         *
         * @param text the text
         * @throws IOException the io exception
         */
        private void writeText(final String text) throws IOException {
            writeString(text);
        }
    }
}
