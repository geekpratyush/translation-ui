# Fuel Station Playground - XSLT & SWIFT Transformer Studio

An industrial-grade, multi-engine transformation studio for SWIFT MT/MX mapping, JSON transformation, and XSLT orchestration. 

## Features
- **Visual SWIFT Designer**: Real-time side-by-side editing of Raw MT FIN messages and Parsed ISO 20022 XML.
- **Multi-Engine Transformer Studio**: Native support for Groovy, JSLT, Freemarker, and XSLT mapping pipelines.
- **Dynamic Theming**: Swap between 5 high-contrast AtlantaFX themes (Primer Dark, Primer Light, Nord Dark, Nord Light, Dracula) at runtime for pixel-perfect readability.
- **"Zero-Infra" Execution**: Client-side parsing and transformation with Prowide Core and Saxon HE—no backend required.

## Building the Application

This project uses Gradle and is configured to build standalone, fully-executable "Fat Jars" that bundle all dependencies and native JavaFX libraries.

### Creating Executable Jars for Different Java Versions

The `build.gradle` file is specifically configured to support cross-compiling bytecode for different target Java environments dynamically. By default, it builds for Java 21.

To generate a standalone executable JAR, use the `jar` task and provide the `-PtargetJava` property to specify the JVM bytecode version you want to target:

**For Java 17:**
```bash
gradle jar -PtargetJava=17
```
*(Output: `build/libs/devui-java17.jar`)*

**For Java 21:**
```bash
gradle jar -PtargetJava=21
```
*(Output: `build/libs/devui-java21.jar`)*

### Running the Application

Because the JAR packaging automatically injects a Bash execution stub into the file headers, you do **not** need to use the `java -jar` command on Unix-based systems. You can execute the compiled JAR natively like a shell script:

```bash
./build/libs/devui-java17.jar
```
*(Or simply double-click the file in a GUI file explorer.)*
