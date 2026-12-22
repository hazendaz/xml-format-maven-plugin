/*
 * SPDX-License-Identifier: Apache-2.0
 * See LICENSE file for details.
 *
 * Copyright 2025-2026 Hazendaz
 * Copyright 2011-2025 Acegi Technology Pty Limited.
 */
package au.com.acegi.xmlformat;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoExtension;
import org.apache.maven.api.plugin.testing.MojoParameter;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.plugin.MojoExecutionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests Mojo setup and parameter injection through the JUnit Jupiter plugin testing harness. */
@MojoTest
class MavenPluginHarnessTest {

    /** The temp. */
    @TempDir
    private Path temp;

    /**
     * Instantiates a new maven plugin harness test.
     */
    MavenPluginHarnessTest() {
    }

    /**
     * Xml format goal uses harness configuration to format project files.
     *
     * @param mojo the mojo
     * @throws Exception the exception
     */
    @Test
    @InjectMojo(goal = "xml-format")
    @MojoParameter(name = "includes", value = "**/*.xml")
    void xmlFormatGoalUsesHarnessConfigurationToFormatProjectFiles(final XmlFormatPlugin mojo) throws Exception {
        final Path project = prepareProject("format", "<root><child/></root>");
        configureProjectDirectories(mojo, project);

        assertDoesNotThrow(mojo::execute);
        assertThat(Files.readString(project.resolve("sample.xml")), containsString("\n"));
    }

    /**
     * Xml check goal fails for unformatted project files.
     *
     * @param mojo the mojo
     * @throws Exception the exception
     */
    @Test
    @InjectMojo(goal = "xml-check")
    @MojoParameter(name = "includes", value = "**/*.xml")
    void xmlCheckGoalFailsForUnformattedProjectFiles(final XmlCheckPlugin mojo) throws Exception {
        final Path project = prepareProject("check", "<root><child/></root>");
        configureProjectDirectories(mojo, project);

        assertThrows(MojoExecutionException.class, mojo::execute);
    }

    /**
     * Prepare project.
     *
     * @param name the name
     * @param xml the xml
     * @return the path
     * @throws Exception the exception
     */
    private Path prepareProject(final String name, final String xml) throws Exception {
        final Path project = Files.createDirectories(temp.resolve(name));
        Files.createDirectories(project.resolve("target"));
        Files.writeString(project.resolve("sample.xml"), xml);
        return project;
    }

    /**
     * Configure project directories.
     *
     * @param mojo the mojo
     * @param project the project
     * @throws Exception the exception
     */
    private void configureProjectDirectories(final AbstractXmlPlugin mojo, final Path project) throws Exception {
        MojoExtension.setVariableValueToObject(mojo, "baseDirectory", project.toFile());
        MojoExtension.setVariableValueToObject(mojo, "targetDirectory", project.resolve("target").toFile());
    }
}
