package de.rashid.umlcraft.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.model.UmlRelation;

public class JsonDiagramStorage {

    // Speichert das Diagramm UTF-8-kodiert als lesbares JSON
    public void save(Diagram diagram, Path file) throws IOException {
        if (diagram == null || file == null) {
            throw new IllegalArgumentException("Diagramm und Dateipfad dürfen nicht null sein.");
        }
        Files.writeString(file, toJson(diagram), StandardCharsets.UTF_8);
    }

    // Lädt ein Diagramm aus einer JSON-Datei
    public Diagram load(Path file) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("Dateipfad darf nicht null sein.");
        }
        String json = Files.readString(file, StandardCharsets.UTF_8);
        return fromJson(json);
    }

    public String toJson(Diagram diagram) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"version\": \"1.0\",\n");
        sb.append("  \"title\": \"").append(escape(diagram.getTitle())).append("\",\n");

        // Klassenliste schreiben
        sb.append("  \"classes\": [\n");
        List<UmlClass> classes = diagram.getClasses();
        for (int i = 0; i < classes.size(); i++) {
            UmlClass c = classes.get(i);
            sb.append("    {\n");
            sb.append("      \"id\": \"").append(escape(c.getId())).append("\",\n");
            sb.append("      \"name\": \"").append(escape(c.getName())).append("\",\n");
            sb.append("      \"x\": ").append(c.getX()).append(",\n");
            sb.append("      \"y\": ").append(c.getY()).append(",\n");
            sb.append("      \"attributes\": ").append(stringListToJson(c.getAttributes())).append(",\n");
            sb.append("      \"methods\": ").append(stringListToJson(c.getMethods())).append("\n");
            sb.append("    }").append(i < classes.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ],\n");

        // Beziehungsliste schreiben
        sb.append("  \"relations\": [\n");
        List<UmlRelation> relations = diagram.getRelations();
        for (int i = 0; i < relations.size(); i++) {
            UmlRelation r = relations.get(i);
            sb.append("    {\n");
            sb.append("      \"id\": \"").append(escape(r.getId())).append("\",\n");
            sb.append("      \"sourceClassId\": \"").append(escape(r.getSourceClassId())).append("\",\n");
            sb.append("      \"targetClassId\": \"").append(escape(r.getTargetClassId())).append("\",\n");
            sb.append("      \"type\": \"").append(r.getType().name()).append("\",\n");
            sb.append("      \"sourceMultiplicity\": \"").append(escape(r.getSourceMultiplicity())).append("\",\n");
            sb.append("      \"targetMultiplicity\": \"").append(escape(r.getTargetMultiplicity())).append("\",\n");
            sb.append("      \"label\": \"").append(escape(r.getLabel())).append("\"\n");
            sb.append("    }").append(i < relations.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    public Diagram fromJson(String json) throws IOException {
        try {
            Object parsed = new SimpleJsonParser(json).parse();
            if (!(parsed instanceof Map<?, ?>)) {
                throw new IOException("JSON-Wurzel muss ein Objekt sein.");
            }
            Map<String, Object> root = (Map<String, Object>) parsed;
            String title = requireString(root, "title");
            Diagram diagram = new Diagram(title);

            List<Object> rawClasses = (List<Object>) root.get("classes");
            if (rawClasses != null) {
                for (Object item : rawClasses) {
                    Map<String, Object> map = (Map<String, Object>) item;
                    String id = requireString(map, "id");
                    String name = requireString(map, "name");
                    int x = requireInt(map, "x");
                    int y = requireInt(map, "y");
                    UmlClass umlClass = new UmlClass(id, name, x, y);

                    List<Object> attrs = (List<Object>) map.get("attributes");
                    if (attrs != null) {
                        for (Object a : attrs) {
                            umlClass.addAttribute((String) a);
                        }
                    }
                    List<Object> methods = (List<Object>) map.get("methods");
                    if (methods != null) {
                        for (Object m : methods) {
                            umlClass.addMethod((String) m);
                        }
                    }
                    diagram.addClass(umlClass);
                }
            }

            List<Object> rawRelations = (List<Object>) root.get("relations");
            if (rawRelations != null) {
                for (Object item : rawRelations) {
                    Map<String, Object> map = (Map<String, Object>) item;
                    String id = requireString(map, "id");
                    String srcId = requireString(map, "sourceClassId");
                    String tgtId = requireString(map, "targetClassId");
                    RelationType type = RelationType.valueOf(requireString(map, "type"));
                    String srcMult = optionalString(map, "sourceMultiplicity");
                    String tgtMult = optionalString(map, "targetMultiplicity");
                    String label = optionalString(map, "label");
                    diagram.addRelation(new UmlRelation(id, srcId, tgtId, type, srcMult, tgtMult, label));
                }
            }
            return diagram;
        } catch (IOException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IOException("Ungültiges Diagramm-JSON: " + e.getMessage(), e);
        }
    }

    private String stringListToJson(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("\"").append(escape(items.get(i))).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    // Schützt Sonderzeichen wie " oder \ beim Schreiben in JSON
    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    private String requireString(Map<String, Object> map, String key) throws IOException {
        Object value = map.get(key);
        if (!(value instanceof String s)) {
            throw new IOException("Feld '" + key + "' fehlt oder ist kein Text.");
        }
        return s;
    }

    private String optionalString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return (value instanceof String s) ? s : "";
    }

    private int requireInt(Map<String, Object> map, String key) throws IOException {
        Object value = map.get(key);
        if (!(value instanceof Number n)) {
            throw new IOException("Feld '" + key + "' fehlt oder ist keine Zahl.");
        }
        return n.intValue();
    }

    // Kleiner eigener JSON-Parser (ohne externe Bibliothek)
    private static class SimpleJsonParser {
        private final String input;
        private int pos = 0;

        SimpleJsonParser(String input) {
            this.input = (input == null) ? "" : input;
        }

        Object parse() throws IOException {
            skipWhitespace();
            Object value = parseValue();
            skipWhitespace();
            if (pos != input.length()) {
                throw new IOException("Unerwartete Zeichen am Ende des JSON.");
            }
            return value;
        }

        private Object parseValue() throws IOException {
            skipWhitespace();
            if (pos >= input.length()) {
                throw new IOException("Unerwartetes Ende der JSON-Datei.");
            }
            char ch = input.charAt(pos);
            if (ch == '{') return parseObject();
            if (ch == '[') return parseArray();
            if (ch == '"') return parseString();
            if (ch == '-' || Character.isDigit(ch)) return parseNumber();
            if (input.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (input.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (input.startsWith("null", pos)) { pos += 4; return null; }
            throw new IOException("Ungültiges Zeichen an Position " + pos + ": " + ch);
        }

        private Map<String, Object> parseObject() throws IOException {
            pos++; // '{'
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object val = parseValue();
                map.put(key, val);
                skipWhitespace();
                if (peek('}')) {
                    pos++;
                    return map;
                }
                expect(',');
            }
        }

        private List<Object> parseArray() throws IOException {
            pos++; // '['
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                if (peek(']')) {
                    pos++;
                    return list;
                }
                expect(',');
            }
        }

        private String parseString() throws IOException {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < input.length()) {
                char ch = input.charAt(pos++);
                if (ch == '"') {
                    return sb.toString();
                }
                if (ch == '\\') {
                    if (pos >= input.length()) {
                        throw new IOException("Unvollständige Escape-Sequenz.");
                    }
                    char esc = input.charAt(pos++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        default -> throw new IOException("Unbekannte Escape-Sequenz: \\" + esc);
                    }
                } else {
                    sb.append(ch);
                }
            }
            throw new IOException("Nicht geschlossener String im JSON.");
        }

        private Number parseNumber() throws IOException {
            int start = pos;
            if (input.charAt(pos) == '-') pos++;
            while (pos < input.length() && Character.isDigit(input.charAt(pos))) pos++;
            String numStr = input.substring(start, pos);
            try {
                return Integer.parseInt(numStr);
            } catch (NumberFormatException e) {
                throw new IOException("Ungültige Zahl: " + numStr, e);
            }
        }

        private void skipWhitespace() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }

        private boolean peek(char expected) {
            return pos < input.length() && input.charAt(pos) == expected;
        }

        private void expect(char expected) throws IOException {
            if (pos >= input.length() || input.charAt(pos) != expected) {
                throw new IOException("Erwartet '" + expected + "' an Position " + pos);
            }
            pos++;
        }
    }
}