package com.pm.compiler.token;

import java.util.Objects;

public record Token(TokenType type, String lexeme) {
    public Token {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(lexeme, "lexeme must not be null");
        if (type != TokenType.EOF && lexeme.isEmpty()) {
            throw new IllegalArgumentException("A non-EOF token must have a non-empty lexeme.");
        }
        if (type == TokenType.EOF && !lexeme.isEmpty()) {
            throw new IllegalArgumentException("EOF must have an empty lexeme.");
        }
    }
}
