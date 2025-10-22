package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;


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

    @Test(expected = JsonParseException.class)
    public void testExtraDataAfterValidJson() throws Exception {
        String json = "{\"key\": \"value\"} extra";
        JsonValidator.validate(json);
    }

}
