package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class JsonValidatorTest {
    @Test
    public void testValidateNullInput() {
        JsonParseException exception = assertThrows(JsonParseException.class, () -> {
            JsonValidator.validate(null);
        });
        assertEquals("Input is null", exception.getMessage());
    }

    @Test
    public void testExtraDataAfterValidJson() {
        String json = "{\"key\": \"value\"} extra";
        assertThrows(JsonParseException.class, () -> {
            JsonValidator.validate(json);
        });
    }
}
