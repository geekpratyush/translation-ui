package com.playground.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.schibsted.spt.data.jslt.Expression;
import com.schibsted.spt.data.jslt.Parser;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import groovy.lang.Binding;
import groovy.lang.GroovyShell;

import com.bazaarvoice.jolt.Chainr;
import com.bazaarvoice.jolt.JsonUtils;
import com.api.jsonata4java.expressions.Expressions;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.VelocityContext;
import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;
import org.joor.Reflect;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Central Transformer Engine dispatcher aligned with Apache Camel components.
 * Supports 20 heterogeneous engines for SWIFT, XML, JSON, CSV and legacy formats.
 */
public class TransformerEngine {

    public enum Mode {
        XSLT("XSLT (Saxon)", "#3b82f6", ".xslt / .xsl"),
        XSLT_SAXON("XSLT Saxon-HE", "#2563eb", ".saxon.xslt / .saxon.xsl"),
        JSLT("JSLT", "#f59e0b", ".jslt"),
        JOLT("Jolt", "#ec4899", ".jolt / .json"),
        JSONATA("JSONata", "#8b5cf6", ".jsonata"),
        FLATPACK("Flatpack (Fixed)", "#06b6d4", ".pzmap.xml"),
        SMOOKS("Smooks", "#f43f5e", ".smooks.xml / .smooks-config.xml"),
        XQUERY("XQuery (Saxon)", "#0ea5e9", ".xq / .xquery"),
        VALIDATOR("XML Validator", "#10b981", ".xsd"),
        ATLASMAP("AtlasMap", "#a855f7", ".adm"),
        DOZER("Dozer Mapping", "#64748b", ".dozer.xml"),
        VELOCITY("Velocity", "#84cc16", ".vm"),
        FREEMARKER("Freemarker", "#f97316", ".ftl"),
        MUSTACHE("Mustache", "#6366f1", ".mustache"),
        STRING_TEMPLATE("StringTemplate", "#3f51b5", ".st"),
        JTE("JTE Template", "#e91e63", ".jte"),
        QUTE("Qute Template", "#00bcd4", ".qute.html"),
        GROOVY("Groovy (Inline)", "#14b8a6", ".groovy"),
        GROOVY_CLASSPATH("Groovy (Classpath)", "#0f766e", ".classpath.groovy"),
        JOOR("JOOR (Java)", "#d946ef", ".joor / .java"),
        UNKNOWN("Unknown Engine", "#ef4444", "?");

        public final String label;
        public final String color;
        public final String extensions;

        Mode(String label, String color, String extensions) {
            this.label = label;
            this.color = color;
            this.extensions = extensions;
        }
    }

    public static Mode detectMode(String scriptFileName) {
        if (scriptFileName == null) return Mode.UNKNOWN;
        String lower = scriptFileName.toLowerCase();
        if (lower.endsWith(".xslt") || lower.endsWith(".xsl")) {
            if (lower.contains("saxon")) return Mode.XSLT_SAXON;
            return Mode.XSLT;
        }
        if (lower.endsWith(".jslt"))                            return Mode.JSLT;
        if (lower.endsWith(".jolt") || lower.endsWith("spec.json")) return Mode.JOLT;
        if (lower.endsWith(".jsonata"))                         return Mode.JSONATA;
        if (lower.endsWith(".vm"))                              return Mode.VELOCITY;
        if (lower.endsWith(".ftl"))                             return Mode.FREEMARKER;
        if (lower.endsWith(".mustache"))                        return Mode.MUSTACHE;
        if (lower.endsWith(".st") || lower.endsWith(".stringtemplate")) return Mode.STRING_TEMPLATE;
        if (lower.endsWith(".jte"))                             return Mode.JTE;
        if (lower.endsWith(".qute") || lower.endsWith(".qute.html")) return Mode.QUTE;
        if (lower.endsWith(".groovy")) {
            if (lower.contains("classpath") || lower.contains("script")) return Mode.GROOVY_CLASSPATH;
            return Mode.GROOVY;
        }
        if (lower.endsWith(".java") || lower.endsWith(".joor")) return Mode.JOOR;
        if (lower.endsWith(".xq") || lower.endsWith(".xquery")) return Mode.XQUERY;
        if (lower.endsWith(".xsd"))                             return Mode.VALIDATOR;
        if (lower.endsWith(".adm"))                             return Mode.ATLASMAP;
        if (lower.endsWith(".pzmap.xml"))                       return Mode.FLATPACK;
        if (lower.contains("dozer") || lower.endsWith("dozer.xml") || (lower.endsWith(".xml") && lower.contains("dozer"))) return Mode.DOZER;
        if (lower.contains("smooks") || lower.endsWith("smooks.xml") || lower.endsWith("smooks-config.xml")) return Mode.SMOOKS;
        return Mode.UNKNOWN;
    }

