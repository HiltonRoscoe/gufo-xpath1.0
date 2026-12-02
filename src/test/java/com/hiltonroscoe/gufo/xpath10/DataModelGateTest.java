package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 5. The seven node kinds and the sample tree.
 * The catalog is {@code cq/data-model-cq.ttl}. The CqSpec list below is the executable form.
 */
class DataModelGateTest {

    @Test
    void dataModelModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("tree-node-is-complex", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:TreeNode rdfs:subClassOf gufo:FunctionalComplex }
                        """, 1),
                new CqSpec("qualifier-is-mode", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:QualifierNode rdfs:subClassOf gufo:IntrinsicMode }
                        """, 1),
                new CqSpec("document-element-has-parent", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exRoot xpath:treeChild xpath:exDoc }
                        """, 1),
                CqSpec.disjoint(
                        "namespace-node-is-not-attribute",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#NamespaceNode",
                        "https://hiltonroscoe.com/ns/gufo/xpath10#AttributeNode"),
                CqSpec.inconsistency("exterior-whitespace-is-not-text", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        xpath:exExterior a xpath:TextNode .
                        """),
                CqSpec.inconsistency("text-is-not-exterior", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        xpath:exTextHi a xpath:ExteriorCharacterData .
                        """),
                CqSpec.inconsistency("undeclaration-only-under-names-1-1", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:admittedUnder a owl:ObjectProperty .
                        xpath:exUndeclare xpath:admittedUnder xpath:regimeXml10 .
                        """),
                CqSpec.inconsistency("source-is-not-a-node", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        xpath:exSource a xpath:Node .
                        """),
                new CqSpec("qualifier-string-value-is-a-quality", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:QualifierStringValue a gufo:Kind .
                            xpath:QualifierStringValue rdfs:subClassOf gufo:Quality .
                            xpath:isStringValueOf rdfs:subPropertyOf gufo:inheresIn .
                            xpath:qualifierOwner rdfs:subPropertyOf gufo:inheresIn .
                        }
                        """, 1),
                new CqSpec("erratum-is-not-a-kind", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:Erratum a gufo:SubKind .
                            xpath:Erratum rdfs:subClassOf markup:Erratum .
                            FILTER NOT EXISTS { xpath:Erratum a gufo:Kind }
                        }
                        """, 1),
                new CqSpec("recommendation-specializes-markup", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX markup: <https://hiltonroscoe.com/ns/gufo/markup#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE {
                            xpath:Recommendation a gufo:SubKind .
                            xpath:Recommendation rdfs:subClassOf markup:Recommendation .
                            FILTER NOT EXISTS { xpath:Recommendation a gufo:Kind }
                        }
                        """, 1)
        );
        OntologyLayout.check(
                List.of(
                        OntologyLayout.ont("data-model.ttl"),
                        OntologyLayout.ont("foundational-abox.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl")),
                OntologyLayout.support(),
                cqs,
                "P5");
    }
}
