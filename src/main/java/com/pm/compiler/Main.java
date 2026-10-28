package com.pm.compiler;

import com.pm.compiler.lexer.Lexer;
import com.pm.compiler.token.Token;
import com.pm.compiler.token.TokenType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


public final class Main {
    private Main() { }

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            System.exit(1);
        }
    }


    static void run(String[] args) throws IOException {
        if (args == null || args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Usage: TinyScanner <input-file> [output-file]");
        }

        Path inputPath = Path.of(args[0]);
        Path outputPath = args.length == 2 ? Path.of(args[1]) : Path.of("output.txt");

        if (!Files.isRegularFile(inputPath)) {
            throw new IllegalArgumentException("Input file does not exist or is not a file: " + inputPath);
        }
        if (inputPath.toAbsolutePath().normalize().equals(outputPath.toAbsolutePath().normalize())) {
            throw new IllegalArgumentException("Input and output paths must be different.");
        }

        String source = Files.readString(inputPath, StandardCharsets.UTF_8);
        List<Token> tokens = new Lexer(source).tokenize();
        List<String> lines = tokens.stream()
                .filter(token -> token.type() != TokenType.EOF && token.type() != TokenType.SKIP)
                .map(token -> token.lexeme() + ", " + token.type())
                .toList();

        Path outputParent = outputPath.toAbsolutePath().normalize().getParent();
        if (outputParent != null) {
            Files.createDirectories(outputParent);
        }
        Files.write(outputPath, lines, StandardCharsets.UTF_8);
        System.out.println("Scanned input: " + inputPath.toAbsolutePath());
        System.out.println("Token listing: " + outputPath.toAbsolutePath());
        System.out.println("Tokens written: " + lines.size());
    }
}
