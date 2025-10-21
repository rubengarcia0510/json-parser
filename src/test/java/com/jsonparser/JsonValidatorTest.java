package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonValidatorTest {
    @Test
    public void testValidateNullInput() {
        try {
            JsonValidator.validate(null);
            fail("Should throw JsonParseException for null input");
        } catch (JsonParseException e) {
            assertEquals("Input is null", e.getMessage());
        }
    }
}

