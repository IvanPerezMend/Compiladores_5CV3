import java.util.List;

public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ========================
    //   Métodos principales
    // ========================

    public void parse() {
        statement();
        consume(TipoToken.EOF, "Se esperaba fin de la instrucción");
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private boolean match(TipoToken tipo) {
        return peek().getTipo() == tipo;
    }

    private Token advance() {
        if (pos < tokens.size()) pos++;
        return previous();
    }

    private Token previous() {
        return tokens.get(pos - 1);
    }

    private Token consume(TipoToken tipo, String mensaje) {
        if (match(tipo)) return advance();
        throw error(peek(), mensaje);
    }

    private RuntimeException error(Token token, String mensaje) {
        throw new RuntimeException(
                "Error sintáctico en '" + token.getLexema() + "': " + mensaje
        );
    }

    // ========================
    //      GRAMÁTICA
    // ========================

    // STATEMENT → EXPRESSION SEMICOLON_OPC
    private void statement() {
        expression();
        semicolonOpc();
    }

    // SEMICOLON_OPC → ";" | ε
    private void semicolonOpc() {
        if (match(TipoToken.SEMICOLON)) {
            advance();
        }
    }

    // EXPRESSION → ASSIGNMENT
    private void expression() {
        assignment();
    }

    // ASSIGNMENT → TERM ASSIGNMENT_OPC
    private void assignment() {
        term();
        assignmentOpc();
    }

    // ASSIGNMENT_OPC → "=" EXPRESSION | ε
    private void assignmentOpc() {
        if (match(TipoToken.EQUAL)) {
            advance();
            expression();
        }
    }

    // TERM → FACTOR TERM'
    private void term() {
        factor();
        termPrima();
    }

    // TERM' → "-" TERM | "+" TERM | ε
    private void termPrima() {
        if (match(TipoToken.MINUS)) {
            advance();
            term();
        } else if (match(TipoToken.PLUS)) {
            advance();
            term();
        }
    }

    // FACTOR → UNARY FACTOR'
    private void factor() {
        unary();
        factorPrima();
    }

    // FACTOR' → "/" FACTOR | "*" FACTOR | "%" FACTOR | ε
    private void factorPrima() {
        if (match(TipoToken.SLASH)) {
            advance();
            factor();
        } else if (match(TipoToken.STAR)) {
            advance();
            factor();
        } else if (match(TipoToken.MOD)) {
            advance();
            factor();
        }
    }

    // UNARY → "-" UNARY | CALL
    private void unary() {
        if (match(TipoToken.MINUS)) {
            advance();
            unary();
        } else {
            call();
        }
    }

    // CALL → PRIMARY CALL'
    private void call() {
        primary();
        callPrima();
    }

    // CALL' → "(" ARGUMENTS ")" | ε
    private void callPrima() {
        if (match(TipoToken.LEFT_PAREN)) {
            advance(); // '('
            arguments();
            consume(TipoToken.RIGHT_PAREN, "Se esperaba ')'");
        }
    }

    // PRIMARY → null | number | string | id | "(" EXPRESSION ")"
    private void primary() {

        if (match(TipoToken.NULL)) {
            advance();
            return;
        }

        if (match(TipoToken.NUMBER)) {
            advance();
            return;
        }

        if (match(TipoToken.STRING)) {
            advance();
            return;
        }

        if (match(TipoToken.IDENTIFIER)) {
            advance();
            return;
        }

        if (match(TipoToken.LEFT_PAREN)) {
            advance();
            expression();
            consume(TipoToken.RIGHT_PAREN, "Se esperaba ')'");
            return;
        }

        throw error(peek(), "Se esperaba un valor, identificador o '('");
    }

    // ARGUMENTS → EXPRESSION ARGUMENTS' | ε
    private void arguments() {
        if (!match(TipoToken.RIGHT_PAREN)) {
            expression();
            argumentsPrima();
        }
    }

    // ARGUMENTS' → "," EXPRESSION ARGUMENTS' | ε
    private void argumentsPrima() {
        if (match(TipoToken.COMMA)) {
            advance();
            expression();
            argumentsPrima();
        }
    }
}
