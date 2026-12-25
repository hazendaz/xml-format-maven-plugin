# XML Format Maven Plugin

[![Java CI](https://github.com/hazendaz/xml-format-maven-plugin/workflows/Java%20CI/badge.svg)](https://github.com/hazendaz/xml-format-maven-plugin/actions)
[![Coveralls](https://coveralls.io/repos/github/hazendaz/xml-format-maven-plugin/badge.svg?branch=master)](https://coveralls.io/github/hazendaz/xml-format-maven-plugin?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz.maven/xml-format-maven-plugin)](https://maven-badges.herokuapp.com/maven-central/com.github.hazendaz.maven/xml-format-maven-plugin)
[![Apache 2](http://img.shields.io/badge/license-Apache%202-blue.svg)](http://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

Take a look at the [Project Web Site](https://hazendaz.github.io/xml-format-maven-plugin/) for full information.

See plugin details [here](https://hazendaz.github.io/xml-format-maven-plugin/plugin-info.html)

This plugin automatically formats all XML files in your project. It will skip changing an XML file if it is already in the correct format.

Usage
- Requires java 11 or better
- Requires maven 3.6.3 or better

## Wrapping root attributes

Set `wrapRootAttributes` to `true` in the plugin configuration or use
`-DwrapRootAttributes=true` for either the `xml-format` or `xml-check` goal. The default is `false`.
The first attribute stays on the opening line. Each following attribute or namespace
declaration aligns under it. Child elements keep their usual formatting.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
</project>
```
