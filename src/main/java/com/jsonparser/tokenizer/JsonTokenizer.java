package com.jsonparser.tokenizer;

import com.jsonparser.token.JsonToken;
import com.jsonparser.token.JsonTokenType;
import com.jsonparser.exceptions.JsonParseException;

public class JsonTokenizer implements JsonTokenStream {
    private final String input;
    private int pos;
    private final int len;

    public JsonTokenizer(String input) {
        this.input = input;
        this.pos = 0;
        this.len = input.length();
    }

    private void skipWhitespace() {
        while (pos < len && Character.isWhitespace(input.charAt(pos))) pos++;
    }

    @Override
    public boolean hasNext() {
        return pos < len;
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    @Override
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
                // En vez de lanzar excepción, devolver token EXTRA
                pos++;
                return new JsonToken(JsonTokenType.EXTRA, String.valueOf(c));
        }
    }

    private JsonToken numberToken() {
        int start = pos;
        boolean firstDash = false;
        if (input.charAt(pos) == '-') {
            firstDash = true;
            pos++;
        }
        while (pos < len && isDigit(input.charAt(pos))) pos++;
        if (pos < len && input.charAt(pos) == '-') {
            throw new JsonParseException("Unexpected character '-' after '-' in number at position " + pos);
        }
        if (pos < len && input.charAt(pos) == '.') {
            pos++;
            int decimalStart = pos;
            while (pos < len && isDigit(input.charAt(pos))) pos++;
            // Si no hay dígitos después del punto, lanzar excepción
            if (decimalStart == pos) {
                throw new JsonParseException("Expected digits after decimal point at position " + decimalStart);
            }
        }
        if (pos < len && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
            pos++;
            if (pos < len && (input.charAt(pos) == '+' || input.charAt(pos) == '-')) pos++;
            int expStart = pos;
            while (pos < len && isDigit(input.charAt(pos))) pos++;
            // Si no hay dígitos después de 'e', 'E', '+', o '-', lanzar excepción
            if (expStart == pos) {
                throw new JsonParseException("Expected digits after exponent at position " + expStart);
            }
        }
        String num = input.substring(start, pos);
        return new JsonToken(JsonTokenType.NUMBER, num);
    }

    private JsonToken stringToken() {
        pos++; // skip initial quote
        var sb = new StringBuilder();
        while (pos < len) {
            var c = input.charAt(pos);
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
