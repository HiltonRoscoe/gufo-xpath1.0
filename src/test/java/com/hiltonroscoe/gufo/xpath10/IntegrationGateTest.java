package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.PublicationTransform;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Full import closure, global coverage, and the publication guard. Alignment is separate. */
class IntegrationGateTest {

    private static final List<String> MODULES = List.of(
            "foundational.ttl",
            "data-model.ttl",
            "location.ttl",
            "expressions.ttl",
            "functions.ttl",
            "conformance.ttl",
            "appendices.ttl",
            "foundational-abox.ttl",
            "data-model-abox.ttl",
            "location-abox.ttl",
            "expressions-abox.ttl",
            "functions-abox.ttl",
            "conformance-abox.ttl",
            "appendices-abox.ttl"
    );

    @Test
    void integratedOntologyPassesGate() throws Exception {
        var files = new ArrayList<java.nio.file.Path>();
        for (String name : MODULES) {
            var path = OntologyLayout.ont(name);
            assertTrue(Files.isRegularFile(path), path.toString());
            files.add(path);
        }
        var cqs = List.of(
                new CqSpec("sample-tree-and-context", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE {
                            xpath:exRoot xpath:treeChild xpath:exDoc .
                            xpath:exCtx xpath:contextNode xpath:exPara .
                            xpath:exSlashSlash xpath:expandsTo xpath:exExpandedSlash .
                        }
                        """, 1),
                CqSpec.inconsistency("no-independent-conformance", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:definesIndependentConformance a owl:DatatypeProperty .
                        xpath:xpath10 xpath:definesIndependentConformance true .
                        """),
                CqSpec.inconsistency("status-does-not-amend", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:amends a owl:ObjectProperty .
                        xpath:Status_2016 xpath:amends xpath:xpath10 .
                        """),
                new CqSpec("errata-amend", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        SELECT ?e WHERE { ?e xpath:amends xpath:xpath10 }
                        """, 14),
                CqSpec.disjoint(
                        "namespace-node-is-not-attribute",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#NamespaceNode",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#AttributeNode"),
                CqSpec.inconsistency("dtd-item-produces-no-node", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:producesNode a owl:DatatypeProperty .
                        xpath:corrDtd xpath:producesNode true .
                        """)
        );
        var result = new Gate(
                OntologyLayout.ONTOLOGY_IRI,
                files,
                List.of(
                        new SupportOntology("http://purl.org/nemo/gufo#", OntologyLayout.GUFO),
                        new SupportOntology("https://hiltonroscoe.com/ns/gufo/markup#", OntologyLayout.MARKUP)),
                OntologyLayout.shapes(),
                cqs,
                OntologyLayout.coverage(null)).run();
        System.out.println(result.report());
        assertTrue(result.passed(), result.report());

        try (Stream<java.nio.file.Path> paths = Files.list(OntologyLayout.ROOT.resolve("ontology"))) {
            var published = paths.filter(p -> p.getFileName().toString().endsWith(".ttl")
                    && !p.getFileName().toString().equals("gufo.ttl")).toList();
            assertEquals(0, PublicationTransform.countSpecQuotes(OntologyLayout.SPEC_QUOTE, published));
        }
    }
}
