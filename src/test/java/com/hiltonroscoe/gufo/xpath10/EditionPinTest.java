package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.xpath10.extract.SpecExtractor;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pinned recommendation, the TR page, and the errata are the source of the clause numbers. */
class EditionPinTest {

    private static final Pattern PROD = Pattern.compile("<prod\\b[^>]*\\bid\\s*=\\s*['\"]NT-[^'\"]+['\"]");
    private static final Pattern PROTO = Pattern.compile("<proto\\b[^>]*\\bname\\s*=\\s*['\"]([^'\"]+)['\"]");
    private static final Pattern CLAUSE = Pattern.compile("cov:clauseNumber\\s+\"([^\"]+)\"");
    private static final String XML_IMPORT = "owl:imports <https://hiltonroscoe.com/ns/gufo/xml#>";
    private static final String XMLNS_IMPORT = "owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns#>";

    @Test
    void pinnedDocumentsDriveClauseNumbers() throws Exception {
        var root = OntologyLayout.ROOT;
        var xml = Files.readString(root.resolve("references/REC-xpath-19991116.xml"), StandardCharsets.ISO_8859_1);
        var errata = Files.readString(root.resolve("references/REC-xpath-19991116-errata.html"), StandardCharsets.UTF_8);
        var page = Files.readString(root.resolve("references/xpath-10.html"), StandardCharsets.UTF_8);

        assertEquals(39, count(PROD, xml));
        var protos = names(PROTO, xml);
        assertEquals(27, protos.size());
        assertTrue(errata.contains("2 November 2005"));
        assertTrue(page.contains("October 2016"));
        assertFalse(xml.contains("October 2016"));
        assertFalse(Files.exists(root.resolve("references/REC-xpath-19991116.html")));

        var clauses = clauseNumbers(root);
        for (int i = 1; i <= 39; i++) {
            assertTrue(clauses.contains("NT-" + i), "missing production NT-" + i);
        }
        for (String name : protos) {
            assertTrue(clauses.contains("FN-" + name), "missing function FN-" + name);
        }
        assertTrue(clauses.contains("ERR-20000929-5.7"));
        assertTrue(clauses.contains("ERR-20051102-1"));
        assertTrue(clauses.contains("STATUS-2016"));

        boolean modeledByXmlns = false;
        var citationImport = "owl:imports <https://hiltonroscoe.com/ns/gufo/citation#>";
        try (Stream<java.nio.file.Path> paths = Files.list(root.resolve("ontology"))) {
            for (var path : paths.filter(p -> p.toString().endsWith(".ttl")).toList()) {
                String name = path.getFileName().toString();
                String text = Files.readString(path, StandardCharsets.UTF_8);
                assertFalse(text.contains("xpath:modeledBy"), name + " still declares xpath:modeledBy");
                if (name.equals("citations.ttl")) {
                    assertTrue(text.contains(citationImport), name);
                    assertTrue(text.contains("cit:citedEdition \"10 February 1998\""));
                    assertTrue(text.contains("cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xml#>"));
                    assertTrue(text.contains("cit:modeledEdition \"Fifth Edition\""));
                    assertTrue(text.contains("cit:citedEdition \"14 January 1999\""));
                    assertTrue(text.contains("cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xmlns#>"));
                    assertTrue(text.contains("cit:modeledEdition \"Third Edition\""));
                    assertTrue(text.contains("cit:citedEdition \"1.1\""));
                    modeledByXmlns = true;
                } else {
                    assertFalse(text.contains(citationImport), name + " imports the citation vocabulary");
                }
                if (name.startsWith("alignment-xml")) {
                    assertFalse(text.contains(XMLNS_IMPORT), name);
                    continue;
                }
                assertFalse(text.contains(XML_IMPORT), name + " imports gUFO-XML");
                assertFalse(text.contains(XMLNS_IMPORT), name + " imports gUFO-XMLNS");
            }
        }
        assertTrue(modeledByXmlns);

        var coverage = Files.readString(root.resolve("ontology/coverage.ttl"), StandardCharsets.UTF_8);
        assertTrue(coverage.contains("cov:status \"recorded\""));
        assertTrue(coverage.contains("context node"));
        assertTrue(coverage.contains("IEEE 754"));
        assertTrue(coverage.contains("token stream"));
    }

    @Test
    void extractorWritesGitignoredText() throws Exception {
        SpecExtractor.extract(OntologyLayout.ROOT);
        var rec = Files.readString(OntologyLayout.ROOT.resolve("extracted/REC-xpath-19991116.txt"), StandardCharsets.UTF_8);
        var errata = Files.readString(
                OntologyLayout.ROOT.resolve("extracted/REC-xpath-19991116-errata.txt"), StandardCharsets.UTF_8);
        assertTrue(rec.contains("Location Paths") || rec.contains("LocationPath"));
        assertFalse(rec.contains("<prod"));
        assertTrue(errata.contains("2 November 2005"));
    }

    private static int count(Pattern pattern, String text) {
        int n = 0;
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) n++;
        return n;
    }

    private static Set<String> names(Pattern pattern, String text) {
        var found = new HashSet<String>();
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) found.add(matcher.group(1));
        return found;
    }

    private static Set<String> clauseNumbers(java.nio.file.Path root) throws Exception {
        var found = new HashSet<String>();
        try (Stream<java.nio.file.Path> paths = Files.walk(root.resolve("ontology"))) {
            for (var path : paths.filter(p -> p.toString().endsWith(".ttl")).toList()) {
                Matcher matcher = CLAUSE.matcher(Files.readString(path, StandardCharsets.UTF_8));
                while (matcher.find()) found.add(matcher.group(1));
            }
        }
        return found;
    }
}
