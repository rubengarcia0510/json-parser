package com.jsonparser;


import com.jsonparser.exceptions.JsonParseException;

public class JsonParser {
    public static boolean validate(String json) throws JsonParseException {
        if (json == null) throw new JsonParseException("Input is null");
        JsonTokenizer tokenizer = new JsonTokenizer(json);
        JsonParser parser = new JsonParser(tokenizer);
        parser.parseValue();
        if (tokenizer.hasNext()) {
            throw new JsonParseException("Extra data after valid JSON");
        }
        return true;
    }

    private final JsonTokenizer tokenizer;
    private JsonToken currentToken;

    private JsonParser(JsonTokenizer tokenizer) {
        this.tokenizer = tokenizer;
        this.currentToken = tokenizer.nextToken();
    }

    private void next() {
        currentToken = tokenizer.nextToken();
    }

    private void expect(JsonTokenType type) throws JsonParseException {
        if (currentToken == null || currentToken.type != type) {
            throw new JsonParseException("Expected " + type + " but found " + (currentToken == null ? "end of input" : currentToken.type));
        }
        next();
    }

    private void parseValue() throws JsonParseException {
        if (currentToken == null) throw new JsonParseException("Empty input");
        switch (currentToken.type) {
            case LEFT_BRACE: parseObject(); break;
            case LEFT_BRACKET: parseArray(); break;
            case STRING: next(); break;
            case NUMBER: next(); break;
            case TRUE: next(); break;
            case FALSE: next(); break;
            case NULL: next(); break;
            default: throw new JsonParseException("Unexpected token: " + currentToken.type);
        }
    }

    private void parseObject() throws JsonParseException {
        expect(JsonTokenType.LEFT_BRACE);
        if (currentToken != null && currentToken.type == JsonTokenType.RIGHT_BRACE) {
            next(); // empty object
            return;
        }
        while (true) {
            if (currentToken == null || currentToken.type != JsonTokenType.STRING) {
                throw new JsonParseException("Expected string key in object");
            }
            next(); // key
            expect(JsonTokenType.COLON);
            parseValue();
            if (currentToken != null && currentToken.type == JsonTokenType.COMMA) {
                next();
            } else {
                break;
            }
        }
        expect(JsonTokenType.RIGHT_BRACE);
    }

    private void parseArray() throws JsonParseException {
        expect(JsonTokenType.LEFT_BRACKET);
        if (currentToken != null && currentToken.type == JsonTokenType.RIGHT_BRACKET) {
            next(); // empty array
            return;
        }
        while (true) {
            parseValue();
            if (currentToken != null && currentToken.type == JsonTokenType.COMMA) {
                next();
            } else {
                break;
            }
        }
        expect(JsonTokenType.RIGHT_BRACKET);
    }
}

enum JsonTokenType {
    LEFT_BRACE, RIGHT_BRACE, LEFT_BRACKET, RIGHT_BRACKET,
    COLON, COMMA, STRING, NUMBER, TRUE, FALSE, NULL
}

class JsonToken {
    public final JsonTokenType type;
    public final String value;
    public JsonToken(JsonTokenType type, String value) {
        this.type = type;
        this.value = value;
    }
}

class JsonTokenizer {
    private final String input;
    private int pos;
    private final int len;

    public JsonTokenizer(String input) {
        this.input = input;
        this.len = input.length();
        this.pos = 0;
    }

    private void skipWhitespace() {
        while (pos < len && Character.isWhitespace(input.charAt(pos))) pos++;
    }

    public boolean hasNext() {
        skipWhitespace();
        return pos < len;
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public JsonToken nextToken() {
        skipWhitespace();
        if (pos >= len) return null;
        char c = input.charAt(pos);
        switch (c) {
            case '{': pos++; return new JsonToken(JsonTokenType.LEFT_BRACE, "{");
            case '}': pos++; return new JsonToken(JsonTokenType.RIGHT_BRACE, "}");
            case '[': pos++; return new JsonToken(JsonTokenType.LEFT_BRACKET, "[");
            case ']': pos++; return new JsonToken(JsonTokenType.RIGHT_BRACKET, "]");
            case ':': pos++; return new JsonToken(JsonTokenType.COLON, ":");
            case ',': pos++; return new JsonToken(JsonTokenType.COMMA, ",");
            case '"': return stringToken();
            default:
                if (isDigit(c) || c == '-') return numberToken();
                if (input.startsWith("true", pos)) { pos += 4; return new JsonToken(JsonTokenType.TRUE, "true"); }
                if (input.startsWith("false", pos)) { pos += 5; return new JsonToken(JsonTokenType.FALSE, "false"); }
                if (input.startsWith("null", pos)) { pos += 4; return new JsonToken(JsonTokenType.NULL, "null"); }
                throw new JsonParseException("Unexpected character: " + c + " at position " + pos);
        }
    }

    private JsonToken numberToken() {
        int start = pos;
        if (input.charAt(pos) == '-') pos++;
        while (pos < len && isDigit(input.charAt(pos))) pos++;
        if (pos < len && input.charAt(pos) == '.') {
            pos++;
            while (pos < len && isDigit(input.charAt(pos))) pos++;
        }
        if (pos < len && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
            pos++;
            if (pos < len && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) pos++;
            while (pos < len && isDigit(input.charAt(pos))) pos++;
        }
        String num = input.substring(start, pos);
        return new JsonToken(JsonTokenType.NUMBER, num);
    }

    private JsonToken stringToken() {
        pos++; // skip initial quote
        StringBuilder sb = new StringBuilder();
        while (pos < len) {
            char c = input.charAt(pos);
            if (c == '"') {
                pos++;
                return new JsonToken(JsonTokenType.STRING, sb.toString());
            }
            if (c == '\\') {
                pos++;
                if (pos < len) {
                    char esc = input.charAt(pos);
                    sb.append(esc); // minimal escape handling
                }
            } else {
                sb.append(c);
            }
            pos++;
        }
        throw new JsonParseException("Unterminated string");
    }
}
