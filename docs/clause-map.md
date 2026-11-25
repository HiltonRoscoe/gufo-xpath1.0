# Clause-to-phase map

XPath 1.0, W3C Recommendation 16 November 1999.
Pinned copies: `references/REC-xpath-19991116.xml`, `references/xpath-10.html`.
Errata page: `references/REC-xpath-19991116-errata.html`.

The TR page adds a status banner dated October 2016: no further maintenance is planned. That banner is not a second edition. The 1999 HTML URI without an extension answers HTTP 300 and serves the same bytes as `xpath-10.html`, so the repository keeps one HTML pin.

## What is in force

- The normative body is the 16 November 1999 recommendation.
- Known errors dated 29 September 2000, 1 November 2001, and 2 November 2005 are erratum individuals with `xpath:inForce true`. They amend `xpath:xpath10`. The ontology states the corrected reading.
- The 29 September 2000 errata correct ancestor-or-self, one `//` expansion example, unary minus and the sign of `*` and `div`, where expression whitespace may occur, the function-name lexical bullet (QName, not NCName), four string functions on an empty second argument, floor and ceiling on the IEEE specials, relative namespace URIs, and whitespace outside the document element.
- The 1 November 2001 errata replace the infoset working-draft citation with the Information Set recommendation and replace appendix B with the node-to-item mapping.
- The 2 November 2005 errata let a host choose XML 1.0 plus Namespaces 1.0, or XML 1.1 plus Namespaces 1.1, including the expression lexer. Prefix undeclaration is admitted only under the 1.1 regime.
- `xpath:Status_2016` uses `xpath:updatesStatusOf`. It does not use `xpath:amends`.

The fetched errata HTML breaks the section 3.7 replacement sentence in the markup. The encoded rule is the one the erratum names: whitespace may be added before or after an expression token and not in the middle of one.

## How this ontology refers to XML and Namespaces

Decided before any axiom. The core modules do not import `https://hiltonroscoe.com/ns/gufo/xml#` or `https://hiltonroscoe.com/ns/gufo/xmlns#`.

| Construct | Relation | Where it is written |
|---|---|---|
| Source document, element node, attribute node, comment node, processing-instruction node, text node | Related, different identity. New IRI. No subclass of the gUFO-XML class. | Data-model module. `markup:alignsWith` only in `ontology/alignment-xml.ttl` |
| Namespace node | Not an attribute and not a namespace declaration. Elements do not share namespace nodes. | Data-model module. Negative alignment question against `xml1:Attribute` |
| CDATA section | Not a node kind. Text aligns with character data. | Alignment module names `xml1:CharacterData` and not a CDATA class |
| QName, NCName, S | Citation of the 14 January 1999 Namespaces recommendation and the 10 February 1998 XML recommendation. Local classes. The pointer is not on the class. | Expressions module. The publication individuals and `cit:citedEdition`, `cit:modeledBy`, and `cit:modeledEdition` are in `ontology/citations.ttl` |
| Expanded-name | Owned here. The namespace URI may be null. Unprefixed name tests ignore the default namespace. A relative namespace name is implementation-dependent. | Foundational and data-model modules. The Namespaces citation is the publication individual in `ontology/citations.ttl`, not a property of the class |
| XML Information Set | Non-normative correspondence. This ontology does not own item classes. | `ontology/appendices.ttl` |
| gUFO | Import | Every core module |

An element node is not inferred to be an `xml1:Element`. The document element node has a tree parent, and the XML element class is surface syntax. A source document is not inferred to be an `xml1:Document`, because the 2005 erratum allows an XML 1.1 lexical regime. gUFO-XML models the Fifth Edition, which is not the cited 1998 edition.

gUFO-XMLNS publishes `xmlns:ExpandedName`, `xmlns:QName`, and `xmlns:NCName` for the Third Edition of 8 December 2009. Subclass is rejected. Those name classes specialize `xml1:Name`, and `xmlns:ExpandedName` requires one namespace-slot individual. XPath cites the 14 January 1999 recommendation, treats a null namespace URI as the absence of `xpath:namespaceUri`, and lets a host choose Namespaces in XML 1.1.

gUFO 1.0.0 has no UFO-C categories. The recommendation, an erratum, a status update, an implementation, a host specification, and a referenced document specialize `gufo:Object`.

## Phases

| Phase | Module | Leaves |
|---|---|---|
| P0 | `ontology/smoke-test.ttl` | Gate smoke. Not a spec clause. |
| P1 | `ontology/foundational.ttl` | 1 |
| P2 | `ontology/location.ttl` | 2.0–2.5, the context partition, context position, productions 1–13, the two location errata |
| P3 | `ontology/expressions.ttl` | 3.0–3.7, the IEEE and lexer limits, productions 14–39, the two expression errata |
| P4 | `ontology/functions.ttl` | 4.0–4.4, the 27 functions, the string and number errata |
| P5 | `ontology/data-model.ttl` | Section 5, document order, string-value, adjacent text, the data-model errata |
| P6 | `ontology/conformance.ttl` | 6, appendix A, the 2001 A.2 erratum, the 2005 lexical errata, STATUS-2016 |
| P7 | `ontology/appendices.ttl` | Appendix B and the 2001 replacement of that appendix |
| Alignment | `ontology/alignment-xml.ttl` | Not a spec phase. The only import of gUFO-XML. |

Section 2 is specified before section 5, and the location module imports the data-model module. The import follows the dependency: a principal node kind is a node kind. It is not a claim that section 5 is logically prior in the recommendation's prose.

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`.

## Leaf rules

- `2.2-partition` is recorded. The five-way split is relative to a context node. The axes are encoded.
- `3.5-ieee` is recorded. The number type and the stated special cases are encoded. The IEEE operation tables are not.
- `3.7-lex` is recorded. Token classes are encoded, including the two different stars. Longest match is a lexer.
- `2.4-position`, `5-docorder`, `5.2-sv`, `5-adjacent-text`, and `FN-lang` are SHACL shapes.
- Productions are `NT-1` through `NT-39` in the order of the `prod` elements in the 1999 XML. The source identifiers are symbolic (`NT-LocationPath` and so on).
- Functions are `FN-` plus the `proto` name. There are 27.
- Appendix B is non-normative. The 2001 erratum still does not create infoset classes.

## Type / token

`xpath:Node` is a `gufo:Category`. Tree nodes are a kind of functional complex. Attribute and namespace nodes are a kind of intrinsic mode, related to an element by `xpath:qualifierOwner` and not by `xpath:treeChild`. There is no powertype: an expanded-name is a pair, not an element type. Grammar symbols are abstract individuals. A literal denotes a string value and is not a subclass of that value. The thirteen axes, the four node-type keywords, the two lexical regimes, and the twenty-seven functions are closed enumerations.
