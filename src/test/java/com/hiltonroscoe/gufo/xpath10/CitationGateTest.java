package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Citation records. The catalog is {@code cq/citations-cq.ttl}.
 * This load is the one that imports {@code https://hiltonroscoe.com/ns/gufo/citation#}.
 * The reasoned spine does not.
 */
class CitationGateTest {

    @Test
    void citationRecordsUseTheSharedVocabulary() throws Exception {
        var cqs = List.of(
                new CqSpec("xml-1998-is-modeled-by-gufo-xml", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX cit: <https://hiltonroscoe.com/ns/gufo/citation#>
                        ASK WHERE {
                            xpath:refXml1998 cit:citedEdition "10 February 1998" ;
                                             cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xml#> .
                            <https://hiltonroscoe.com/ns/gufo/xml#> cit:modeledEdition "Fifth Edition" .
                        }
                        """, 1),
                new CqSpec("citation-records", """
                        PREFIX cit: <https://hiltonroscoe.com/ns/gufo/citation#>
                        SELECT ?publication ?citedEdition ?ontology ?modeledEdition
                        WHERE {
                            ?publication cit:citedEdition ?citedEdition ;
                                         cit:modeledBy ?ontology .
                            ?ontology cit:modeledEdition ?modeledEdition .
                        }
                        """, 3),
                CqSpec.inconsistency("cited-edition-differs-from-modeled-edition", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX cit: <https://hiltonroscoe.com/ns/gufo/citation#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        cit:citedEdition a owl:DatatypeProperty .
                        xpath:refXml1998 cit:citedEdition "Fifth Edition" .
                        xpath:refXmlns1999 cit:citedEdition "Third Edition" .
                        xpath:refXmlns11 cit:citedEdition "Third Edition" .
                        """),
                CqSpec.inconsistency("classes-do-not-carry-the-pointer", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX cit: <https://hiltonroscoe.com/ns/gufo/citation#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        cit:modeledBy a owl:ObjectProperty .
                        xpath:ExpandedName cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xml#> .
                        xpath:QName cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xmlns#> .
                        xpath:NCName cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xmlns#> .
                        xpath:ExprWhitespace cit:modeledBy <https://hiltonroscoe.com/ns/gufo/xml#> .
                        """)
        );
        assertTrue(Files.isRegularFile(OntologyLayout.CITATION), OntologyLayout.CITATION.toString());
        var support = new ArrayList<>(OntologyLayout.support("data-model", "conformance"));
        support.add(new SupportOntology("https://hiltonroscoe.com/ns/gufo/citation#", OntologyLayout.CITATION));
        var result = new Gate(
                OntologyLayout.ONTOLOGY_IRI,
                List.of(OntologyLayout.ont("citations.ttl")),
                support,
                OntologyLayout.shapes(),
                cqs,
                null).run();
        System.out.println(result.report());
        assertTrue(result.passed(), result.report());
    }
}
