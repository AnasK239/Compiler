package com.pm.compiler.lexer;

import com.pm.compiler.token.TokenType;
import java.util.Objects;

public record DfaMatch(TokenType type, int length) {}
