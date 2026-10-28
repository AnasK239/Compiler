# Architecture
<img width="1477" height="830" alt="image" src="https://github.com/user-attachments/assets/6134c2cb-a054-47cc-8ff3-2a7e3dd6fbf0" />

A Java implementation of the Scanner Project. It reads a multiline source file written in the TINY language, recognizes lexical tokens with a combined deterministic finite automaton (DFA), and writes a token/type listing to a text file.

The assignment asks for a `getToken()` operation, a file listing token values and token types, source code, screenshots, and a Windows executable that can run without the user installing third-party tools. This repository contains the source, automated tests, sample input/output, and packaging instructions. The generated Windows application and screenshots must be added after building and testing on Windows.

## Contents

- [Features and supported tokens](#features-and-supported-tokens)
- [Architecture](#architecture)
- [Lexical behavior](#lexical-behavior)
- [Project structure](#project-structure)
- [Build and test](#build-and-test)
- [Run from the command line](#run-from-the-command-line)
- [Package a Windows executable](#package-a-windows-executable)
- [Submission checklist](#submission-checklist)

## Features and supported tokens

The scanner recognizes all 19 token categories listed in the assignment.

| Source text / example | Token type |
|---|---|
| `;` | `SEMICOLON` |
| `if` | `IF` |
| `then` | `THEN` |
| `end` | `END` |
| `repeat` | `REPEAT` |
| `until` | `UNTIL` |
| `x`, `abc`, `xyz` | `IDENTIFIER` |
| `:=` | `ASSIGN` |
| `read` | `READ` |
| `write` | `WRITE` |
| `<` | `LESSTHAN` |
| `=` | `EQUAL` |
| `+` | `PLUS` |
| `-` | `MINUS` |
| `*` | `MULT` |
| `/` | `DIV` |
| `(` | `OPENBRACKET` |
| `)` | `CLOSEDBRACKET` |
| `12`, `289` | `NUMBER` |

`SKIP` is an internal marker used while consuming comments, and `EOF` is an internal end-of-input marker. Neither is included in the returned list of language tokens or written to the output file.

## Architecture

```mermaid
flowchart TD
    A[Main.java\nRead source and write output] --> B[Lexer.java\ngetToken and tokenize]
    B --> C[Dfa.java\nRecognize one token]
    C --> D[State.java\nDFA states]
    C --> E[DfaMatch.java\nToken type and consumed length]
    B --> F[Token.java\nType and original lexeme]
    F --> G[TokenType.java\nRequired token categories]
```

### Responsibilities

- **`Main`** handles command-line arguments, UTF-8 file input/output, and user-facing error messages.
- **`Lexer`** owns the source position, skips whitespace and comments, exposes `getToken()`, and collects tokens using `tokenize()`.
- **`Dfa`** recognizes numbers, identifiers, exact keywords, `:=`, comments, and the single-character symbols.
- **`State`** names the combined DFA states: `START`, `INNUM`, `INID`, `INASSIGN`, `INCOMMENT`, and `DONE`.
- **`DfaMatch`** returns the recognized token type and the number of source characters consumed.
- **`Token`** stores the token category and the exact original lexeme. For example, the source text `0012` remains `0012` rather than being converted to the number `12`.
- **`TokenType`** enumerates the required token categories plus internal `SKIP` and `EOF` markers.

## Lexical behavior

- Input is read as UTF-8 and may contain multiple lines.
- Whitespace (spaces, tabs, and line breaks) separates tokens and is ignored.
- Identifiers consist of English letters `A-Z` or `a-z`.
- Numbers consist of decimal digits `0-9`; their original spelling is preserved.
- The seven lowercase words `if`, `then`, `end`, `repeat`, `until`, `read`, and `write` are keywords. Matching is case-sensitive.
- The assignment operator is the two-character token `:=`. A colon not followed by `=` is an error.
- Comments start with `{` and continue through the next `}`. Comments may span lines and are skipped. An unterminated comment is an error.
- An unsupported character is rejected with an error message containing its source position.
- The scanner is lexical only; it does not validate whether tokens form a syntactically valid TINY program.

These details describe the current implementation. Adjust them only if your instructor provides additional lexical rules.

## Project structure

```text
TinyScanner/
├── pom.xml
├── README.md
├── input.txt
├── output.txt
├── screenshots/
└── src/
    ├── main/java/com/pm/compiler/
    │   ├── Main.java
    │   ├── lexer/
    │   │   ├── Dfa.java
    │   │   ├── DfaMatch.java
    │   │   ├── Lexer.java
    │   │   └── State.java
    │   └── token/
    │       ├── Token.java
    │       └── TokenType.java
    └── test/java/com/pm/compiler/
        ├── MainTest.java
        └── lexer/
            ├── DfaTest.java
            └── LexerTest.java
```

## Build and test

### Prerequisites for development

- JDK 17 or later.
- Apache Maven 3.9 or later.
- An internet connection for the first Maven build so Maven can download the test and build plugins.

Open a terminal at the project root (the directory containing `pom.xml`) and run:

```shell
mvn clean verify
```

This compiles the application, runs the JUnit tests, and packages the application JAR. A successful run ends with `BUILD SUCCESS` and reports zero test failures or errors.

To build the JAR without running a clean first:

```shell
mvn package
```

The resulting executable JAR is:

```text
target/tiny-scanner-1.0.0.jar
```

The scanner itself uses only the Java standard library. JUnit is a test-scope dependency and is not needed by the packaged application.

## Run from the command line

Run using the generated JAR and provide an input file. The optional second argument selects the output path.

```shell
java -jar target/tiny-scanner-1.0.0.jar input.txt
```

By default this writes `output.txt` in the current working directory. To choose a different output file:

```shell
java -jar target/tiny-scanner-1.0.0.jar input.txt results/tokens.txt
```

The output format is one token per line:

```text
read, READ
x, IDENTIFIER
;, SEMICOLON
:=, ASSIGN
12, NUMBER
```

If the input file does not exist, the input and output paths are the same, the source contains an invalid character, `:` is not followed by `=`, or a comment is not closed, the program prints an error and exits with a non-zero status.

## PowerShell vs. Command Prompt

The packaging examples in this README use **PowerShell** syntax. Open PowerShell (or select PowerShell in your IDE terminal) before running commands such as `New-Item` and `Copy-Item`; those are PowerShell cmdlets and are not recognized by traditional `cmd.exe`.

If you prefer Command Prompt, use `mkdir` and `copy` for the directory/file preparation steps, and enter the `jpackage` command on one line. Both shells can launch the resulting console executable with input and output path arguments.

## Package a Windows executable

Package the application **on Windows** with a JDK installation that includes `jpackage`. These instructions create an application folder with an `.exe` launcher and a bundled Java runtime, so the recipient does not need to install Java separately.

1. Install a JDK (17 or later) and Maven on the build computer. Check the tools in PowerShell:

   ```powershell
   java -version
   javac -version
   jpackage --version
   mvn -version
   ```

2. From the project root, run the tests and build:

   ```powershell
   mvn clean verify
   ```

   Confirm that `target\tiny-scanner-1.0.0.jar` exists.

3. Create a clean staging directory containing only the application JAR:

   ```powershell
   New-Item -ItemType Directory -Force dist-input | Out-Null
   Copy-Item target\tiny-scanner-1.0.0.jar dist-input\
   ```

4. Create a Windows application image with a bundled runtime:

   ```powershell
   jpackage `
     --type app-image `
     --name TinyScanner `
     --input dist-input `
     --main-jar tiny-scanner-1.0.0.jar `
     --main-class com.pm.compiler.Main `
     --dest dist `
     --app-version 1.0.0 `
     --win-console
   ```

5. The launcher should be created at:

   ```text
   dist\TinyScanner\TinyScanner.exe
   ```

   Test it from the project root using PowerShell:

   ```powershell
   .\dist\TinyScanner\TinyScanner.exe .\input.txt .\output-from-exe.txt
   Get-Content .\output-from-exe.txt
   ```

   Compare `output-from-exe.txt` with `output.txt`. Also test the launcher on a Windows computer or clean Windows virtual machine where Java has not been installed. Keep the complete `dist\TinyScanner\` folder together; the executable relies on the bundled runtime and application files inside that folder.

6. Submit the complete `dist\TinyScanner\` application folder (or a ZIP containing that folder), the source code, screenshots, and this README. Do not submit only `TinyScanner.exe` by itself, because the app-image launcher uses files beside it.


