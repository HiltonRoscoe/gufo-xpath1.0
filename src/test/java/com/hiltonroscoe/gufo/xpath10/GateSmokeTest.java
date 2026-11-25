package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Phase 0. One class that imports gUFO and not the XPath spine. */
class GateSmokeTest {

    @Test
    void smokeTestModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("probe-is-object", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:ProbeNode rdfs:subClassOf gufo:Object }
                        """, 1),
                new CqSpec("probe-is-kind", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX gufo: <http://purl.org/nemo/gufo#>
                        ASK WHERE { xpath:ProbeNode a gufo:Kind }
                        """, 1)
        );
        var result = Gate.withGufo(
                OntologyLayout.ONTOLOGY_IRI,
                List.of(OntologyLayout.ont("smoke-test.ttl")),
                OntologyLayout.GUFO,
                List.of(OntologyLayout.GUFO_SHAPES),
                cqs,
                null).run();
        System.out.println(result.report());
        assertTrue(result.passed(), result.report());
    }
}
