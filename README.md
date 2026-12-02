# gUFO-XPath 1.0

An OWL 2 DL model of the XPath 1.0 language. The domain is the recommendation: location paths, expressions, the core function library, and the data-model tree. A concrete expression or tree is an individual of those classes. This ontology is not an XPath evaluator and not a document validator.

## Edition

W3C Recommendation 16 November 1999.
Pinned copies: `references/REC-xpath-19991116.xml`, `references/xpath-10.html`, `references/REC-xpath-19991116-errata.html`.

`references/xpath-10.html` is the same recommendation body plus the October 2016 status update. The extensionless 1999 HTML URI answers 300 and content-negotiates to that same page, so it is not stored a second time. Errata are not folded into either file. They are `references/REC-xpath-19991116-errata.html`.

The in-force text is the 1999 recommendation as corrected by the known errors through 2 November 2005. The errata page does not withhold those corrections pending a Call for Review. The October 2016 status update ends maintenance. It does not change the language and it does not reject the errata.

Namespace: `https://hiltonroscoe.com/ns/gufo/xpath10#`. Turtle prefix: `xpath`.

## XML and Namespaces

Core modules import gUFO only. They do not import `https://hiltonroscoe.com/ns/gufo/xml#` or `https://hiltonroscoe.com/ns/gufo/xmlns#`, and no XPath class is a subclass of an XML class.

XPath owns the section 5 data model. The XML Information Set is a non-normative mapping in appendix B. This ontology does not own infoset item classes.

The recommendation cites XML 1.0 of 10 February 1998 and Namespaces in XML of 14 January 1999. gUFO-XML models the Fifth Edition. gUFO-XMLNS models Namespaces in XML 1.0 Third Edition (8 December 2009) and publishes `xmlns:ExpandedName`, `xmlns:QName`, and `xmlns:NCName`. Those stay citations. `ontology/citations.ttl` is the only module that imports `https://hiltonroscoe.com/ns/gufo/citation#` (`cit`). A referenced publication carries `cit:citedEdition` and `cit:modeledBy` the ontology document; that document carries `cit:modeledEdition`. The reasoned spine does not import the vocabulary, and the three properties are not redeclared here. The xmlns name classes specialize an XML 1.0 name, and the xmlns expanded-name requires a namespace-slot individual. An XPath expanded-name may omit the namespace URI, and the 2005 erratum lets a host use the 1.1 lexical rules. QName, NCName, and the XML whitespace production S are local classes.

`ontology/alignment-xml.ttl` is the only file that imports gUFO-XML. It asserts `markup:alignsWith` and nothing that would copy XML surface-syntax constraints onto XPath nodes. A namespace node is not an attribute. An element node is not an element. A source document is not an XML 1.0 document, because a host may choose the XML 1.1 lexical regime.

## Gate

The gate is `com.hiltonroscoe.gufo:gufo-harness` 0.1.0-SNAPSHOT. Install the sibling `gufo-coverage` repository, then `gufo-harness`, before `.\mvnw.cmd test`. This repository does not vendor gUFO. Coverage terms are `https://hiltonroscoe.com/ns/gufo/coverage#` (`cov`). Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the coverage vocabulary.

OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, competency questions, and a coverage entry for every leaf in `ontology/clauses.ttl`. Three leaves are recorded because OWL 2 DL cannot state them: the context-relative five-way partition (`2.2-partition`), the IEEE 754 operation tables (`3.5-ieee`), and the longest-match lexer (`3.7-lex`). Context position, document order, string-value concatenation, adjacent text, and `lang()` inheritance are SHACL shapes.

```
.\mvnw.cmd test
```

or `ci\gate.ps1`.

Definitions in the Turtle are original wording. `xpath:specQuote` is declared and unused.

Section 2 is written after section 5 in the import graph. An axis's principal node kind is a node kind, so the location module imports the data-model module. The clause map records that inversion.

## Event-B

State changes in the recommendation are Camille developments under `eventb/`. Each development is one context, one abstract machine, and one concrete machine that adds a flag. The shape follows the XML 1.0 developments: the abstract event changes a phase, and the concrete event records that phase with a Boolean flag and a gluing invariant. The registry is `eventb/xpath-eventb-coverage.ttl`. It imports only `https://hiltonroscoe.com/ns/gufo/eventb-coverage#`. The reasoned modules do not import that vocabulary. `eventb / rodin` translates the Camille text and discharges the proof obligations. It is not a required check. `gate / gate` remains the required check.

## Repository structure

```
references/                     XPath 1.0 XML, the TR HTML page, and the errata page
extracted/                      Extracted text (gitignored; SpecExtractor regenerates it)
ontology/
  smoke-test.ttl                Phase 0 smoke test
  foundational.ttl              Phase 1 spine, and foundational-abox.ttl
  location.ttl                  Phase 2, and location-abox.ttl
  expressions.ttl               Phase 3, and expressions-abox.ttl
  functions.ttl                 Phase 4, and functions-abox.ttl
  data-model.ttl                Phase 5, and data-model-abox.ttl
  conformance.ttl               Phase 6, and conformance-abox.ttl
  appendices.ttl                Phase 7, and appendices-abox.ttl
  alignment-xml.ttl             markup:alignsWith only, and alignment-xml-abox.ttl
  citations.ttl                 Citation records. The only import of the citation vocabulary
  clauses.ttl                   Leaf manifest
  coverage.ttl                  Coverage registry
cq/                             One competency-question catalog per phase, plus alignment and citations
tests/shacl/xpath-shapes.ttl    Context position, document order, string-value, adjacent text, and lang()
docs/clause-map.md              Clause-to-phase map
eventb/                         Camille developments and xpath-eventb-coverage.ttl
.github/workflows/eventb.yml    Optional Rodin proof. Not a required check
skills/ontology-inconsistency-triage/   Inconsistency triage skill
ci/gate.ps1                     Gate runner
src/main/java/com/hiltonroscoe/gufo/xpath10/   SpecExtractor
src/test/java/com/hiltonroscoe/gufo/xpath10/   Phase, alignment, pin, smoke, and integration tests
pom.xml, mvnw, mvnw.cmd         Maven build
```

## CI

GitHub Actions runs the same gate on every pull request and push to `main` (`gate / gate` is the required check). Local: `.\ci\gate.ps1` — identical to what CI runs. `ci\upstream.lock` pins this repository's upstreams; `ci\sync-deps.ps1` syncs local siblings to the pins.
