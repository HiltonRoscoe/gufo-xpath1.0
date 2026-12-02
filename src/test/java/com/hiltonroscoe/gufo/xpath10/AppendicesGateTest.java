package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 7. The non-normative infoset mapping does not own infoset items.
 * The catalog is {@code cq/appendices-cq.ttl}. The CqSpec list below is the executable form.
 */
class AppendicesGateTest {

    @Test
    void appendicesModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("root-corresponds-to-document-item", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE {
                            xpath:corrRoot xpath:producesNode true .
                            xpath:corrRoot xpath:itemKind "document information item" .
                        }
                        """, 1),
                CqSpec.inconsistency("dtd-item-produces-no-node", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        xpath:producesNode a owl:DatatypeProperty .
                        xpath:corrDtd xpath:producesNode true .
                        """),
                new CqSpec("correspondence-is-abstract", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:InfosetCorrespondence rdfs:subClassOf gufo:AbstractIndividual }
                        """, 1)
        );
        OntologyLayout.check(
                List.of(
                        OntologyLayout.ont("appendices.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl"),
                        OntologyLayout.ont("appendices-abox.ttl")),
                OntologyLayout.support("data-model"),
                cqs,
                "P7");
    }
}
