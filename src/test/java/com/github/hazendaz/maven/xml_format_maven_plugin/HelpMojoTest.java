/*
 * SPDX-License-Identifier: Apache-2.0
 * See LICENSE file for details.
 *
 * Copyright 2025-2026 Hazendaz
 * Copyright 2011-2025 Acegi Technology Pty Limited.
 */
package com.github.hazendaz.maven.xml_format_maven_plugin;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.maven.plugin.logging.Log;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** Tests coverage of generated {@link HelpMojo}. */
class HelpMojoTest {

    /**
     * Instantiates a new help mojo test.
     */
    HelpMojoTest() {
    }

    /**
     * Execute supports detailed output with invalid sizing.
     */
    @Test
    void executeSupportsDetailedOutputWithInvalidSizing() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "detail", true);
        setField(mojo, "lineLength", 0);
        setField(mojo, "indentSize", 0);

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute supports specific goal output.
     */
    @Test
    void executeSupportsSpecificGoalOutput() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "detail", true);
        setField(mojo, "goal", "check");

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute supports unknown goal without failure.
     */
    @Test
    void executeSupportsUnknownGoalWithoutFailure() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "goal", "unknown-goal");

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute lists all goals with defaults.
     */
    @Test
    void executeListsAllGoalsWithDefaults() {
        assertDoesNotThrow(new HelpMojo()::execute);
    }

    /**
     * Execute supports each known goal.
     */
    @Test
    void executeSupportsEachKnownGoal() {
        for (final String goal : new String[] { "xml-format", "xml-check", "help" }) {
            final HelpMojo mojo = new HelpMojo();
            setField(mojo, "goal", goal);
            assertDoesNotThrow(mojo::execute);
        }
    }

    /**
     * Execute supports empty goal.
     */
    @Test
    void executeSupportsEmptyGoal() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "goal", "");

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute supports detail for all goals.
     */
    @Test
    void executeSupportsDetailForAllGoals() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "detail", true);

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute supports detail for specific goal.
     */
    @Test
    void executeSupportsDetailForSpecificGoal() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "detail", true);
        setField(mojo, "goal", "xml-format");

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute uses default line length when non positive.
     */
    @Test
    void executeUsesDefaultLineLengthWhenNonPositive() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "lineLength", -1);

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute uses default indent size when non positive.
     */
    @Test
    void executeUsesDefaultIndentSizeWhenNonPositive() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "indentSize", -1);

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Execute wraps long lines and uses configured indent.
     */
    @Test
    void executeWrapsLongLinesAndUsesConfiguredIndent() {
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "lineLength", 40);
        setField(mojo, "indentSize", 4);
        setField(mojo, "detail", true);

        assertDoesNotThrow(mojo::execute);
    }

    /**
     * Expression property extraction handles valid and invalid expressions.
     *
     * @throws Exception the exception
     */
    @Test
    void expressionPropertyExtractionHandlesValidAndInvalidExpressions() throws Exception {
        assertEquals("property", invokeStatic("getPropertyFromExpression", "${property}"));
        assertNull(invokeStatic("getPropertyFromExpression", (Object) null));
        assertNull(invokeStatic("getPropertyFromExpression", "plain text"));
        assertNull(invokeStatic("getPropertyFromExpression", "${unterminated"));
        assertNull(invokeStatic("getPropertyFromExpression", "${outer${inner}}"));
    }

    /**
     * Non empty check handles null empty and populated values.
     *
     * @throws Exception the exception
     */
    @Test
    void nonEmptyCheckHandlesNullEmptyAndPopulatedValues() throws Exception {
        assertFalse((Boolean) invokeStatic("isNotEmpty", (Object) null));
        assertFalse((Boolean) invokeStatic("isNotEmpty", ""));
        assertTrue((Boolean) invokeStatic("isNotEmpty", "value"));
    }

    /**
     * Single child lookup handles missing and duplicate nodes.
     *
     * @throws Exception the exception
     */
    @Test
    void singleChildLookupHandlesMissingAndDuplicateNodes() throws Exception {
        final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        final Method method = HelpMojo.class.getDeclaredMethod("getSingleChild", org.w3c.dom.Node.class, String.class);
        method.setAccessible(true);

        final InvocationTargetException missing = org.junit.jupiter.api.Assertions.assertThrows(
                InvocationTargetException.class, () -> method.invoke(null, document, "plugin"));
        assertTrue(missing.getCause() instanceof org.apache.maven.plugin.MojoExecutionException);

        final org.w3c.dom.Element root = document.createElement("root");
        document.appendChild(root);
        root.appendChild(document.createElement("plugin"));
        root.appendChild(document.createElement("plugin"));
        final InvocationTargetException duplicate = org.junit.jupiter.api.Assertions.assertThrows(
                InvocationTargetException.class, () -> method.invoke(null, root, "plugin"));
        assertTrue(duplicate.getCause() instanceof org.apache.maven.plugin.MojoExecutionException);
    }

    /**
     * Single optional child lookup handles duplicate nodes.
     *
     * @throws Exception the exception
     */
    @Test
    void singleOptionalChildLookupHandlesDuplicateNodes() throws Exception {
        final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        final org.w3c.dom.Element root = document.createElement("root");
        document.appendChild(root);
        root.appendChild(document.createElement("configuration"));
        root.appendChild(document.createElement("configuration"));
        final Method method = HelpMojo.class.getDeclaredMethod("findSingleChild", org.w3c.dom.Node.class, String.class);
        method.setAccessible(true);

        final InvocationTargetException duplicate = org.junit.jupiter.api.Assertions.assertThrows(
                InvocationTargetException.class, () -> method.invoke(null, root, "configuration"));
        assertTrue(duplicate.getCause() instanceof org.apache.maven.plugin.MojoExecutionException);
    }

    /**
     * Goal writer renders deprecated goal and detailed parameter metadata.
     *
     * @throws Exception the exception
     */
    @Test
    void goalWriterRendersDeprecatedGoalAndDetailedParameterMetadata() throws Exception {
        final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        final Element mojoElement = document.createElement("mojo");
        document.appendChild(mojoElement);
        append(document, mojoElement, "goal", "sample");
        append(document, mojoElement, "description", "A detailed goal description.");
        append(document, mojoElement, "deprecated", "Use the replacement goal.");
        final Element configuration = document.createElement("configuration");
        mojoElement.appendChild(configuration);
        final Element setting = append(document, configuration, "setting", "${sample.setting}");
        setting.setAttribute("default-value", "default");
        final Element parameters = document.createElement("parameters");
        mojoElement.appendChild(parameters);
        final Element parameter = document.createElement("parameter");
        parameters.appendChild(parameter);
        append(document, parameter, "name", "setting");
        append(document, parameter, "description", "A configurable setting.");
        append(document, parameter, "deprecated", "Use another setting.");
        append(document, parameter, "required", "true");
        final Element optionalParameter = document.createElement("parameter");
        parameters.appendChild(optionalParameter);
        append(document, optionalParameter, "name", "unconfigured");
        append(document, optionalParameter, "description", "");
        append(document, optionalParameter, "required", "false");

        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "detail", true);
        setField(mojo, "indentSize", 2);
        setField(mojo, "lineLength", 80);
        setField(mojo, "goal", "sample");
        final StringBuilder output = new StringBuilder();
        invokeGoalWriter(mojo, output, mojoElement);

        assertTrue(output.toString().contains("Deprecated. Use the replacement goal."), output.toString());
        assertTrue(output.toString().contains("setting (Default: default)"));
        assertTrue(output.toString().contains("User property: sample.setting"));
        assertTrue(output.toString().contains("Required: Yes"));
    }

    /**
     * Goal writer skips non matching goal and allows missing description.
     *
     * @throws Exception the exception
     */
    @Test
    void goalWriterSkipsNonMatchingGoalAndAllowsMissingDescription() throws Exception {
        final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        final Element mojoElement = document.createElement("mojo");
        document.appendChild(mojoElement);
        append(document, mojoElement, "goal", "sample");
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "goal", "other");
        final StringBuilder output = new StringBuilder();

        invokeGoalWriter(mojo, output, mojoElement);

        assertEquals(0, output.length());
    }

    /**
     * Goal writer handles empty deprecation and missing description.
     *
     * @throws Exception the exception
     */
    @Test
    void goalWriterHandlesEmptyDeprecationAndMissingDescription() throws Exception {
        final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        final Element mojoElement = document.createElement("mojo");
        document.appendChild(mojoElement);
        append(document, mojoElement, "goal", "sample");
        append(document, mojoElement, "deprecated", "");
        mojoElement.appendChild(document.createElement("parameters"));
        final HelpMojo mojo = new HelpMojo();
        setField(mojo, "detail", true);
        setField(mojo, "indentSize", 2);
        setField(mojo, "lineLength", 80);
        final StringBuilder output = new StringBuilder();

        invokeGoalWriter(mojo, output, mojoElement);

        assertTrue(output.toString().contains("plugin:sample"));
        assertFalse(output.toString().contains("Deprecated."));
    }

    /**
     * Execute does not log when info is disabled.
     *
     * @throws Exception the exception
     */
    @Test
    void executeDoesNotLogWhenInfoIsDisabled() throws Exception {
        final HelpMojo mojo = new HelpMojo();
        final Log log = mock(Log.class);
        when(log.isInfoEnabled()).thenReturn(false);
        mojo.setLog(log);

        mojo.execute();

        verify(log, never()).info(anyString());
    }

    /**
     * Indentation level finds tabs after leading spaces.
     *
     * @throws Exception the exception
     */
    @Test
    void indentationLevelFindsTabsAfterLeadingSpaces() throws Exception {
        final Method method = HelpMojo.class.getDeclaredMethod("getIndentLevel", String.class);
        method.setAccessible(true);
        assertEquals(2, method.invoke(null, "\t  \tvalue"));
    }

    /**
     * Append.
     *
     * @param document the document
     * @param parent the parent
     * @param name the name
     * @param value the value
     * @return the element
     */
    private static Element append(final Document document, final Element parent, final String name, final String value) {
        final Element child = document.createElement(name);
        child.setTextContent(value);
        parent.appendChild(child);
        return child;
    }

    /**
     * Invoke goal writer.
     *
     * @param mojo the mojo
     * @param output the output
     * @param goal the goal
     * @throws Exception the exception
     */
    private static void invokeGoalWriter(final HelpMojo mojo, final StringBuilder output, final Element goal)
            throws Exception {
        final Method method = HelpMojo.class.getDeclaredMethod("writeGoal", StringBuilder.class, String.class,
                Element.class);
        method.setAccessible(true);
        method.invoke(mojo, output, "plugin", goal);
    }

    /**
     * Invoke static.
     *
     * @param name the name
     * @param argument the argument
     * @return the object
     * @throws Exception the exception
     */
    private static Object invokeStatic(final String name, final Object argument) throws Exception {
        final Method method = HelpMojo.class.getDeclaredMethod(name, String.class);
        method.setAccessible(true);
        return method.invoke(null, argument);
    }

    /**
     * Set field.
     *
     * @param mojo the mojo
     * @param fieldName the field name
     * @param value the value
     */
    private static void setField(final HelpMojo mojo, final String fieldName, final Object value) {
        try {
            final Field field = HelpMojo.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(mojo, value);
        } catch (final ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
