package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {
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
        try {
            JsonValidator.validate(json);
            System.out.println("Valid JSON");
            System.exit(0);
        } catch (JsonParseException e) {
            System.err.println("Invalid JSON: " + e);
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e);
            System.exit(1);
        }
    }
}