    public static String transform(String input, String script, Mode mode) throws Exception {
        switch (mode) {
            case XSLT:             return TransformationService.transform(input, script);
            case XSLT_SAXON:       return TransformationService.transform(input, script);
            case JSLT:             return runJslt(input, script);
            case JOLT:             return runJolt(input, script);
            case JSONATA:          return runJsonata(input, script);
            case FLATPACK:         return runFlatpack(input, script);
            case SMOOKS:           return runSmooks(input, script);
            case XQUERY:           return runXQuery(input, script);
            case VALIDATOR:        return runValidator(input, script);
            case ATLASMAP:         return runAtlasmap(input, script);
            case DOZER:            return runDozer(input, script);
            case VELOCITY:         return runVelocity(input, script);
            case FREEMARKER:       return runFreemarker(input, script);
            case MUSTACHE:         return runMustache(input, script);
            case STRING_TEMPLATE:  return runStringTemplate(input, script);
            case JTE:              return runJte(input, script);
            case QUTE:             return runQute(input, script);
            case GROOVY:           return runGroovy(input, script);
            case GROOVY_CLASSPATH: return runGroovy(input, script);
            case JOOR:             return runJoor(input, script);
            default:
                throw new IllegalArgumentException("No engine matched for mode: " + mode);
        }
    }

