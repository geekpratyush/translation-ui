package com.playground.service;

import net.sf.saxon.TransformerFactoryImpl;

import javax.xml.transform.*;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;

public class TransformationService {

    /**
     * Performs an XSLT transformation on the given XML input string using the provided XSLT stylesheet.
     * Uses Saxon-HE to support XSLT 2.0 and 3.0.
     *
     * @param xmlInput   The source XML message.
     * @param xsltInput  The XSLT stylesheet.
     * @return The transformed output string.
     * @throws Exception If any error occurs during parsing or transformation.
     */
    public static String transform(String xmlInput, String xsltInput) throws Exception {
        if (xmlInput == null || xmlInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Source XML message is empty.");
        }
        if (xsltInput == null || xsltInput.trim().isEmpty()) {
            throw new IllegalArgumentException("XSLT stylesheet is empty.");
        }

        // Initialize Saxon TransformerFactory
        TransformerFactory factory = new TransformerFactoryImpl();

        Source xsltSource = new StreamSource(new StringReader(xsltInput));
        Transformer transformer = factory.newTransformer(xsltSource);

        // Configure output properties for pretty printing
        try {
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        } catch (Exception e) {
            // Ignore if setting output properties fails
        }

        Source xmlSource = new StreamSource(new StringReader(xmlInput));
        StringWriter writer = new StringWriter();
        Result result = new StreamResult(writer);

        transformer.transform(xmlSource, result);
        return writer.toString();
    }
}
