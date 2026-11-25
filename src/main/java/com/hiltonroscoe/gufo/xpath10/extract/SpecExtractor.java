package com.hiltonroscoe.gufo.xpath10.extract;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * Writes a plain-text reading copy of the pinned recommendation and errata.
 * The XML parser is given an empty external DTD so the xmlspec DTD is never
 * fetched. The result is gitignored under {@code extracted/}.
 */
public final class SpecExtractor {

    private static final Pattern TAG = Pattern.compile("<[^>]+>");
    private static final Pattern COMMENT = Pattern.compile("(?s)<!--.*?-->");

    private SpecExtractor() {}

    public static void extract(Path root) throws IOException, XMLStreamException {
        var outDir = root.resolve("extracted");
        Files.createDirectories(outDir);
        extractXml(root.resolve("references/REC-xpath-19991116.xml"), outDir.resolve("REC-xpath-19991116.txt"));
        extractHtml(root.resolve("references/xpath-10.html"), outDir.resolve("xpath-10.txt"));
        extractHtml(root.resolve("references/REC-xpath-19991116-errata.html"),
                outDir.resolve("REC-xpath-19991116-errata.txt"));
    }

    static void extractXml(Path xml, Path out) throws IOException, XMLStreamException {
        var factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, true);
        factory.setXMLResolver((publicID, systemID, baseURI, namespace) -> new StringReader(""));
        var text = new StringBuilder();
        try (var in = Files.newInputStream(xml)) {
            var reader = factory.createXMLStreamReader(in);
            while (reader.hasNext()) {
                int event = reader.next();
                if (event == XMLStreamConstants.CHARACTERS || event == XMLStreamConstants.CDATA) {
                    text.append(reader.getText());
                }
            }
            reader.close();
        }
        Files.writeString(out, text.toString(), StandardCharsets.UTF_8);
    }

    static void extractHtml(Path html, Path out) throws IOException {
        var raw = Files.readString(html, StandardCharsets.UTF_8);
        var stripped = TAG.matcher(COMMENT.matcher(raw).replaceAll(" ")).replaceAll(" ");
        Files.writeString(out, stripped, StandardCharsets.UTF_8);
    }
}
