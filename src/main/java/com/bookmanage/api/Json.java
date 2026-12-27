package com.bookmanage.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Json {

    private Json() {
    }

    public static String string(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        out.append(String.format("\\u%04x", (int) ch));
                    } else {
                        out.append(ch);
                    }
                }
            }
        }
        return out.append('"').toString();
    }

    public static String object(Map<String, String> fields) {
        StringBuilder out = new StringBuilder("{");
        boolean first = true;
        for (var entry : fields.entrySet()) {
            if (!first) {
                out.append(',');
            }
            out.append(string(entry.getKey())).append(':').append(entry.getValue());
            first = false;
        }
        return out.append('}').toString();
    }

    public static String array(List<String> items) {
        return "[" + String.join(",", items) + "]";
    }

    public static Map<String, Object> parseObject(String body) {
        Parser parser = new Parser(body);
        Map<String, Object> fields = parser.parseObject();
        parser.skipWhitespace();
        if (!parser.atEnd()) {
            throw new IllegalArgumentException("Unexpected trailing content");
        }
        return fields;
    }

    public static String string(Map<String, Object> fields, String name) {
        Object value = fields.get(name);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IllegalArgumentException(name + " must be a non-empty string");
        }
        return text;
    }

    public static int integer(Map<String, Object> fields, String name) {
        Object value = fields.get(name);
        if (!(value instanceof Long number)
                || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(name + " must be an integer");
        }
        return number.intValue();
    }

    private static final class Parser {
        private final String text;
        private int position;

        private Parser(String text) {
            this.text = text;
        }

        private Map<String, Object> parseObject() {
            skipWhitespace();
            expect('{');
            Map<String, Object> fields = new LinkedHashMap<>();
            skipWhitespace();
            if (peek() == '}') {
                position++;
                return fields;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                fields.put(key, parseValue());
                skipWhitespace();
                char next = peek();
                if (next == ',') {
                    position++;
                } else if (next == '}') {
                    position++;
                    return fields;
                } else {
                    throw error("Expected ',' or '}'");
                }
            }
        }

        private Object parseValue() {
            skipWhitespace();
            char ch = peek();
            if (ch == '"') {
                return parseString();
            }
            if (ch == '-' || (ch >= '0' && ch <= '9')) {
                return parseNumber();
            }
            if (text.startsWith("true", position)) {
                position += 4;
                return Boolean.TRUE;
            }
            if (text.startsWith("false", position)) {
                position += 5;
                return Boolean.FALSE;
            }
            if (text.startsWith("null", position)) {
                position += 4;
                return null;
            }
            throw error("Invalid JSON value");
        }

        private String parseString() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (true) {
                char ch = peek();
                if (ch == '"') {
                    position++;
                    return out.toString();
                }
                if (ch == '\\') {
                    position++;
                    char escaped = peek();
                    position++;
                    switch (escaped) {
                        case '"' -> out.append('"');
                        case '\\' -> out.append('\\');
                        case '/' -> out.append('/');
                        case 'b' -> out.append('\b');
                        case 'f' -> out.append('\f');
                        case 'n' -> out.append('\n');
                        case 'r' -> out.append('\r');
                        case 't' -> out.append('\t');
                        case 'u' -> {
                            if (position + 4 > text.length()) {
                                throw error("Invalid unicode escape");
                            }
                            out.append((char) Integer.parseInt(text.substring(position, position + 4), 16));
                            position += 4;
                        }
                        default -> throw error("Invalid escape sequence");
                    }
                } else if (ch < 0x20) {
                    throw error("Unescaped control character");
                } else {
                    out.append(ch);
                    position++;
                }
            }
        }

        private long parseNumber() {
            int start = position;
            if (peek() == '-') {
                position++;
            }
            while (!atEnd() && Character.isDigit(text.charAt(position))) {
                position++;
            }
            if (!atEnd() && text.charAt(position) == '.') {
                position++;
                while (!atEnd() && Character.isDigit(text.charAt(position))) {
                    position++;
                }
            }
            if (!atEnd() && (text.charAt(position) == 'e' || text.charAt(position) == 'E')) {
                position++;
                if (!atEnd() && (text.charAt(position) == '+' || text.charAt(position) == '-')) {
                    position++;
                }
                while (!atEnd() && Character.isDigit(text.charAt(position))) {
                    position++;
                }
            }
            try {
                return Long.parseLong(text.substring(start, position));
            } catch (NumberFormatException exception) {
                throw error("Invalid number");
            }
        }

        private void expect(char expected) {
            if (atEnd() || text.charAt(position) != expected) {
                throw error("Expected '" + expected + "'");
            }
            position++;
        }

        private void skipWhitespace() {
            while (!atEnd() && Character.isWhitespace(text.charAt(position))) {
                position++;
            }
        }

        private char peek() {
            if (atEnd()) {
                throw error("Unexpected end of JSON");
            }
            return text.charAt(position);
        }

        private boolean atEnd() {
            return position >= text.length();
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " at position " + position);
        }
    }
}
