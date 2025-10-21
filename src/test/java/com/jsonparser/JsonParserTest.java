package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonParserTest {
    @Test
    public void testValidEmptyObject() throws Exception {
        assertTrue(JsonValidator.validate("{}"));
    }

    @Test
    public void testValidSimpleObject() throws Exception {
        assertTrue(JsonValidator.validate("{\"key\":\"value\"}"));
    }

    @Test
    public void testValidTypes() throws Exception {
        assertTrue(JsonValidator.validate("{\"str\":\"abc\",\"num\":123,\"bool\":true,\"null\":null}"));
    }

    @Test
    public void testValidNested() throws Exception {
        assertTrue(JsonValidator.validate("{\"arr\":[1,2,{\"x\":\"y\"}],\"obj\":{}}"));
    }

    @Test
    public void testValidArray() throws Exception {
        assertTrue(JsonValidator.validate("[1,2,3,\"a\",null,true,false]"));
    }

    @Test
    public void testInvalidExtraComma() {
        try {
            JsonValidator.validate("{\"a\":1,}\n");
            fail("Should throw exception");
        } catch (JsonParseException e) {
            // expected
        }
    }

    @Test
    public void testInvalidMissingColon() {
        try {
            JsonValidator.validate("{\"a\" 1}" );
            fail("Should throw exception");
        } catch (JsonParseException e) {
            // expected
        }
    }

    @Test
    public void testInvalidUnclosedObject() {
        try {
            JsonValidator.validate("{\"a\":1" );
            fail("Should throw exception");
        } catch (JsonParseException e) {
            // expected
        }
    }

    @Test
    public void testInvalidUnclosedArray() {
        try {
            JsonValidator.validate("[1,2,3" );
            fail("Should throw exception");
        } catch (JsonParseException e) {
            // expected
        }
    }

    @Test
    public void testInvalidGarbage() {
        try {
            JsonValidator.validate("notjson" );
            fail("Should throw exception");
        } catch (JsonParseException e) {
            // expected
        }
    }
}
