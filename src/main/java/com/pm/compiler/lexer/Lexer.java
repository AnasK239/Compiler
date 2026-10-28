package com.pm.compiler.lexer;

import com.pm.compiler.token.Token;
import com.pm.compiler.token.TokenType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public final class Lexer {
    private final String source;
    private int position;

    public Lexer(String source) {
        this.source = Objects.requireNonNull(source, "source must not be null");
        this.position = 0;
    }

    public Token getToken() {
        while (true) {
            skipWhitespace();
            if (position >= source.length()) {
                return new Token(TokenType.EOF, "");
            }

            DfaMatch result = Dfa.scan(source, position);
            if (result == null || result.length() <= 0) {
                throw new IllegalStateException("The DFA did not consume input at position " + position);
            }

            String lexeme = source.substring(position, position + result.length());
            position += result.length();

            // The DFA consumes comments as SKIP matches; callers see only real language tokens.
            if (result.type() == TokenType.SKIP) {
                continue;
            }
            return new Token(result.type(), lexeme);
        }
    }
    public List<Token> tokenize() {
        List<Token> results = new ArrayList<>();
        while (true) {
            Token token = getToken();
            if (token.type() == TokenType.EOF) {
                break;
            }
            results.add(token);
        }
        return results;
    }

    private void skipWhitespace() {
        while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
            position++;
        }
    }
}
