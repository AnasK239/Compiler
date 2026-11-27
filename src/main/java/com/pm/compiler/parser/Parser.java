package com.pm.compiler.parser;

import com.pm.compiler.ast.NodeType;
import com.pm.compiler.ast.TreeNode;
import com.pm.compiler.lexer.Lexer;
import com.pm.compiler.token.Token;
import com.pm.compiler.token.TokenType;

public class Parser {
    private final Lexer lexer;
    private Token currentToken;

    public Parser(Lexer lexer) {
        this.lexer = lexer;
        this.currentToken = lexer.getToken();
    }

    public TreeNode parse(){
        return program();
    }

    // Utils
    private void advanceToken(){
        currentToken = lexer.getToken();
    }

    private Token match(TokenType expected){
        if(currentToken.type() != (expected)){
            throw new ParseException("Expected " + expected + " but found " + currentToken.type()+ " ('" + currentToken.lexeme() + "')");
        }

        Token matched = currentToken;
        advanceToken();
        return matched;
    }

    // Descent Procedures
    private TreeNode program(){
        TreeNode root = statementSequence();
        match(TokenType.EOF);
        return root;
    }

    private TreeNode statementSequence(){
        TreeNode first = statement();
        TreeNode last = first;

        while(currentToken.type() == TokenType.SEMICOLON){
            match(TokenType.SEMICOLON);

            TreeNode next = statement();
            last.setSibling(next);
            last = next;
        }

        return first;
    }

    private TreeNode statement(){

        return null;
    }

    private TreeNode ifStmt(){
        return null;
    }

    private TreeNode repeatStmt(){
        return null;
    }


    private TreeNode assignStmt(){
        return null;
    }

    private TreeNode readStmt(){
        return null;
    }

    private TreeNode writeStmt(){
        return null;
    }

    private TreeNode exp(){
        return null;
    }

    private TreeNode comparisonOp(){
        return null;
    }

    private TreeNode simpleExp(){
        return null;
    }

    private TreeNode addop(){
        return null;
    }

    private TreeNode term(){
        return null;
    }

    private TreeNode mulop(){
        return null;
    }

    private TreeNode factor(){
        return null;
    }
}
