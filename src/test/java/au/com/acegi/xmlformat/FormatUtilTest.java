/*
 * SPDX-License-Identifier: Apache-2.0
 * See LICENSE file for details.
 *
 * Copyright 2025-2026 Hazendaz
 * Copyright 2011-2025 Acegi Technology Pty Limited.
 */
package au.com.acegi.xmlformat;

import static java.nio.charset.StandardCharsets.UTF_8;

import static au.com.acegi.xmlformat.FormatUtil.format;
import static au.com.acegi.xmlformat.FormatUtil.formatInPlace;
import static au.com.acegi.xmlformat.FormatUtil.needsFormatting;
import static au.com.acegi.xmlformat.TestUtil.getResource;
import static au.com.acegi.xmlformat.TestUtil.streamToString;
import static au.com.acegi.xmlformat.TestUtil.stringToFile;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

import org.dom4j.DocumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests {@link FormatUtil}. */
public class FormatUtilTest {

    /** The formatted xml. */
    private static final String FORMATTED_XML = "<xml><hello/></xml>";
    /** The unformatted xml. */
    private static final String UNFORMATTED_XML = "<xml>   <hello/> </xml>";

    /** The tmp. */
    @TempDir
    private File tmp;

    /**
     * Instantiates a new format util test.
     */
    public FormatUtilTest() {
    }

