package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The only load that imports gUFO-XML. A positive answer keeps the alignment.
 * A negative answer refuses the subclass.
 * The catalog is {@code cq/alignment-xml-cq.ttl}. The CqSpec list below is the executable form.
 * The sibling checkout is the dependency. A missing file fails the test.
 */
class AlignmentGateTest {

    private static final Path XML = Path.of("..", "gufo-xml1.0", "ontology", "foundational.ttl");

    @Test
    void alignmentDoesNotImportXmlConstraints() throws Exception {
        if (!Files.isRegularFile(XML)) {
            throw new IllegalStateException(
                    "sibling ontology is required and was not found: " + XML.toAbsolutePath());
        }
        var cqs = List.of(
                new CqSpec("source-aligns-with-document", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX xml1: <https://hiltonroscoe.com/ns/gufo/xml#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        ASK WHERE { xpath:SourceDocument markup:alignsWith xml1:Document }
                        """, 1),
                new CqSpec("element-node-aligns-with-element", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX xml1: <https://hiltonroscoe.com/ns/gufo/xml#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        ASK WHERE { xpath:ElementNode markup:alignsWith xml1:Element }
                        """, 1),
                new CqSpec("text-aligns-with-character-data", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX xml1: <https://hiltonroscoe.com/ns/gufo/xml#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        ASK WHERE { xpath:TextNode markup:alignsWith xml1:CharacterData }
                        """, 1),
                CqSpec.disjoint(
                        "element-node-is-not-subclass",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#ElementNode",
                        "https://hiltonroscoe.com/ns/gufo/xml#Element"),
                CqSpec.disjoint(
                        "source-is-not-subclass-of-document",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#SourceDocument",
                        "https://hiltonroscoe.com/ns/gufo/xml#Document"),
                CqSpec.inconsistency("namespace-node-is-not-an-attribute", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX xml1: <https://hiltonroscoe.com/ns/gufo/xml#>
                        xpath:exDocNs a xpath:AttributeNode , xml1:Attribute .
                        """),
                CqSpec.disjoint(
                        "root-is-not-an-xml-document",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#RootNode",
                        "https://hiltonroscoe.com/ns/gufo/xml#Document"),
                CqSpec.inconsistency("sample-source-is-not-an-xml-document", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX xml1: <https://hiltonroscoe.com/ns/gufo/xml#>
                        xpath:exSource a xml1:Document .
                        """),
                CqSpec.inconsistency("sample-element-is-not-an-xml-element", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX xml1: <https://hiltonroscoe.com/ns/gufo/xml#>
                        xpath:exDoc a xml1:Element .
                        """)
        );
        var support = new ArrayList<>(OntologyLayout.support("data-model"));
        support.add(new SupportOntology("https://hiltonroscoe.com/ns/gufo/xml#", XML));
        var result = new Gate(
                OntologyLayout.ONTOLOGY_IRI,
                List.of(
                        OntologyLayout.ont("alignment-xml.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl"),
                        OntologyLayout.ont("alignment-xml-abox.ttl")),
                support,
                OntologyLayout.shapes(),
                cqs,
                null).run();
        System.out.println(result.report());
        assertTrue(result.passed(), result.report());
    }
}
