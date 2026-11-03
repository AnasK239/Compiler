package com.pm.compiler.token;

public enum TokenType {
    SEMICOLON,
    IF, THEN, END, REPEAT, UNTIL, READ, WRITE,ELSE,
    IDENTIFIER,
    ASSIGN,
    LESSTHAN, EQUAL,
    PLUS, MINUS, MULT, DIV,
    OPENBRACKET, CLOSEDBRACKET,
    SKIP,   // Internal comment marker; not included in the returned token stream.
    NUMBER,
    EOF     // Internal end-of-input marker; not written to output.
}
