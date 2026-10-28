package com.pm.compiler.lexer;

import com.pm.compiler.token.Token;
import com.pm.compiler.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LexerTest {
    @Test
    void recognizesEveryRequiredTokenCategory() {
        String source = "; if then end repeat until abc := read write < = + - * / ( ) 12";
        List<Token> tokens = new Lexer(source).tokenize();

        assertEquals(List.of(
                TokenType.SEMICOLON, TokenType.IF, TokenType.THEN, TokenType.END,
                TokenType.REPEAT, TokenType.UNTIL, TokenType.IDENTIFIER, TokenType.ASSIGN,
                TokenType.READ, TokenType.WRITE, TokenType.LESSTHAN, TokenType.EQUAL,
                TokenType.PLUS, TokenType.MINUS, TokenType.MULT, TokenType.DIV,
                TokenType.OPENBRACKET, TokenType.CLOSEDBRACKET, TokenType.NUMBER
        ), typesOf(tokens));
        assertEquals(List.of(
                ";", "if", "then", "end", "repeat", "until", "abc", ":=", "read", "write",
                "<", "=", "+", "-", "*", "/", "(", ")", "12"
        ), lexemesOf(tokens));
    }

    @Test
    void keywordPrefixesAreIdentifiersWhenTheyAreNotExactKeywords() {
        List<Token> tokens = new Lexer("ifx writeable repeatable").tokenize();
        assertEquals(List.of(TokenType.IDENTIFIER, TokenType.IDENTIFIER, TokenType.IDENTIFIER), typesOf(tokens));
        assertEquals(List.of("ifx", "writeable", "repeatable"), lexemesOf(tokens));
    }

    @Test
    void getTokenSkipsCommentsAndWhitespaceBeforeReturningTheNextRealToken() {
        Lexer lexer = new Lexer("{ first line\nsecond line }\n  x { middle } := 0012");
        assertEquals(new Token(TokenType.IDENTIFIER, "x"), lexer.getToken());
        assertEquals(new Token(TokenType.ASSIGN, ":="), lexer.getToken());
        assertEquals(new Token(TokenType.NUMBER, "0012"), lexer.getToken());
        assertEquals(new Token(TokenType.EOF, ""), lexer.getToken());
        assertEquals(new Token(TokenType.EOF, ""), lexer.getToken());
    }

    @Test
    void tokenizeIgnoresCommentsAndMultilineWhitespace() {
        Lexer lexer = new Lexer("read x;\n{ comment }\nwrite\n x");
        assertEquals(List.of(
                new Token(TokenType.READ, "read"),
                new Token(TokenType.IDENTIFIER, "x"),
                new Token(TokenType.SEMICOLON, ";"),
                new Token(TokenType.WRITE, "write"),
                new Token(TokenType.IDENTIFIER, "x")
        ), lexer.tokenize());
    }

    @Test
    void emptyOrWhitespaceOnlyInputHasNoTokens() {
        assertEquals(List.of(), new Lexer("").tokenize());
        assertEquals(List.of(), new Lexer(" \t\r\n ").tokenize());
    }

    @Test
    void commentsAloneHaveNoTokens() {
        assertEquals(List.of(), new Lexer("{ only a comment\n continued }").tokenize());
    }

    @Test
    void unexpectedCharactersAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Lexer("x @ y").tokenize());
    }

    @Test
    void incompleteAssignmentIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Lexer("x :").tokenize());
        assertThrows(IllegalArgumentException.class, () -> new Lexer(":x").tokenize());
    }

    @Test
    void unterminatedCommentIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Lexer("x { comment without closing brace").tokenize());
    }

    @Test
    void preservesOriginalLexemes() {
        List<Token> tokens = new Lexer("0012 AbC").tokenize();
        assertEquals(List.of("0012", "AbC"), lexemesOf(tokens));
    }

    private static List<TokenType> typesOf(List<Token> tokens) {
        return tokens.stream().map(Token::type).toList();
    }

    private static List<String> lexemesOf(List<Token> tokens) {
        return tokens.stream().map(Token::lexeme).toList();
    }
}
