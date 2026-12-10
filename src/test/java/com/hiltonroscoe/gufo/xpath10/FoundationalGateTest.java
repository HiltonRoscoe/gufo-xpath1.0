package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 1. Spine, four value types, and the null namespace URI.
 * The catalog is {@code cq/foundational-cq.ttl}. The CqSpec list below is the executable form.
 */
class FoundationalGateTest {

    @Test
    void foundationalModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("node-is-category", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        ASK WHERE { xpath:Node a gufo:Category }
                        """, 1),
                CqSpec.inconsistency("node-is-not-a-kind", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        xpath:Node a gufo:Kind .
                        """),
                new CqSpec("values-are-disjoint", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        ASK WHERE {
                            xpath:BooleanValue owl:disjointWith xpath:NodeSet .
                            xpath:StringValue owl:disjointWith xpath:NumberValue .
                        }
                        """, 1),
                new CqSpec("node-set-is-not-a-sequence", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE {
                            xpath:exNodeSet a xpath:NodeSet .
                            FILTER NOT EXISTS { xpath:exNodeSet a xpath:OrderedSequence }
                        }
                        """, 1),
                CqSpec.inconsistency("unprefixed-name-has-null-uri", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:namespaceUri a owl:DatatypeProperty .
                        xpath:exUnprefixed xpath:namespaceUri "" .
                        """),
                CqSpec.inconsistency("nan-is-not-equal-to-itself", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:numericEqual a owl:ObjectProperty .
                        xpath:nan xpath:numericEqual xpath:nan .
                        """),
                new CqSpec("signed-zeros-differ", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        ASK WHERE { xpath:negativeZero owl:differentFrom xpath:positiveZero }
                        """, 1),
                new CqSpec("one-equals-itself", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:positiveOne xpath:numericEqual xpath:positiveOne }
                        """, 1),
                new CqSpec("language-is-abstract-not-a-kind", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:XPathLanguage a gufo:AbstractIndividualType .
                            xpath:XPathLanguage rdfs:subClassOf markup:FormalLanguage .
                            FILTER NOT EXISTS { xpath:XPathLanguage a gufo:Kind }
                        }
                        """, 1),
                new CqSpec("evaluation-error-is-a-violation", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:EvaluationError rdfs:subClassOf markup:Violation .
                            xpath:EvaluationError a gufo:SituationType .
                        }
                        """, 1)
        );
        OntologyLayout.check(
                List.of(OntologyLayout.ont("foundational.ttl"), OntologyLayout.ont("foundational-abox.ttl")),
                OntologyLayout.support(),
                cqs,
                "P1");
    }
}
