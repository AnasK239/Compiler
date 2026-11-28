package com.pm.compiler.parser;

import com.pm.compiler.ast.NodeType;
import com.pm.compiler.ast.TreeNode;
import com.pm.compiler.lexer.Lexer;
import com.pm.compiler.token.Token;
import com.pm.compiler.token.TokenType;

import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

public class Parser {
    private Token currentToken;
    private final Supplier<Token> nextToken;

    public Parser(Lexer lexer) {
        this.nextToken = lexer::getToken;
        advanceToken();
    }

    public Parser(List<Token> tokens) {
        Iterator<Token> iterator = List.copyOf(tokens).iterator();

        this.nextToken = () -> iterator.hasNext()
                ? iterator.next()
                : new Token(TokenType.EOF, "");

        advanceToken();
    }

    public TreeNode parse(){
        return program();
    }

    // Utils
    private void advanceToken(){
        currentToken = nextToken.get();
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

       return  switch(currentToken.type()){
            case IF -> ifStmt();
            case REPEAT -> repeatStmt();
            case IDENTIFIER -> assignStmt();
            case WRITE -> writeStmt();
            case READ -> readStmt();

           default -> throw new ParseException(
                   "Expected a statement but found " + currentToken.type() + " ('" + currentToken.lexeme() + "')"
           );
       };
    }

    private TreeNode ifStmt(){
        TreeNode ifStmtNode = new TreeNode(NodeType.IF);

        match(TokenType.IF);
        var testChild = exp();
        ifStmtNode.addChild(testChild);

        match(TokenType.THEN);
        var thenChild = statementSequence();
        ifStmtNode.addChild(thenChild);

        if (currentToken.type() == TokenType.ELSE){
            match(TokenType.ELSE);
            var elseChild = statementSequence();
            ifStmtNode.addChild(elseChild);
        }
        match(TokenType.END);
        return ifStmtNode;
    }

    private TreeNode repeatStmt(){
        TreeNode root = new TreeNode(NodeType.REPEAT);

        match(TokenType.REPEAT);
        var children = statementSequence();
        root.addChild(children);

        match(TokenType.UNTIL);
        var testChild = exp();
        root.addChild(testChild);

        return root;
    }


    private TreeNode assignStmt(){
        Token identifier =  match(TokenType.IDENTIFIER);
        TreeNode assignStmtNode = new TreeNode(NodeType.ASSIGN , identifier.lexeme());

        match(TokenType.ASSIGN);

        var expChild = exp();
        assignStmtNode.addChild(expChild);
        return assignStmtNode;
    }

    private TreeNode readStmt(){
        match(TokenType.READ);
        Token identifier  = match(TokenType.IDENTIFIER);

        return new TreeNode(NodeType.READ , identifier.lexeme());
    }

    private TreeNode writeStmt(){
        match(TokenType.WRITE);
        TreeNode writeStmtNode = new TreeNode(NodeType.WRITE);

        var expChild = exp();
        writeStmtNode.addChild(expChild);

        return writeStmtNode;
    }

    private TreeNode exp(){
        TreeNode initialExp = simpleExp();
        if(currentToken.type() == TokenType.LESSTHAN
                ||currentToken.type() == TokenType.EQUAL ){

            TreeNode cmpNode = comparisonOp();

            cmpNode.addChild(initialExp);
            cmpNode.addChild(simpleExp());

            initialExp = cmpNode;
        }
        return initialExp;
    }

    private TreeNode comparisonOp(){
        Token operator = switch (currentToken.type()) {
            case LESSTHAN -> match(TokenType.LESSTHAN);
            case EQUAL    -> match(TokenType.EQUAL);

            default -> throw new ParseException(
                    "Expected a comparison operator but found " + currentToken.type()
            );
        };

        return new TreeNode(NodeType.OPERATOR, operator.lexeme());
    }

    private TreeNode simpleExp(){
        TreeNode initialExp = term();

        while (currentToken.type() == TokenType.PLUS
                || currentToken.type() == TokenType.MINUS){

            TreeNode evalNode = addOp();

            evalNode.addChild(initialExp);
            evalNode.addChild(term());

            initialExp = evalNode;
        }

        return initialExp;
    }

    private TreeNode addOp(){
        Token operator = switch (currentToken.type()) {
            case PLUS -> match(TokenType.PLUS);
            case MINUS    -> match(TokenType.MINUS);

            default -> throw new ParseException(
                    "Expected an additive operator but found " + currentToken.type()
            );
        };

        return new TreeNode(NodeType.OPERATOR, operator.lexeme());
    }

    private TreeNode term(){
        TreeNode initialExp = factor();

        while (currentToken.type() == TokenType.MULT
                || currentToken.type() == TokenType.DIV){

            TreeNode evalNode = mulOp();

            evalNode.addChild(initialExp);
            evalNode.addChild(factor());

            initialExp = evalNode;
        }

        return initialExp;
    }

    private TreeNode mulOp(){
        Token operator = switch (currentToken.type()) {
            case MULT -> match(TokenType.MULT);
            case DIV    -> match(TokenType.DIV);

            default -> throw new ParseException(
                    "Expected a multiplicative operator but found " + currentToken.type()
            );
        };

        return new TreeNode(NodeType.OPERATOR, operator.lexeme());
    }

    private TreeNode factor(){
        TreeNode result;

        switch(currentToken.type()){
            case OPENBRACKET -> {
                match(TokenType.OPENBRACKET);
                result = exp();
                match(TokenType.CLOSEDBRACKET);
            }
            case NUMBER -> {
                Token number = match(TokenType.NUMBER);
                result = new TreeNode(NodeType.CONSTANT, number.lexeme());
            }
            case IDENTIFIER -> {
                Token identifier = match(TokenType.IDENTIFIER);
                result = new TreeNode(NodeType.IDENTIFIER, identifier.lexeme());
            }

            default -> throw new ParseException(
                    "Expected a factor but found " + currentToken.type() + " ('" + currentToken.lexeme() + "')"
            );
        }
        return result;
    }
}
