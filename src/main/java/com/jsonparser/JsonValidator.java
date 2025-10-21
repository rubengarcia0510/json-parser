package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import com.jsonparser.tokenizer.JsonTokenStream;
import com.jsonparser.tokenizer.JsonTokenizer;

public class JsonValidator {
    public static boolean validate(String json) throws JsonParseException {
        if (json == null) throw new JsonParseException("Input is null");
        JsonTokenStream tokenizer = new JsonTokenizer(json);
        JsonParser parser = new JsonParser(tokenizer);
        parser.parseValue();
        if (tokenizer.hasNext()) {
            throw new JsonParseException("Extra data after valid JSON");
        }
        return true;
    }
}

