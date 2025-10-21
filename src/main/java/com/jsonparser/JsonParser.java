package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import com.jsonparser.tokenizer.JsonTokenStream;
import com.jsonparser.token.JsonToken;
import com.jsonparser.token.JsonTokenType;

public class JsonParser {
    private final JsonTokenStream tokenizer;
    private JsonToken currentToken;

    public JsonParser(JsonTokenStream tokenizer) {
        this.tokenizer = tokenizer;
        this.currentToken = tokenizer.nextToken();
    }

    private void next() {
        currentToken = tokenizer.nextToken();
    }

    private void expect(JsonTokenType type) throws JsonParseException {
        if (currentToken == null || currentToken.type() != type) {
            throw new JsonParseException("Expected " + type + " but found " + (currentToken == null ? "end of input" : currentToken.type()));
        }
        next();
    }

    public void parseValue() throws JsonParseException {
        if (currentToken == null) throw new JsonParseException("Empty input");
        switch (currentToken.type()) {
            case LEFT_BRACE: parseObject(); break;
            case LEFT_BRACKET: parseArray(); break;
            case STRING: next(); break;
            case NUMBER: next(); break;
            case TRUE: next(); break;
            case FALSE: next(); break;
            case NULL: next(); break;
            default: throw new JsonParseException("Unexpected token: " + currentToken.type());
        }
    }

    void parseObject() throws JsonParseException {
        expect(JsonTokenType.LEFT_BRACE);
        if (currentToken != null && currentToken.type() == JsonTokenType.RIGHT_BRACE) {
            next(); // empty object
            return;
        }
        while (true) {
            if (currentToken == null || currentToken.type() != JsonTokenType.STRING) {
                throw new JsonParseException("Expected string key in object");
            }
            next(); // key
            expect(JsonTokenType.COLON);
            parseValue();
            if (currentToken != null && currentToken.type() == JsonTokenType.COMMA) {
                next();
            } else {
                break;
            }
        }
        expect(JsonTokenType.RIGHT_BRACE);
    }

    void parseArray() throws JsonParseException {
        expect(JsonTokenType.LEFT_BRACKET);
        if (currentToken != null && currentToken.type() == JsonTokenType.RIGHT_BRACKET) {
            next(); // empty array
            return;
        }
        while (true) {
            parseValue();
            if (currentToken != null && currentToken.type() == JsonTokenType.COMMA) {
                next();
            } else {
                break;
            }
        }
        expect(JsonTokenType.RIGHT_BRACKET);
    }
}
