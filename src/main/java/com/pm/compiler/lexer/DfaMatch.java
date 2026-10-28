package com.pm.compiler.lexer;

import com.pm.compiler.token.TokenType;
import java.util.Objects;

public record DfaMatch(TokenType type, int length) {
    public DfaMatch {
        Objects.requireNonNull(type, "type must not be null");
        if (length <= 0) {
            throw new IllegalArgumentException("A successful DFA match must consume at least one character.");
        }
    }
}
