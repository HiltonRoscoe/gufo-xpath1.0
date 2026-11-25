package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 2. Axes, the ancestor-or-self erratum, and the // expansion.
 * The catalog is {@code cq/location-cq.ttl}. The CqSpec list below is the executable form.
 */
class LocationGateTest {

    @Test
    void locationModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("thirteen-axes", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        SELECT ?a WHERE { ?a a xpath:Axis }
                        """, 13),
                new CqSpec("ancestor-or-self-includes-root", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:axisAncestorOrSelf xpath:includesRoot true }
                        """, 1),
                new CqSpec("ancestor-does-not-include-root", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:axisAncestor xpath:includesRoot true }
                        """, 0),
                new CqSpec("parent-is-reverse", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:axisParent xpath:direction xpath:reverse }
                        """, 1),
                new CqSpec("slash-slash-expands", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exSlashSlash xpath:expandsTo xpath:exExpandedSlash }
                        """, 1),
                new CqSpec("slash-slash-is-not-descendant", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        ASK WHERE { xpath:exSlashSlash owl:sameAs xpath:exDescendantOnly }
                        """, 0),
                new CqSpec("unprefixed-ignores-default-namespace", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exUnprefixed xpath:namespaceUri "http://example.com/ns" }
                        """, 0)
        );
        OntologyLayout.check(
                List.of(
                        OntologyLayout.ont("location.ttl"),
                        OntologyLayout.ont("foundational-abox.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl"),
                        OntologyLayout.ont("location-abox.ttl")),
                OntologyLayout.support("data-model"),
                cqs,
                "P2");
    }
}
