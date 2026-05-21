package com.playground;
import groovy.lang.GroovyShell;
public class TestGroovyXml {
    public static void main(String[] args) throws Exception {
        String script = "import groovy.xml.StreamingMarkupBuilder;\n" +
                        "import groovy.xml.XmlUtil;\n" +
                        "def builder = new StreamingMarkupBuilder();\n" +
                        "def xmlContent = builder.bind {\n" +
                        "    mkp.xmlDeclaration(version: '1.0', encoding: 'UTF-8');\n" +
                        "    Document('xmlns': 'urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08') {\n" +
                        "        TestNode('value');\n" +
                        "    }\n" +
                        "};\n" +
                        "return XmlUtil.serialize(xmlContent);";
        System.out.println(new GroovyShell().evaluate(script));
    }
}
