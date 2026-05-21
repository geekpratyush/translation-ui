package com.playground;

import com.playground.service.TransformerEngine;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;

public class TestAllEngines {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("RUNNING TRANSFORMATION ENGINE INTEGRATION TESTS");
        System.out.println("==================================================");

        try {
            // 1. Setup workspace and files
            File baseDir = new File(System.getProperty("user.dir"), "sample-scenarios");
            if (baseDir.exists()) {
                deleteDirectory(baseDir);
            }
            baseDir.mkdirs();

            System.out.println("Creating sample scenarios...");
            createSamples(baseDir);

            // 2. Iterate through all folders in transformers/
            File transformersDir = new File(baseDir, "transformers");
            File[] engineDirs = transformersDir.listFiles(File::isDirectory);
            if (engineDirs == null) {
                throw new IllegalStateException("No engine directories found under transformers/");
            }

            Arrays.sort(engineDirs, Comparator.comparing(File::getName));
            int passed = 0;
            int total = 0;

            for (File engineDir : engineDirs) {
                File[] scenDirs = engineDir.listFiles(File::isDirectory);
                if (scenDirs == null) continue;
                Arrays.sort(scenDirs, Comparator.comparing(File::getName));

                for (File scenDir : scenDirs) {
                    total++;
                    String scenName = scenDir.getName();
                    System.out.println("\nTesting Scenario: " + scenName);

                    File[] files = scenDir.listFiles(f -> f.isFile() && !f.getName().startsWith("."));
                    File srcFile = null;
                    File mapFile = null;

                    for (File f : files) {
                        String n = f.getName().toLowerCase();
                        boolean isMap = n.endsWith(".xslt") || n.endsWith(".xsl")
                                || n.endsWith(".groovy") || n.endsWith(".jslt")
                                || n.endsWith(".ftl") || n.endsWith(".jolt")
                                || n.endsWith(".jsonata") || n.endsWith(".vm")
                                || n.endsWith(".mustache") || n.endsWith(".st")
                                || n.endsWith(".jte") || n.endsWith(".html")
                                || n.endsWith(".joor") || n.endsWith(".java")
                                || n.endsWith(".xq") || n.endsWith(".xquery")
                                || n.endsWith(".xsd") || n.endsWith(".adm")
                                || n.endsWith(".pzmap.xml") || n.contains("spec.json")
                                || n.contains("dozer") || n.contains("smooks")
                                || (n.endsWith(".xml") && (n.contains("mapping") || n.contains("spec") || n.contains("template") || n.contains("schema") || n.contains("config")));

                        if (isMap) {
                            mapFile = f;
                        } else if (srcFile == null) {
                            srcFile = f;
                        }
                    }

                    if (srcFile == null || mapFile == null) {
                        System.out.println("❌ FAILED: Missing source or mapping file in " + scenDir.getAbsolutePath());
                        continue;
                    }

                    String input = Files.readString(srcFile.toPath());
                    String script = Files.readString(mapFile.toPath());
                    TransformerEngine.Mode mode = TransformerEngine.detectMode(mapFile.getName());

                    System.out.println("Detected Mode: " + mode.label + " (" + mode.name() + ")");
                    try {
                        String result = TransformerEngine.transform(input, script, mode);
                        System.out.println("🟢 SUCCESS! Output preview:\n" + truncate(result, 200));
                        passed++;
                    } catch (Exception e) {
                        System.out.println("❌ FAILED: " + e.getMessage());
                        e.printStackTrace(System.out);
                    }
                }
            }

            System.out.println("\n==================================================");
            System.out.println("TEST RUN SUMMARY: " + passed + " / " + total + " Passed");
            System.out.println("==================================================");

            if (passed != total) {
                System.exit(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static String truncate(String text, int max) {
        if (text == null) return "(null)";
        if (text.length() <= max) return text;
        return text.substring(0, max) + "... [truncated]";
    }

    private static void deleteDirectory(File path) {
        File[] files = path.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteDirectory(f);
                } else {
                    f.delete();
                }
            }
        }
        path.delete();
    }

