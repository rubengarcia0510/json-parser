package com.jsonparser.tokenizer;

import com.jsonparser.token.JsonToken;

public interface JsonTokenStream {
    boolean hasNext();
    JsonToken nextToken();
}

