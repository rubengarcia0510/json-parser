package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {
    public static int validateInput(String input) {
        try {
            JsonValidator.validate(input);
            return 0;
        } catch (JsonParseException e) {
            return 1;
        } catch (Exception e) {
            return 1;
        }
    }

    public static int run(String input, java.io.PrintStream out, java.io.PrintStream err) {
        int result = validateInput(input);
        if (result == 0) {
            out.println("Valid JSON");
        } else {
            err.println("Invalid JSON");
        }
        return result;
    }

    public static void main(String[] args) {
        var sb = new StringBuilder();
        try (var reader = new BufferedReader(new InputStreamReader(System.in))) {
            var line = "";
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (Exception e) {
            System.err.println("Error reading input: " + e);
            System.exit(1);
        }
        var json = sb.toString().trim();
        int result = run(json, System.out, System.err);
        ExitUtil.exit(result);
    }
}
