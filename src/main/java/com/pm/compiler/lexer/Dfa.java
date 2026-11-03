package com.pm.compiler.lexer;

import com.pm.compiler.token.TokenType;

import java.util.Map;
import java.util.Objects;


public final class Dfa {
    private static final Map<String, TokenType> KEYWORDS = Map.of(
            "if", TokenType.IF,
            "then", TokenType.THEN,
            "end", TokenType.END,
            "repeat", TokenType.REPEAT,
            "until", TokenType.UNTIL,
            "read", TokenType.READ,
            "write", TokenType.WRITE,
            "else", TokenType.ELSE
    );

    private Dfa() { }

    public static DfaMatch scan(String source, int start) {
        Objects.requireNonNull(source, "source must not be null");
        if (start < 0 || start >= source.length()) {
            throw new IllegalArgumentException("Start position is outside the source: " + start);
        }
        if (Character.isWhitespace(source.charAt(start))) {
            throw new IllegalArgumentException("DFA scanning must start at a non-whitespace character.");
        }

        int position = start;
        State state = State.START;
        TokenType tokenType = null;

        while (true) {
            boolean hasChar = position < source.length();
            char c = hasChar ? source.charAt(position) : '\0';

            switch (state) {
                case START -> {
                    if (!hasChar) {
                        throw new IllegalStateException("DFA reached end of source before matching a token.");
                    } else if (isDigit(c)) {
                        state = State.INNUM;
                        position++;
                    } else if (isLetter(c)) {
                        state = State.INID;
                        position++;
                    } else if (c == ':') {
                        state = State.INASSIGN;
                        position++;
                    } else if (c == '{') {
                        state = State.INCOMMENT;
                        position++;
                    } else {
                        tokenType = getSymbol(c);
                        if (tokenType == null) {
                            throw new IllegalArgumentException(
                                    "Unexpected character '" + c + "' at position " + position);
                        }
                        position++;
                        state = State.DONE;
                    }
                }
                case INNUM -> {
                    if (hasChar && isDigit(c)) {
                        position++;
                    } else {
                        tokenType = TokenType.NUMBER;
                        state = State.DONE;
                    }
                }
                case INID -> {
                    if (hasChar && isLetter(c)) {
                        position++;
                    } else {
                        String lexeme = source.substring(start, position);
                        tokenType = KEYWORDS.getOrDefault(lexeme.toLowerCase(), TokenType.IDENTIFIER);
                        state = State.DONE;
                    }
                }
                case INASSIGN -> {
                    if (hasChar && c == '=') {
                        position++;
                        tokenType = TokenType.ASSIGN;
                        state = State.DONE;
                    } else {
                        throw new IllegalArgumentException(
                                "Expected '=' after ':' at position " + (position - 1));
                    }
                }
                case INCOMMENT -> {
                    if (!hasChar) {
                        throw new IllegalArgumentException("Unterminated comment: expected '}'.");
                    }
                    position++;
                    if (c == '}') {
                        state = State.DONE;
                        tokenType = TokenType.SKIP;
                    }
                }
                case DONE -> {
                    return new DfaMatch(tokenType, position - start);
                }
            }
        }
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static TokenType getSymbol(char c) {
        return switch (c) {
            case ';' -> TokenType.SEMICOLON;
            case '<' -> TokenType.LESSTHAN;
            case '=' -> TokenType.EQUAL;
            case '+' -> TokenType.PLUS;
            case '-' -> TokenType.MINUS;
            case '*' -> TokenType.MULT;
            case '/' -> TokenType.DIV;
            case '(' -> TokenType.OPENBRACKET;
            case ')' -> TokenType.CLOSEDBRACKET;
            default -> null;
        };
    }
}
