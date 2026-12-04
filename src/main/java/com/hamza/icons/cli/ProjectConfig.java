package com.hamza.icons.cli;

import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.MalformedJsonException;

import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reads the fixed set of CLI generation options from a UTF-8 project file. */
final class ProjectConfig {
    private ProjectConfig() {}

    static List<String> arguments(Path file) throws IOException {
        Path directory = file.toAbsolutePath().getParent();
        List<String> options = new ArrayList<>();
        Set<String> fields = new HashSet<>();
        String input = null;
        String output = null;
        try (var json = new JsonReader(Files.newBufferedReader(file))) {
            json.setStrictness(Strictness.STRICT);
            if (json.peek() != JsonToken.BEGIN_OBJECT) {
                throw new IllegalArgumentException("Expected a JSON object");
            }
            json.beginObject();
            while (json.hasNext()) {
                String key = json.nextName();
                if (!fields.add(key)) {
                    throw new IllegalArgumentException("Repeated field: " + key);
                }
                switch (key) {
                    case "input" -> input = directory.resolve(text(json, key)).toString();
                    case "output" -> output = directory.resolve(text(json, key)).toString();
                    case "foreground", "monochrome", "manifest-template" -> {
                        options.add("--" + key);
                        options.add(directory.resolve(text(json, key)).toString());
                    }
                    case "background-color" -> {
                        options.add("--" + key);
                        options.add(text(json, key));
                    }
                    case "android", "ios", "pwa", "preview" -> {
                        if (json.peek() != JsonToken.BOOLEAN) {
                            throw new IllegalArgumentException("Expected boolean for " + key);
                        }
                        if (json.nextBoolean()) {
                            options.add("--" + key);
                        }
                    }
                    default -> throw new IllegalArgumentException("Unknown field: " + key);
                }
            }
            json.endObject();
            if (json.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("Unexpected content after the JSON object");
            }
        } catch (MalformedJsonException | EOFException e) {
            throw new IllegalArgumentException("Invalid JSON: " + e.getMessage(), e);
        }
        if (input == null || output == null) {
            throw new IllegalArgumentException("Missing required field: " + (input == null ? "input" : "output"));
        }
        options.add(input);
        options.add(output);
        return options;
    }

    private static String text(JsonReader json, String key) throws IOException {
        if (json.peek() != JsonToken.STRING) {
            throw new IllegalArgumentException("Expected string for " + key);
        }
        String value = json.nextString();
        if (value.isBlank()) {
            throw new IllegalArgumentException("Empty value for " + key);
        }
        return value;
    }
}
