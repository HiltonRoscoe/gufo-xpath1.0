package com.hiltonroscoe.gufo.xpath10;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shared paths for the phase gates. */
final class OntologyLayout {

    static final String ONTOLOGY_IRI = "https://hiltonroscoe.com/ns/gufo/xpath10#";
    static final String SPEC_QUOTE = ONTOLOGY_IRI + "specQuote";
    static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    static final Path GUFO = Bundled.gufoOntology();
    static final Path MARKUP = ROOT.resolve("../gufo-markup/ontology/foundational.ttl").normalize();
    static final Path CITATION = ROOT.resolve("../gufo-citation/ontology/gufo-citation.ttl").normalize();
    static final Path MANIFEST = ont("clauses.ttl");
    static final Path COVERAGE = ont("coverage.ttl");
    static final Path GUFO_SHAPES = Bundled.gufoShapes();
    static final Path XPATH_SHAPES = shacl("xpath-shapes.ttl");

    static Path ont(String name) {
        return ROOT.resolve("ontology").resolve(name);
    }

    static Path shacl(String name) {
        return ROOT.resolve("tests/shacl").resolve(name);
    }

    static List<Path> shapes() {
        return List.of(GUFO_SHAPES, XPATH_SHAPES);
    }

    static CoverageSpec coverage(String phase) {
        return new CoverageSpec(MANIFEST, COVERAGE, null, null, phase);
    }

    /** gUFO, the markup middle ontology, the XPath spine, and each named module IRI. */
    static List<SupportOntology> support(String... locals) {
        var list = new ArrayList<SupportOntology>();
        list.add(new SupportOntology("http://purl.org/nemo/gufo#", GUFO));
        list.add(new SupportOntology("https://hiltonroscoe.com/ns/gufo/markup#", MARKUP));
        list.add(new SupportOntology("https://hiltonroscoe.com/ns/gufo/xpath10#", ont("foundational.ttl")));
        for (String local : locals) {
            list.add(new SupportOntology("https://hiltonroscoe.com/ns/gufo/xpath10#" + local, ont(local + ".ttl")));
        }
        return List.copyOf(list);
    }

    static void check(List<Path> files, List<SupportOntology> support, List<CqSpec> cqs, String phase)
            throws Exception {
        var result = new Gate(ONTOLOGY_IRI, files, support, shapes(), cqs, coverage(phase)).run();
        System.out.println(result.report());
        assertTrue(result.passed(), result.report());
    }

    private OntologyLayout() {}
}
