package com.hamza.icons.cli;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectConfigTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            []                                      | JSON object
            {"input":"logo.svg"}                    | output
            {"input":null}                          | string for input
            {"output":" "}                          | Empty value for output
            {"preview":"false"}                     | boolean for preview
            {"android":true,"android":false}         | Repeated field: android
            {"clean":true}                          | Unknown field: clean
            {"input":"a","output":"b"} trailing     | JSON
            """)
    void rejectsInvalidProjectFiles(String contents, String expected, @TempDir Path root) throws IOException {
        Path config = Files.writeString(root.resolve("project.json"), contents);
        var error = assertThrows(IllegalArgumentException.class, () -> ProjectConfig.arguments(config));
        assertTrue(error.getMessage().contains(expected), error::getMessage);
    }
}
