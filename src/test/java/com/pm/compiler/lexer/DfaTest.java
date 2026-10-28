package com.pm.compiler.lexer;

import com.pm.compiler.token.TokenType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DfaTest {
    @Test
    void returnsTokenTypeAndLengthForNumbers() {
        assertEquals(new DfaMatch(TokenType.NUMBER, 3), Dfa.scan("123abc", 0));
    }

    @Test
    void returnsTokenTypeAndLengthForIdentifiers() {
        assertEquals(new DfaMatch(TokenType.IDENTIFIER, 3), Dfa.scan("abc:=4", 0));
    }

    @Test
    void recognizesExactKeywords() {
        assertEquals(new DfaMatch(TokenType.IF, 2), Dfa.scan("if x", 0));
        assertEquals(new DfaMatch(TokenType.IDENTIFIER, 3), Dfa.scan("ifx", 0));
    }

    @Test
    void reportsInvalidStartPositions() {
        assertThrows(IllegalArgumentException.class, () -> Dfa.scan("abc", -1));
        assertThrows(IllegalArgumentException.class, () -> Dfa.scan("abc", 3));
    }

    @Test
    void requiresWhitespaceToBeSkippedBeforeDfaScanning() {
        assertThrows(IllegalArgumentException.class, () -> Dfa.scan(" abc", 0));
    }

    @Test
    void rejectsUnknownCharacters() {
        assertThrows(IllegalArgumentException.class, () -> Dfa.scan("@", 0));
    }

    @Test
    void rejectsIncompleteAssignment() {
        assertThrows(IllegalArgumentException.class, () -> Dfa.scan(":", 0));
    }

    @Test
    void rejectsUnterminatedComments() {
        assertThrows(IllegalArgumentException.class, () -> Dfa.scan("{comment", 0));
    }
}