    /** Keep significant whitespace and escape text when normalizing line endings.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void preservesSignificantWhitespace() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setSuppressDeclaration(true);
        fmt.setPadText(false);
        fmt.setLineSeparator("\r\n");
        final String xml = "<root xml:space=\"preserve\">  A &amp; B\n  C  </root>";
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        format(new ByteArrayInputStream(xml.getBytes(UTF_8)), out, fmt);
        assertThat(out.toString(UTF_8), is(xml.replace("\n", "\r\n") + "\r\n"));
    }

    /** Verify issue 37 with both writers and a second formatting pass.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void preservesMultilineContentAndLineEndings() throws DocumentException, IOException {
        final String list = "\n    A.java,\n    B.java,\n    C.java,\n  ";
        final String start = "<project>\n  <version>1</version>\n";
        final String cdata = "  <a><![CDATA[" + list + "]]></a>\n  <b>";
        final String end = "</b>\n</project>\n";
        final String input = start + "\n\n" + cdata + list + end;
        for (final boolean keep : new boolean[] { false, true }) {
            for (final boolean trim : new boolean[] { false, true }) {
                for (final String separator : new String[] { "\n", "\r\n", "\r" }) {
                    final XmlOutputFormat fmt = new XmlOutputFormat();
                    fmt.setKeepBlankLines(keep);
                    fmt.setTrimText(trim);
                    fmt.setPadText(false);
                    fmt.setSuppressDeclaration(true);
                    fmt.setLineSeparator(separator);
                    final String expected = start + (keep ? "\n" : "") + cdata
                            + (trim ? "A.java, B.java, C.java," : list) + end;
                    String xml = input;
                    for (int pass = 0; pass < 2; pass++) {
                        final ByteArrayOutputStream out = new ByteArrayOutputStream();
                        format(new ByteArrayInputStream(xml.getBytes(UTF_8)), out, fmt);
                        xml = out.toString(UTF_8);
                        assertThat(xml, is(expected.replace("\n", separator)));
                    }
                }
            }
        }
    }

    /**
     * Formatted will not change.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void formattedWillNotChange() throws DocumentException, IOException {
        inPlaceChange(FORMATTED_XML, false);
    }

    /**
     * Test1.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test1() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndentSize(4);
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        testInOut(1, fmt);
    }

    /**
     * Test1 keep blank lines.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test1KeepBlankLines() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndentSize(4);
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        fmt.setKeepBlankLines(true);
        testInOut(1, fmt);
    }

    /**
     * Test2.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test2() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndentSize(2);
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        testInOut(2, fmt);
    }

    /**
     * Test2 keep blank lines.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test2KeepBlankLines() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndentSize(2);
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        fmt.setKeepBlankLines(true);
        testInOut(2, fmt);
    }

    /**
     * Test3.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test3() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndentSize(2);
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        testInOut(3, fmt);
    }

    /**
     * Test4.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test4() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndent("\t");
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        testInOut(4, fmt);
    }

    /**
     * Test4 keep blank lines.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test4KeepBlankLines() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndent("\t");
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        fmt.setKeepBlankLines(true);
        testInOut(4, fmt);
    }

    /**
     * Test5.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test5() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndent("    ");
        fmt.setNewLineAfterDeclaration(false);
        fmt.setPadText(false);
        fmt.setTrimText(true);
        testInOut(5, fmt);
    }

    /**
     * New lines between the XML declaration and the root elements are ignored at the parse level it seems, they don't
     * reach the XMLWriter. Not ideal, but believe we can leave with this exception
     
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test5KeepBlankLines() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndent("    ");
        // Set to true to keep the new line given keep blank lines will not
        fmt.setNewLineAfterDeclaration(true);
        fmt.setPadText(false);
        fmt.setTrimText(true);
        fmt.setKeepBlankLines(true);
        testInOut(5, fmt);
    }

    /**
     * New lines between the XML declaration and the root elements are ignored at the parse level it seems, they don't
     * reach the XMLWriter. Not ideal, but believe we can leave with this exception
     
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void test6() throws DocumentException, IOException {
        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setIndent("    ");
        // Set to true to keep the new line given keep blank lines will not
        fmt.setNewLineAfterDeclaration(true);
        fmt.setPadText(false);
        fmt.setTrimText(true);
        fmt.setKeepBlankLines(true);
        testInOut(6, fmt);
    }

    /**
     * Test invalid.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void testInvalid() throws DocumentException, IOException {
        assertThrows(DocumentException.class, () -> {
            try (InputStream in = getResource("/invalid.xml")) {
                final ByteArrayOutputStream out = new ByteArrayOutputStream();
                format(in, out, new XmlOutputFormat());
            }
        });
    }

    /**
     * Test with external doctype does not resolve network entity.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void testWithExternalDoctypeDoesNotResolveNetworkEntity() throws DocumentException, IOException {
        final String withExternalDtd = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<!DOCTYPE root SYSTEM \"https://example.invalid/non-existent.dtd\">\n" + "<root><child/></root>";
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        format(new java.io.ByteArrayInputStream(withExternalDtd.getBytes(UTF_8)), out, new XmlOutputFormat());

        final String formatted = out.toString(UTF_8);
        assertThat(formatted, containsString("<root>"));
        assertThat(formatted, containsString("<child/>"));
    }

    /**
     * Test external entity is resolved as empty content.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void testExternalEntityIsResolvedAsEmptyContent() throws DocumentException, IOException {
        final String xml = "<!DOCTYPE root [<!ENTITY external SYSTEM 'https://example.invalid/entity.txt'>]>"
                + "<root>&external;</root>";
        final ByteArrayOutputStream out = new ByteArrayOutputStream();

        format(new java.io.ByteArrayInputStream(xml.getBytes(UTF_8)), out, new XmlOutputFormat());

        assertThat(out.toString(UTF_8), containsString("<root/>"));
    }

    /**
     * Unformatted will change.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void unformattedWillChange() throws DocumentException, IOException {
        inPlaceChange(UNFORMATTED_XML, true);
    }

    /**
     * Needs formatting returns false for empty file.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void needsFormattingReturnsFalseForEmptyFile() throws DocumentException, IOException {
        final File file = Files.createTempFile(tmp.toPath(), "junit", null).toFile();
        // empty file: length == 0
        assertThat(needsFormatting(file, new XmlOutputFormat()), is(false));
    }

    /**
     * Needs formatting returns false for formatted file.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void needsFormattingReturnsFalseForFormattedFile() throws DocumentException, IOException {
        final File file = Files.createTempFile(tmp.toPath(), "junit", null).toFile();
        stringToFile(FORMATTED_XML, file);

        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setSuppressDeclaration(true);
        fmt.setIndent("");
        fmt.setNewlines(false);

        assertThat(needsFormatting(file, fmt), is(false));
    }

    /**
     * Needs formatting returns true for unformatted file.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void needsFormattingReturnsTrueForUnformattedFile() throws DocumentException, IOException {
        final File file = Files.createTempFile(tmp.toPath(), "junit", null).toFile();
        stringToFile(UNFORMATTED_XML, file);

        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setSuppressDeclaration(true);
        fmt.setIndent("");
        fmt.setNewlines(false);

        assertThat(needsFormatting(file, fmt), is(true));
    }

    /**
     * Format in place returns false for empty file.
     *
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    @Test
    void formatInPlaceReturnsFalseForEmptyFile() throws DocumentException, IOException {
        final File file = Files.createTempFile(tmp.toPath(), "junit", null).toFile();
        assertThat(formatInPlace(file, new XmlOutputFormat()), is(false));
    }

    /**
     * In place change.
     *
     * @param txt the txt
     * @param shouldChange the should change
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    private void inPlaceChange(final String txt, final boolean shouldChange) throws DocumentException, IOException {
        final File file = Files.createTempFile(tmp.toPath(), "junit", null).toFile();
        stringToFile(txt, file);

        final XmlOutputFormat fmt = new XmlOutputFormat();
        fmt.setSuppressDeclaration(true);
        fmt.setIndent("");
        fmt.setNewlines(false);

        final boolean written = formatInPlace(file, fmt);
        assertThat(written, is(shouldChange));
    }

    /**
     * Test in out.
     *
     * @param id the id
     * @param fmt the fmt
     * @throws DocumentException the document exception
     * @throws IOException the io exception
     */
    private void testInOut(final int id, final XmlOutputFormat fmt) throws DocumentException, IOException {
        try (InputStream in = getResource("/test" + id + "-in.xml")) {
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            format(in, out, fmt);

            final String received = new String(out.toByteArray(), UTF_8);
            final String expected = streamToString(getResource(getOutputFileName(id, fmt)));
            assertThat(received, is(expected));
        }
    }

    /**
     * Get output file name.
     *
     * @param id the id
     * @param fmt the fmt
     * @return the string
     */
    private String getOutputFileName(final int id, final XmlOutputFormat fmt) {
        if (fmt.isKeepBlankLines()) {
            return "/test" + id + "-out-kbl.xml";
        }
        return "/test" + id + "-out.xml";
    }
}
