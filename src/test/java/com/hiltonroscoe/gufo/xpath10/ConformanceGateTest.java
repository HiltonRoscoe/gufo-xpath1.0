package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 6. No independent conformance. Errata amend. The 2016 status does not.
 * The catalog is {@code cq/conformance-cq.ttl}. The CqSpec list below is the executable form.
 */
class ConformanceGateTest {

    @Test
    void conformanceModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("recommendation-has-no-independent-conformance", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:xpath10 xpath:definesIndependentConformance false }
                        """, 1),
                new CqSpec("independent-conformance-flag-is-not-true", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:xpath10 xpath:definesIndependentConformance true }
                        """, 0),
                new CqSpec("host-conformance-is-not-an-implementation", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:HostSpecifiedConformance rdfs:subClassOf xpath:XPathImplementation }
                        """, 0),
                new CqSpec("xslt-is-a-host", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:xsltHost xpath:specifiesHost xpath:xsltConformance }
                        """, 1),
                new CqSpec("status-does-not-amend", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:Status_2016 xpath:amends xpath:xpath10 }
                        """, 0),
                new CqSpec("status-updates-status", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:Status_2016 xpath:updatesStatusOf xpath:xpath10 }
                        """, 1),
                new CqSpec("errata-amend", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        SELECT ?e WHERE { ?e xpath:amends xpath:xpath10 }
                        """, 14),
                new CqSpec("xml-1998-is-modeled-by-gufo-xml", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:refXml1998 xpath:modeledBy <https://hiltonroscoe.com/ns/gufo/xml#> }
                        """, 1),
                new CqSpec("host-specification-is-a-role", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:HostSpecification a gufo:Role .
                            xpath:HostSpecification rdfs:subClassOf markup:NormativePublication .
                            xpath:HostSpecification owl:disjointWith xpath:XPathImplementation .
                            FILTER NOT EXISTS { xpath:HostSpecification a gufo:Kind }
                            {
                                xpath:HostSpecification owl:equivalentClass markup:HostSpecification
                            } UNION {
                                markup:HostSpecification owl:equivalentClass xpath:HostSpecification
                            }
                        }
                        """, 1),
                new CqSpec("referenced-document-is-a-role", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:ReferencedDocument a gufo:Role .
                            xpath:NormativeReference a gufo:Role .
                            xpath:OtherReference a gufo:Role .
                            xpath:NormativeReference rdfs:subClassOf markup:NormativePublication .
                            xpath:OtherReference rdfs:subClassOf markup:NormativePublication .
                            FILTER NOT EXISTS { xpath:ReferencedDocument a gufo:Kind }
                            FILTER NOT EXISTS { xpath:NormativeReference rdfs:subClassOf xpath:ReferencedDocument }
                            FILTER NOT EXISTS { xpath:OtherReference rdfs:subClassOf xpath:ReferencedDocument }
                            {
                                xpath:ReferencedDocument owl:equivalentClass markup:ReferencedPublication
                            } UNION {
                                markup:ReferencedPublication owl:equivalentClass xpath:ReferencedDocument
                            }
                        }
                        """, 1),
                new CqSpec("recommendation-defines-the-language", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        ASK WHERE {
                            xpath:xpath10 a markup:Recommendation .
                            xpath:xpath10 markup:defines xpath:xpath10Language .
                            xpath:xpath10Language a xpath:XPathLanguage .
                            FILTER NOT EXISTS { xpath:xpath10 owl:sameAs markup:xml10FifthEdition }
                        }
                        """, 1)
        );
        OntologyLayout.check(
                List.of(
                        OntologyLayout.ont("conformance.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl"),
                        OntologyLayout.ont("conformance-abox.ttl")),
                OntologyLayout.support("data-model"),
                cqs,
                "P6");
    }
}
