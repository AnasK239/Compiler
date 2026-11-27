package com.pm.compiler.token;

import java.util.Objects;

public record Token(TokenType type, String lexeme) {}
