package com.jsonparser;

import com.jsonparser.exceptions.JsonParseException;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Slf4j
public class Main {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (Exception e) {
            log.error("Error reading input: {}", e);
            System.exit(1);
        }
        String json = sb.toString().trim();
        try {
            JsonParser.validate(json);
            log.info("Valid JSON");
            System.exit(0);
        } catch (JsonParseException e) {
            log.error("Invalid JSON: {}", e);
            System.exit(1);
        } catch (Exception e) {
            log.error("Unexpected error: {}", e);
            System.exit(1);
        }
    }
}