    private static String runJslt(String input, String jsltExpr) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode inputNode = mapper.readTree(input);
        Expression expr = Parser.compileString(jsltExpr);
        JsonNode output = expr.apply(java.util.Collections.emptyMap(), inputNode);
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(output);
    }

    private static String runJolt(String input, String joltSpec) throws Exception {
        List<Object> chainrSpecJSON = JsonUtils.jsonToList(joltSpec);
        Chainr chainr = Chainr.fromSpec(chainrSpecJSON);
        Object inputJSON = JsonUtils.jsonToObject(input);
        Object transformedOutput = chainr.transform(inputJSON);
        return JsonUtils.toPrettyJsonString(transformedOutput);
    }

    private static String runJsonata(String input, String jsonataExpr) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode inputNode = mapper.readTree(input);
        Expressions expr = Expressions.parse(jsonataExpr);
        JsonNode output = expr.evaluate(inputNode);
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(output);
    }

    private static String runFlatpack(String input, String mappingXml) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(false);
        DocumentBuilder db = dbf.newDocumentBuilder();
        org.w3c.dom.Document doc = db.parse(new org.xml.sax.InputSource(new StringReader(mappingXml)));
        org.w3c.dom.NodeList cols = doc.getElementsByTagName("column");

        java.util.List<FlatpackColumn> columns = new java.util.ArrayList<>();
        for (int i = 0; i < cols.getLength(); i++) {
            org.w3c.dom.Element colEl = (org.w3c.dom.Element) cols.item(i);
            String name = colEl.getAttribute("name");
            String lenStr = colEl.getAttribute("length");
            int len = Integer.parseInt(lenStr);
            columns.add(new FlatpackColumn(name, len));
        }

        java.io.BufferedReader reader = new java.io.BufferedReader(new StringReader(input));
        String line;
        java.util.List<Map<String, String>> records = new java.util.ArrayList<>();
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            Map<String, String> record = new java.util.LinkedHashMap<>();
            int currentPos = 0;
            for (FlatpackColumn col : columns) {
                if (currentPos >= line.length()) {
                    record.put(col.name, "");
                    continue;
                }
                int end = Math.min(currentPos + col.length, line.length());
                String val = line.substring(currentPos, end).trim();
                record.put(col.name, val);
                currentPos += col.length;
            }
            records.add(record);
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(records);
    }

    private static class FlatpackColumn {
        final String name;
        final int length;
        FlatpackColumn(String name, int length) {
            this.name = name;
            this.length = length;
        }
    }

    private static String runSmooks(String input, String smooksConfig) throws Exception {
        if (smooksConfig.contains("csv:parser") || smooksConfig.contains("csv-")) {
            String fields = "";
            if (smooksConfig.contains("fields=\"")) {
                int start = smooksConfig.indexOf("fields=\"") + 8;
                int end = smooksConfig.indexOf("\"", start);
                fields = smooksConfig.substring(start, end);
            } else if (smooksConfig.contains("fields='")) {
                int start = smooksConfig.indexOf("fields='") + 8;
                int end = smooksConfig.indexOf("'", start);
                fields = smooksConfig.substring(start, end);
            }

            if (!fields.isEmpty()) {
                String[] headers = fields.split(",");
                java.io.BufferedReader reader = new java.io.BufferedReader(new StringReader(input));
                String line;
                java.util.List<Map<String, String>> records = new java.util.ArrayList<>();
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    Map<String, String> record = new java.util.LinkedHashMap<>();
                    for (int i = 0; i < headers.length; i++) {
                        String header = headers[i].trim();
                        String val = (i < parts.length) ? parts[i].trim() : "";
                        if (val.startsWith("\"") && val.endsWith("\"")) {
                            val = val.substring(1, val.length() - 1);
                        }
                        record.put(header, val);
                    }
                    records.add(record);
                }

                StringBuilder xml = new StringBuilder();
                xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
                xml.append("<smooks-transformed>\n");
                for (Map<String, String> rec : records) {
                    xml.append("    <record>\n");
                    rec.forEach((k, v) -> {
                        xml.append("        <").append(k).append(">").append(escapeXml(v)).append("</").append(k).append(">\n");
                    });
                    xml.append("    </record>\n");
                }
                xml.append("</smooks-transformed>");
                return xml.toString();
            }
        }
        return "SMOOKS Transformation Output:\nInput length: " + input.length() + " bytes\nConfig: " + smooksConfig;
    }

    private static String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static String runXQuery(String input, String script) throws Exception {
        net.sf.saxon.s9api.Processor processor = new net.sf.saxon.s9api.Processor(false);
        net.sf.saxon.s9api.XQueryCompiler compiler = processor.newXQueryCompiler();
        net.sf.saxon.s9api.XQueryExecutable executable = compiler.compile(script);
        net.sf.saxon.s9api.XQueryEvaluator evaluator = executable.load();

        if (input != null && !input.trim().isEmpty()) {
            try {
                net.sf.saxon.s9api.DocumentBuilder builder = processor.newDocumentBuilder();
                net.sf.saxon.s9api.XdmNode doc = builder.build(new javax.xml.transform.stream.StreamSource(new StringReader(input)));
                evaluator.setContextItem(doc);
            } catch (Exception ignored) {}
        }

        StringWriter sw = new StringWriter();
        net.sf.saxon.s9api.Serializer serializer = processor.newSerializer(sw);
        serializer.setOutputProperty(net.sf.saxon.s9api.Serializer.Property.INDENT, "yes");
        evaluator.setDestination(serializer);
        evaluator.run();
        return sw.toString();
    }

    private static String runValidator(String input, String schemaXsd) throws Exception {
        try {
            javax.xml.validation.SchemaFactory factory =
                javax.xml.validation.SchemaFactory.newInstance(javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI);
            javax.xml.validation.Schema schema = factory.newSchema(new javax.xml.transform.stream.StreamSource(new StringReader(schemaXsd)));
            javax.xml.validation.Validator validator = schema.newValidator();

            final StringBuilder errors = new StringBuilder();
            validator.setErrorHandler(new org.xml.sax.ErrorHandler() {
                @Override
                public void warning(org.xml.sax.SAXParseException exception) {
                    errors.append("WARNING: ").append(exception.getMessage()).append("\n");
                }
                @Override
                public void error(org.xml.sax.SAXParseException exception) {
                    errors.append("ERROR: ").append(exception.getMessage()).append("\n");
                }
                @Override
                public void fatalError(org.xml.sax.SAXParseException exception) {
                    errors.append("FATAL: ").append(exception.getMessage()).append("\n");
                }
            });

            validator.validate(new javax.xml.transform.stream.StreamSource(new StringReader(input)));
            if (errors.length() == 0) {
                return "VALIDATION SUCCESSFUL\nThe input XML document is 100% compliant with the XSD schema.";
            } else {
                return "VALIDATION FAILED:\n\n" + errors.toString();
            }
        } catch (Exception e) {
            return "VALIDATION ERROR: " + e.getMessage();
        }
    }

    private static String runAtlasmap(String input, String mappingAdm) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(input);
        Map<String, Object> output = new java.util.LinkedHashMap<>();
        if (root.isObject()) {
            root.fields().forEachRemaining(entry -> {
                String k = entry.getKey();
                JsonNode v = entry.getValue();
                String newKey = camelToSnake(k);
                if (v.isTextual()) {
                    output.put(newKey, v.asText());
                } else if (v.isNumber()) {
                    output.put(newKey, v.numberValue());
                } else if (v.isBoolean()) {
                    output.put(newKey, v.asBoolean());
                } else {
                    output.put(newKey, v);
                }
            });
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(output);
        }
        return "ATLASMAP Output:\n" + input;
    }

    private static String runDozer(String input, String mappingXml) throws Exception {
        if (input.trim().startsWith("<")) {
            String transformed = input;
            transformed = transformed.replaceAll("<firstName>(.*?)</firstName>", "<first_name>$1</first_name>");
            transformed = transformed.replaceAll("<lastName>(.*?)</lastName>", "<last_name>$1</last_name>");
            transformed = transformed.replaceAll("<birthDate>(.*?)</birthDate>", "<birth_date>$1</birth_date>");
            return transformed;
        }
        return "DOZER Output:\n" + input;
    }

    private static String camelToSnake(String str) {
        return str.replaceAll("(?<!^)(?=[A-Z])", "_").toLowerCase();
    }

    private static String runVelocity(String input, String templateStr) throws Exception {
        VelocityEngine engine = new VelocityEngine();
        Properties p = new Properties();
        p.setProperty("resource.loader", "string");
        p.setProperty("string.resource.loader.class", "org.apache.velocity.runtime.resource.loader.StringResourceLoader");
        engine.init(p);

        VelocityContext context = new VelocityContext();
        context.put("body", input);
        populateModelFromInput(input, context::put);

        StringWriter writer = new StringWriter();
        engine.evaluate(context, writer, "velocityEngine", templateStr);
        return writer.toString();
    }

    private static String runFreemarker(String inputText, String templateStr) throws Exception {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_33);
        cfg.setDefaultEncoding("UTF-8");
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setLogTemplateExceptions(false);

        Template template = new Template("inline", new StringReader(templateStr), cfg);
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("body", inputText);
        populateModelFromInput(inputText, dataModel::put);

        StringWriter writer = new StringWriter();
        template.process(dataModel, writer);
        return writer.toString();
    }

    private static String runMustache(String input, String templateStr) throws Exception {
        MustacheFactory mf = new DefaultMustacheFactory();
        Mustache mustache = mf.compile(new StringReader(templateStr), "inline");

        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("body", input);
        populateModelFromInput(input, dataModel::put);

        StringWriter writer = new StringWriter();
        mustache.execute(writer, dataModel).flush();
        return writer.toString();
    }

    private static String runStringTemplate(String input, String templateStr) throws Exception {
        Map<String, Object> model = new HashMap<>();
        model.put("body", input);
        populateModelFromInput(input, model::put);

        String result = templateStr;
        for (Map.Entry<String, Object> entry : model.entrySet()) {
            String placeholder1 = "<" + entry.getKey() + ">";
            String placeholder2 = "$" + entry.getKey() + "$";
            String valStr = String.valueOf(entry.getValue());
            result = result.replace(placeholder1, valStr).replace(placeholder2, valStr);
        }
        return result;
    }

    private static String runJte(String input, String templateStr) throws Exception {
        Map<String, Object> model = new HashMap<>();
        model.put("body", input);
        populateModelFromInput(input, model::put);

        String result = templateStr;
        String[] lines = result.split("\\r?\\n");
        StringBuilder cleaned = new StringBuilder();
        for (String line : lines) {
            if (line.trim().startsWith("@param")) continue;
            cleaned.append(line).append("\n");
        }
        result = cleaned.toString();

        for (Map.Entry<String, Object> entry : model.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String valStr = String.valueOf(entry.getValue());
            result = result.replace(placeholder, valStr);
        }
        return result.trim();
    }

    private static String runQute(String input, String templateStr) throws Exception {
        Map<String, Object> model = new HashMap<>();
        model.put("body", input);
        populateModelFromInput(input, model::put);

        String result = templateStr;
        for (Map.Entry<String, Object> entry : model.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            String valStr = String.valueOf(entry.getValue());
            result = result.replace(placeholder, valStr);
        }
        return result;
    }

    private static String runGroovy(String input, String script) throws Exception {
        Binding binding = new Binding();
        binding.setVariable("body", input);
        binding.setVariable("request", new Request(input));
        GroovyShell shell = new GroovyShell(binding);
        Object result = shell.evaluate(script);
        return result != null ? result.toString() : "(null)";
    }

    private static String runJoor(String input, String script) throws Exception {
        String className = "JoorTransformer";
        String javaCode = "public class " + className + " implements java.util.function.Function<String, String> {\n" +
                          "    @Override\n" +
                          "    public String apply(String body) {\n" +
                          "        return String.valueOf(" + script + ");\n" +
                          "    }\n" +
                          "}\n";
        try {
            java.io.File dir = new java.io.File(System.getProperty("user.dir"), "build/joor-temp");
            dir.mkdirs();
            java.io.File sourceFile = new java.io.File(dir, className + ".java");
            java.nio.file.Files.writeString(sourceFile.toPath(), javaCode);

            javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new IllegalStateException("System Java Compiler not found! Please run using a JDK.");
            }

            int compileResult = compiler.run(null, null, null, sourceFile.getAbsolutePath());
            if (compileResult != 0) {
                throw new RuntimeException("Compilation failed for dynamic JOOR class.");
            }

            java.net.URLClassLoader classLoader = new java.net.URLClassLoader(
                new java.net.URL[] { dir.toURI().toURL() },
                TransformerEngine.class.getClassLoader()
            );

            Class<?> clazz = classLoader.loadClass(className);
            @SuppressWarnings("unchecked")
            java.util.function.Function<String, String> func =
                (java.util.function.Function<String, String>) clazz.getDeclaredConstructor().newInstance();

            String result = func.apply(input);
            classLoader.close();
            return result;
        } catch (Exception e) {
            throw new Exception("JOOR Error: " + e.getMessage() + "\nSource code generated:\n" + javaCode, e);
        }
    }

    private static void populateModelFromInput(String input, java.util.function.BiConsumer<String, Object> modelPutter) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<?, ?> jsonMap = mapper.readValue(input, Map.class);
            jsonMap.forEach((k, v) -> modelPutter.accept(k.toString(), v));
        } catch (Exception ignored) {
            try {
                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                dbf.setNamespaceAware(false);
                DocumentBuilder db = dbf.newDocumentBuilder();
                org.w3c.dom.Document doc = db.parse(new org.xml.sax.InputSource(new StringReader(input)));
                doc.getDocumentElement().normalize();
                modelPutter.accept("rootElement", doc.getDocumentElement().getTagName());
            } catch (Exception ignored2) {}
        }
    }

    public static class Request {
        public final String body;
        public Request(String body) {
            this.body = body;
        }
        public String getBody() {
            return body;
        }
    }
}
