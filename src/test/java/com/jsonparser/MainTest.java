package com.jsonparser;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

public class MainTest {
    @Test
    public void testValidJson() {
        String input = "{\"key\": \"value\"}";
        int result = Main.validateInput(input);
        assertEquals(0, result);
    }

    @Test
    public void testInvalidJson() {
        String input = "{\"key\": \"value\" extra";
        int result = Main.validateInput(input);
        assertEquals(1, result);
    }

    @Test
    public void testMainRunValidJson() {
        String input = "{\"key\": \"value\"}";
        java.io.ByteArrayOutputStream outContent = new java.io.ByteArrayOutputStream();
        java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
        int result = Main.run(input, new java.io.PrintStream(outContent), new java.io.PrintStream(errContent));
        assertEquals(0, result);
        assertTrue(outContent.toString().contains("Valid JSON"));
        assertEquals("", errContent.toString());
    }

    @Test
    public void testMainRunInvalidJsonWithMockedExit() {
        String input = "{\"key\": \"value\" extra";
        System.setIn(new java.io.ByteArrayInputStream(input.getBytes()));
        java.io.ByteArrayOutputStream outContent = new java.io.ByteArrayOutputStream();
        java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(outContent));
        System.setErr(new java.io.PrintStream(errContent));
        try (MockedStatic<ExitUtil> exitMock = Mockito.mockStatic(ExitUtil.class)) {
            Main.main(new String[]{});
            exitMock.verify(() -> ExitUtil.exit(1));
            assertTrue(errContent.toString().contains("Invalid JSON"));
            assertEquals("", outContent.toString());
        }
    }

    @Test
    public void testMainMethodWithMockedExit() {
        String input = "{\"key\": \"value\"}";
        System.setIn(new java.io.ByteArrayInputStream(input.getBytes()));
        java.io.ByteArrayOutputStream outContent = new java.io.ByteArrayOutputStream();
        java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(outContent));
        System.setErr(new java.io.PrintStream(errContent));
        try (MockedStatic<ExitUtil> exitMock = Mockito.mockStatic(ExitUtil.class)) {
            Main.main(new String[]{});
            exitMock.verify(() -> ExitUtil.exit(0));
            assertTrue(outContent.toString().contains("Valid JSON"));
            assertFalse(errContent.toString().contains("Invalid JSON"));
        }
    }
}
