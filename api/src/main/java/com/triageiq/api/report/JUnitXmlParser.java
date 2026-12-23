package com.triageiq.api.report;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class JUnitXmlParser {

    public enum Status { PASSED, FAILED, SKIPPED }

    public record ParsedFailure(String testName, String errorMessage) {
    }

    public record ParsedTestCase(String testName, Status status, String errorMessage) {
    }

    public List<ParsedFailure> parse(String xml) {
        return parseAll(xml).stream()
                .filter(t -> t.status() == Status.FAILED)
                .map(t -> new ParsedFailure(t.testName(), t.errorMessage()))
                .toList();
    }

    public List<ParsedTestCase> parseAll(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            var doc = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            NodeList testCases = doc.getElementsByTagName("testcase");
            List<ParsedTestCase> results = new ArrayList<>();
            for (int i = 0; i < testCases.getLength(); i++) {
                Element testCase = (Element) testCases.item(i);
                String className = testCase.getAttribute("classname");
                String name = testCase.getAttribute("name");
                String testName = className.isEmpty() ? name : className + "." + name;

                Element problem = firstChild(testCase, "failure");
                if (problem == null) {
                    problem = firstChild(testCase, "error");
                }
                if (problem != null) {
                    String message = problem.getAttribute("message");
                    if (message.isEmpty()) {
                        message = problem.getTextContent().trim();
                    }
                    results.add(new ParsedTestCase(testName, Status.FAILED, message));
                } else if (firstChild(testCase, "skipped") != null) {
                    results.add(new ParsedTestCase(testName, Status.SKIPPED, null));
                } else {
                    results.add(new ParsedTestCase(testName, Status.PASSED, null));
                }
            }
            return results;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JUnit XML: " + e.getMessage(), e);
        }
    }

    private static Element firstChild(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        return list.getLength() > 0 ? (Element) list.item(0) : null;
    }
}
