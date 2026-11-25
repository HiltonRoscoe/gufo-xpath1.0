package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 4. The twenty-seven core functions and the string and number errata.
 * The catalog is {@code cq/functions-cq.ttl}. The CqSpec list below is the executable form.
 */
class FunctionsGateTest {

    @Test
    void functionsModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("twenty-seven-functions", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        SELECT ?f WHERE { ?f a xpath:CoreFunction }
                        """, 27),
                new CqSpec("implementation-supports-core", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exImpl xpath:supportsLibrary xpath:coreLibrary }
                        """, 1),
                new CqSpec("boolean-of-nan-is-false", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exBoolNan xpath:hasResult xpath:boolFalse }
                        """, 1),
                new CqSpec("boolean-of-one-is-true", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exBoolOne xpath:hasResult xpath:boolTrue }
                        """, 1),
                new CqSpec("node-sets-equal-by-string-value", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exSetOtherHi xpath:nodeSetEqual xpath:exSetHi }
                        """, 1),
                new CqSpec("equal-node-sets-are-not-the-same-node", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        ASK WHERE { xpath:exTextHi owl:sameAs xpath:exOtherHi }
                        """, 0),
                new CqSpec("empty-second-argument-starts-with", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exStartsEmpty xpath:hasResult xpath:boolTrue }
                        """, 1),
                new CqSpec("round-half-toward-positive", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exRoundHalf xpath:hasResult xpath:positiveOne }
                        """, 1),
                new CqSpec("floor-small-positive-is-positive-zero", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exFloorSmall xpath:hasResult xpath:positiveZero }
                        """, 1)
        );
        OntologyLayout.check(
                List.of(
                        OntologyLayout.ont("functions.ttl"),
                        OntologyLayout.ont("foundational-abox.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl"),
                        OntologyLayout.ont("functions-abox.ttl")),
                OntologyLayout.support("data-model", "location", "expressions"),
                cqs,
                "P4");
    }
}
