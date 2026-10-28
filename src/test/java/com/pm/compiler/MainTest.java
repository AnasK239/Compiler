package com.pm.compiler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MainTest {
    @TempDir
    Path tempDir;

    @Test
    void writesExpectedTokenListingToRequestedOutputFile() throws IOException {
        Path input = tempDir.resolve("input.tiny");
        Path output = tempDir.resolve("tokens.txt");
        Files.writeString(input, "read x;\nwrite x", StandardCharsets.UTF_8);

        Main.run(new String[]{input.toString(), output.toString()});

        assertEquals(List.of(
                "read, READ", "x, IDENTIFIER", ";, SEMICOLON", "write, WRITE", "x, IDENTIFIER"
        ), Files.readAllLines(output, StandardCharsets.UTF_8));
    }

    @Test
    void rejectsMissingInputFiles() {
        Path missingInput = tempDir.resolve("does-not-exist.tiny");
        Path output = tempDir.resolve("tokens.txt");
        assertThrows(IllegalArgumentException.class,
                () -> Main.run(new String[]{missingInput.toString(), output.toString()}));
    }

    @Test
    void rejectsUsingSamePathForInputAndOutput() throws IOException {
        Path input = tempDir.resolve("input.tiny");
        Files.writeString(input, "read x", StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class,
                () -> Main.run(new String[]{input.toString(), input.toString()}));
    }

    @Test
    void rejectsIncorrectArgumentCounts() {
        assertThrows(IllegalArgumentException.class, () -> Main.run(new String[]{}));
        assertThrows(IllegalArgumentException.class,
                () -> Main.run(new String[]{"input.tiny", "output.txt", "extra"}));
    }
}
