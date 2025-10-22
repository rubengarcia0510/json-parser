package com.jsonparser.token;

public enum JsonTokenType {
    LEFT_BRACE, RIGHT_BRACE, LEFT_BRACKET, RIGHT_BRACKET,
    COLON, COMMA, STRING, NUMBER, TRUE, FALSE, NULL,
    EXTRA // Token para datos extra no válidos
}