    private static void createSamples(File baseDir) throws Exception {
        // We will call a helper or duplicate the file creation logic here to execute it
        File transformersDir = new File(baseDir, "transformers");
        transformersDir.mkdirs();

        // 1. XSLT
        File xsltDir = new File(transformersDir, "xslt/xslt-camel-xslt");
        xsltDir.mkdirs();
        Files.writeString(new File(xsltDir, "source.xml").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<payment>\n    <id>PMT-1001</id>\n    <amount>2500.00</amount>\n    <currency>USD</currency>\n</payment>");
        Files.writeString(new File(xsltDir, "transform.xsl").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n    <xsl:output method=\"xml\" indent=\"yes\"/>\n    <xsl:template match=\"/\">\n        <transaction id=\"{/payment/id}\">\n            <charge currency=\"{/payment/currency}\"><xsl:value-of select=\"/payment/amount\"/></charge>\n        </transaction>\n    </xsl:template>\n</xsl:stylesheet>");

        // 2. XSLT-SAXON
        File xsltSaxonDir = new File(transformersDir, "xslt-saxon/xslt-saxon-camel-xslt-saxon");
        xsltSaxonDir.mkdirs();
        Files.writeString(new File(xsltSaxonDir, "source.xml").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<payment>\n    <id>PMT-1002</id>\n    <amount>3500.00</amount>\n    <currency>EUR</currency>\n</payment>");
        Files.writeString(new File(xsltSaxonDir, "transform.saxon.xsl").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<xsl:stylesheet version=\"3.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">\n    <xsl:output method=\"xml\" indent=\"yes\"/>\n    <xsl:template match=\"/\">\n        <transaction id=\"{/payment/id}\" engine=\"saxon-he\">\n            <charge currency=\"{/payment/currency}\"><xsl:value-of select=\"format-number(/payment/amount, '#,##0.00')\"/></charge>\n        </transaction>\n    </xsl:template>\n</xsl:stylesheet>");

        // 3. JSLT
        File jsltDir = new File(transformersDir, "jslt/jslt-camel-jslt");
        jsltDir.mkdirs();
        Files.writeString(new File(jsltDir, "source.json").toPath(), 
            "{\n  \"id\": \"JSLT-101\",\n  \"sender\": \"Alice\",\n  \"receiver\": \"Bob\",\n  \"value\": 450.00\n}");
        Files.writeString(new File(jsltDir, "spec.jslt").toPath(), 
            "{\n  \"transaction_id\" : .id,\n  \"from\" : .sender,\n  \"to\" : .receiver,\n  \"amount\" : .value,\n  \"status\" : \"PROCESSED\"\n}");

        // 4. JOLT
        File joltDir = new File(transformersDir, "jolt/jolt-camel-jolt");
        joltDir.mkdirs();
        Files.writeString(new File(joltDir, "source.json").toPath(), 
            "{\n  \"id\": \"JOLT-202\",\n  \"clientName\": \"John Doe\",\n  \"amount\": 99.99\n}");
        Files.writeString(new File(joltDir, "spec.jolt").toPath(), 
            "[\n  {\n    \"operation\": \"shift\",\n    \"spec\": {\n      \"id\": \"ref\",\n      \"clientName\": \"customer\",\n      \"amount\": \"payment.value\"\n    }\n  }\n]");

        // 5. JSONATA
        File jsonataDir = new File(transformersDir, "jsonata/jsonata-camel-jsonata");
        jsonataDir.mkdirs();
        Files.writeString(new File(jsonataDir, "source.json").toPath(), 
            "{\n  \"firstName\": \"John\",\n  \"lastName\": \"Smith\",\n  \"age\": 25,\n  \"address\": {\n    \"streetAddress\": \"21 2nd Street\",\n    \"city\": \"New York\"\n  },\n  \"phoneNumbers\": [\n    {\n      \"type\": \"home\",\n      \"number\": \"212 555-1234\"\n    },\n    {\n      \"type\": \"office\",\n      \"number\": \"646 555-4567\"\n    }\n  ]\n}");
        Files.writeString(new File(jsonataDir, "spec.jsonata").toPath(), 
            "{\n  \"name\": firstName & \" \" & lastName,\n  \"city\": address.city,\n  \"homePhone\": phoneNumbers[type='home'].number\n}");

        // 6. FLATPACK
        File flatpackDir = new File(transformersDir, "flatpack/flatpack-camel-flatpack");
        flatpackDir.mkdirs();
        Files.writeString(new File(flatpackDir, "source.txt").toPath(), 
            "John      Doe       035\nJane      Smith     028");
        Files.writeString(new File(flatpackDir, "mapping.pzmap.xml").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<file-format>\n    <column name=\"firstName\" length=\"10\"/>\n    <column name=\"lastName\" length=\"10\"/>\n    <column name=\"age\" length=\"3\"/>\n</file-format>");

        // 7. SMOOKS
        File smooksDir = new File(transformersDir, "smooks/smooks-camel-smooks");
        smooksDir.mkdirs();
        Files.writeString(new File(smooksDir, "source.csv").toPath(), 
            "John,Doe,35\nJane,Smith,28");
        Files.writeString(new File(smooksDir, "smooks-config.xml").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<smooks-resource-list xmlns=\"https://www.smooks.org/xsd/smooks-2.0.xsd\"\n                      xmlns:csv=\"https://www.smooks.org/xsd/smooks/csv-2.0.xsd\">\n    <csv:parser fields=\"firstName,lastName,age\" />\n</smooks-resource-list>");

        // 8. XQUERY
        File xqueryDir = new File(transformersDir, "xquery/xquery-camel-saxon");
        xqueryDir.mkdirs();
        Files.writeString(new File(xqueryDir, "source.xml").toPath(), 
            "<books>\n    <book><title>Camel in Action</title><author>Claus Ibsen</author></book>\n    <book><title>JavaFX in Action</title><author>John Smith</author></book>\n</books>");
        Files.writeString(new File(xqueryDir, "transform.xq").toPath(), 
            "<result>\n  {\n    for $b in /books/book\n    return <title>{$b/title/text()}</title>\n  }\n</result>");

        // 9. VALIDATOR
        File validatorDir = new File(transformersDir, "validator/validator-camel-validator");
        validatorDir.mkdirs();
        Files.writeString(new File(validatorDir, "source.xml").toPath(), 
            "<user>\n    <name>Alice</name>\n    <email>alice@example.com</email>\n</user>");
        Files.writeString(new File(validatorDir, "schema.xsd").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n    <xs:element name=\"user\">\n        <xs:complexType>\n            <xs:sequence>\n                <xs:element name=\"name\" type=\"xs:string\"/>\n                <xs:element name=\"email\" type=\"xs:string\"/>\n            </xs:sequence>\n        </xs:complexType>\n    </xs:element>\n</xs:schema>");

        // 10. ATLASMAP
        File atlasmapDir = new File(transformersDir, "atlasmap/atlasmap-camel-atlasmap");
        atlasmapDir.mkdirs();
        Files.writeString(new File(atlasmapDir, "source.json").toPath(), 
            "{\n  \"firstName\": \"Pratyush\",\n  \"lastName\": \"Sharma\",\n  \"emailAddress\": \"pratyush@acme.com\"\n}");
        Files.writeString(new File(atlasmapDir, "mapping.adm").toPath(), 
            "AtlasMap Mapping Spec v1\nSource: JSON (firstName, lastName, emailAddress)\nTarget: JSON (first_name, last_name, email_address)\nMode: Snake_Case Converter");

        // 11. DOZER
        File dozerDir = new File(transformersDir, "dozer/dozer-camel-dozer");
        dozerDir.mkdirs();
        Files.writeString(new File(dozerDir, "source.xml").toPath(), 
            "<person>\n    <firstName>John</firstName>\n    <lastName>Doe</lastName>\n    <birthDate>2026-05-21</birthDate>\n</person>");
        Files.writeString(new File(dozerDir, "mapping.dozer.xml").toPath(), 
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<mappings xmlns=\"http://dozermapper.github.io/schema/bean-mapping\"\n          xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n          xsi:schemaLocation=\"http://dozermapper.github.io/schema/bean-mapping http://dozermapper.github.io/schema/bean-mapping.xsd\">\n    <mapping>\n        <class-a>Person</class-a>\n        <class-b>User</class-b>\n        <field>\n            <a>firstName</a>\n            <b>first_name</b>\n        </field>\n        <field>\n            <a>lastName</a>\n            <b>last_name</b>\n        </field>\n    </mapping>\n</mappings>");

        // 12. VELOCITY
        File velocityDir = new File(transformersDir, "velocity/velocity-camel-velocity");
        velocityDir.mkdirs();
        Files.writeString(new File(velocityDir, "source.json").toPath(), 
            "{\n  \"name\": \"Jane\",\n  \"role\": \"Lead Architect\"\n}");
        Files.writeString(new File(velocityDir, "template.vm").toPath(), 
            "Hello $name!\nYou have been assigned the role of $role.\nWelcome to the team!");

        // 13. FREEMARKER
        File freemarkerDir = new File(transformersDir, "freemarker/freemarker-camel-freemarker");
        freemarkerDir.mkdirs();
        Files.writeString(new File(freemarkerDir, "source.json").toPath(), 
            "{\n  \"customerName\": \"Acme Corp\",\n  \"balance\": 15000\n}");
        Files.writeString(new File(freemarkerDir, "template.ftl").toPath(), 
            "Dear ${customerName},\nYour account balance is ${balance}.\nThank you for your business.");

        // 14. MUSTACHE
        File mustacheDir = new File(transformersDir, "mustache/mustache-camel-mustache");
        mustacheDir.mkdirs();
        Files.writeString(new File(mustacheDir, "source.json").toPath(), 
            "{\n  \"product\": \"Fuel Station\",\n  \"version\": \"Playground 2.0\"\n}");
        Files.writeString(new File(mustacheDir, "template.mustache").toPath(), 
            "Welcome to {{product}} version {{version}}!\nEnjoy dynamic polyglot integrations.");

        // 15. STRING-TEMPLATE
        File stDir = new File(transformersDir, "string-template/stringtemplate-camel-stringtemplate");
        stDir.mkdirs();
        Files.writeString(new File(stDir, "source.json").toPath(), 
            "{\n  \"item\": \"Laptop\",\n  \"price\": 1200\n}");
        Files.writeString(new File(stDir, "template.st").toPath(), 
            "Order Summary:\nItem: <item>\nPrice: <price> USD");

        // 16. JTE
        File jteDir = new File(transformersDir, "jte/jte-camel-jte");
        jteDir.mkdirs();
        Files.writeString(new File(jteDir, "source.json").toPath(), 
            "{\n  \"user\": \"Pratyush\",\n  \"activity\": \"Workspace Config\"\n}");
        Files.writeString(new File(jteDir, "template.jte").toPath(), 
            "@param String user\n@param String activity\nUser: ${user} completed activity: ${activity} successfully!");

        // 17. QUTE
        File quteDir = new File(transformersDir, "qute/qute-camel-qute");
        quteDir.mkdirs();
        Files.writeString(new File(quteDir, "source.json").toPath(), 
            "{\n  \"engine\": \"Qute\",\n  \"speed\": \"Ultra Fast\"\n}");
        Files.writeString(new File(quteDir, "template.qute.html").toPath(), 
            "<h1>Engine: {engine}</h1>\n<p>Performance status is: {speed}</p>");

        // 18. GROOVY (Inline)
        File groovyInlineDir = new File(transformersDir, "groovy/groovy-inline-camel-groovy");
        groovyInlineDir.mkdirs();
        Files.writeString(new File(groovyInlineDir, "source.txt").toPath(), 
            "make this sentence upper case");
        Files.writeString(new File(groovyInlineDir, "script.groovy").toPath(), 
            "request.body.toUpperCase()");

        // 19. GROOVY (Classpath)
        File groovyClasspathDir = new File(transformersDir, "groovy-classpath/groovy-classpath-camel-groovy");
        groovyClasspathDir.mkdirs();
        Files.writeString(new File(groovyClasspathDir, "source.txt").toPath(), 
            "acme,500,active");
        Files.writeString(new File(groovyClasspathDir, "my-script.groovy").toPath(), 
            "def parts = body.split(',')\nreturn \"Acme Account status is: ${parts[2].toUpperCase()} with value $parts[1]\"");

        // 20. JOOR (Inline)
        File joorInlineDir = new File(transformersDir, "joor/joor-inline-camel-joor");
        joorInlineDir.mkdirs();
        Files.writeString(new File(joorInlineDir, "source.txt").toPath(), 
            "joor dynamic compilation");
        Files.writeString(new File(joorInlineDir, "script.java").toPath(), 
            "body.toUpperCase()");
    }
}
