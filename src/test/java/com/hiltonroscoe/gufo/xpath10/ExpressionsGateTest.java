package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Phase 3. Expression inclusion, tokens, and the 3.5 and 3.7 errata.
 * The catalog is {@code cq/expressions-cq.ttl}. The CqSpec list below is the executable form.
 */
class ExpressionsGateTest {

    @Test
    void expressionsModulePassesGate() throws Exception {
        var cqs = List.of(
                new CqSpec("primary-is-expr", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:PrimaryExpr rdfs:subClassOf* xpath:Expr }
                        """, 1),
                new CqSpec("location-path-is-path-expr", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:LocationPath rdfs:subClassOf xpath:PathExpr }
                        """, 1),
                new CqSpec("filter-is-not-a-location-path", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                        ASK WHERE { xpath:FilterExpr rdfs:subClassOf xpath:LocationPath }
                        """, 0),
                new CqSpec("literal-denotes-a-string", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exLiteralHi xpath:denotes xpath:exStringHi }
                        """, 1),
                new CqSpec("literal-is-not-a-string-value", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exLiteralHi a xpath:StringValue }
                        """, 0),
                new CqSpec("stars-differ", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        PREFIX owl: <http://www.w3.org/2002/07/owl#>
                        ASK WHERE { xpath:exStarOp owl:sameAs xpath:exStarWildcard }
                        """, 0),
                new CqSpec("prefixed-function-name-is-qname", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exPrefixedFn a xpath:QName }
                        """, 1),
                new CqSpec("prefixed-function-name-is-not-ncname", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exPrefixedFn a xpath:NCName }
                        """, 0),
                new CqSpec("negation-of-zero-is-negative-zero", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exNegateZero xpath:hasResult xpath:negativeZero }
                        """, 1),
                new CqSpec("negation-of-zero-is-not-positive-zero", """
                        PREFIX xpath: <https://hiltonroscoe.com/ns/gufo/xpath10#>
                        ASK WHERE { xpath:exNegateZero xpath:hasResult xpath:positiveZero }
                        """, 0)
        );
        OntologyLayout.check(
                List.of(
                        OntologyLayout.ont("expressions.ttl"),
                        OntologyLayout.ont("foundational-abox.ttl"),
                        OntologyLayout.ont("data-model-abox.ttl"),
                        OntologyLayout.ont("expressions-abox.ttl")),
                OntologyLayout.support("data-model", "location"),
                cqs,
                "P3");
    }
}
