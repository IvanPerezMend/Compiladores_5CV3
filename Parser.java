import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    // Tabla de símbolos para guardar variables
    private final Map<String, Object> variables = new HashMap<>();

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // -----------------------
    // API pública: parsea y devuelve el valor (Object)
    // -----------------------
    public Object parse() {
        Object result = statement();
        consume(TipoToken.EOF, "Se esperaba fin de la instrucción");
        return result;
    }

    // -----------------------
    // helpers básicos (peek, match, advance, consume, error)
    // -----------------------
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
    // Gramática (cada método devuelve Object)
    // ========================

    // STATEMENT → EXPRESSION SEMICOLON_OPC
    // Devuelve el valor de la expresión. Si hay ';', simplemente lo consume.
    private Object statement() {
        Object val = expression();
        semicolonOpc();
        return val;
    }

    // SEMICOLON_OPC → ";" | ε
    private void semicolonOpc() {
        if (match(TipoToken.SEMICOLON)) {
            advance();
        }
    }

    // EXPRESSION → ASSIGNMENT
    private Object expression() {
        return assignment();
    }

    // ASSIGNMENT → TERM ASSIGNMENT_OPC
    // Implementación práctica: permitimos la asignación "id = expr".
    // Si el lado izquierdo es identificador y hay '=', guardamos en variables.
    private Object assignment() {
        // Si es un identificador seguido de EQUAL -> asignación
        if (match(TipoToken.IDENTIFIER) && lookAheadIs(TipoToken.EQUAL)) {
            String name = peek().getLexema();
            advance(); // consumir IDENTIFIER
            advance(); // consumir EQUAL
            Object value = expression();
            variables.put(name, value);
            return value;
        }

        // Si no es asignación -> evaluar como expresión normal
        return term();
    }

    // Helper: comprobar token siguiente sin consumir current
    private boolean lookAheadIs(TipoToken tipo) {
        if (pos + 1 >= tokens.size()) return false;
        return tokens.get(pos + 1).getTipo() == tipo;
    }

    // TERM → FACTOR TERM'
    private Object term() {
        Object left = factor();
        return termPrima(left);
    }

    // TERM' → "-" TERM | "+" TERM | ε
    private Object termPrima(Object left) {
        while (true) {
            if (match(TipoToken.PLUS)) {
                advance();
                Object right = factor();
                left = applyPlus(left, right);
            } else if (match(TipoToken.MINUS)) {
                advance();
                Object right = factor();
                left = applyMinus(left, right);
            } else {
                break;
            }
        }
        return left;
    }

    // FACTOR → UNARY FACTOR'
    private Object factor() {
        Object left = unary();
        return factorPrima(left);
    }

    // FACTOR' → "/" FACTOR | "*" FACTOR | "%" FACTOR | ε
    private Object factorPrima(Object left) {
        while (true) {
            if (match(TipoToken.STAR)) {
                advance();
                Object right = unary(); // nota: usar unary para dar precedencia
                left = applyMultiply(left, right);
            } else if (match(TipoToken.SLASH)) {
                advance();
                Object right = unary();
                left = applyDivide(left, right);
            } else if (match(TipoToken.MOD)) {
                advance();
                Object right = unary();
                left = applyModulo(left, right);
            } else {
                break;
            }
        }
        return left;
    }

    // UNARY → "-" UNARY | CALL
    private Object unary() {
        if (match(TipoToken.MINUS)) {
            advance();
            Object value = unary();
            return applyUnaryMinus(value);
        } else {
            return call();
        }
    }

    // CALL → PRIMARY CALL'
    private Object call() {
        Object primaryVal = primary(); // esto consume IDENTIFIER si había uno
        // callPrima necesita saber si el token previo fue un IDENTIFIER (nombre de función)
        if (match(TipoToken.LEFT_PAREN)) {
            // Llamada a función: previous() es el token que produjo primary() si este fue IDENTIFIER.
            Token possibleNameToken = previous();
            String name = possibleNameToken.getTipo() == TipoToken.IDENTIFIER ? possibleNameToken.getLexema() : null;
            // consumir '('
            advance();
            List<Object> args = arguments();
            consume(TipoToken.RIGHT_PAREN, "Se esperaba ')'");
            return invokeFunction(name, args);
        }
        return primaryVal;
    }

    // PRIMARY → null | number | string | id | "(" EXPRESSION ")"
    private Object primary() {

        if (match(TipoToken.NULL)) {
            advance();
            return null;
        }

        if (match(TipoToken.NUMBER)) {
            String lex = advance().getLexema();
            // parse as double
            try {
                return Double.parseDouble(lex);
            } catch (NumberFormatException e) {
                throw error(previous(), "Número inválido: " + lex);
            }
        }

        if (match(TipoToken.STRING)) {
            String s = advance().getLexema();
            return s;
        }

        if (match(TipoToken.IDENTIFIER)) {
            String name = advance().getLexema();
            // Si la variable existe, devolver su valor; si no, devuelve null (o error?)
            if (variables.containsKey(name)) {
                return variables.get(name);
            } else {
                // Variable no inicializada: devolvemos null pero también podríamos lanzar error.
                // Para ser estricto, lanzamos error:
                throw error(previous(), "Variable no definida: " + name);
            }
        }

        if (match(TipoToken.LEFT_PAREN)) {
            advance();
            Object val = expression();
            consume(TipoToken.RIGHT_PAREN, "Se esperaba ')'");
            return val;
        }

        throw error(peek(), "Se esperaba un valor, identificador o '('");
    }

    // ARGUMENTS → EXPRESSION ARGUMENTS' | ε
    // Devuelve lista de argumentos
    private List<Object> arguments() {
        List<Object> args = new ArrayList<>();
        if (!match(TipoToken.RIGHT_PAREN)) {
            args.add(expression());
            args.addAll(argumentsPrimaCollect());
        }
        return args;
    }

    // ARGUMENTS' → "," EXPRESSION ARGUMENTS' | ε
    private List<Object> argumentsPrimaCollect() {
        List<Object> rest = new ArrayList<>();
        while (match(TipoToken.COMMA)) {
            advance();
            rest.add(expression());
        }
        return rest;
    }

    // ========================
    // Operaciones y coerciones
    // ========================
    private Object applyPlus(Object a, Object b) {
        // if either is String -> concat
        if (a instanceof String || b instanceof String) {
            return String.valueOf(a) + String.valueOf(b);
        }
        double x = toNumber(a);
        double y = toNumber(b);
        return x + y;
    }

    private Object applyMinus(Object a, Object b) {
        double x = toNumber(a);
        double y = toNumber(b);
        return x - y;
    }

    private Object applyMultiply(Object a, Object b) {
        double x = toNumber(a);
        double y = toNumber(b);
        return x * y;
    }

    private Object applyDivide(Object a, Object b) {
        double x = toNumber(a);
        double y = toNumber(b);
        if (y == 0) throw error(previous(), "División por cero");
        return x / y;
    }

    private Object applyModulo(Object a, Object b) {
        double x = toNumber(a);
        double y = toNumber(b);
        if (y == 0) throw error(previous(), "Módulo por cero");
        return x % y;
    }

    private Object applyUnaryMinus(Object a) {
        double x = toNumber(a);
        return -x;
    }

    private double toNumber(Object o) {
        if (o instanceof Double) return (Double) o;
        if (o instanceof Integer) return ((Integer) o).doubleValue();
        if (o == null)
            throw new RuntimeException("Operación numérica sobre null");
        // if it's a numeric-looking string, try parse
        if (o instanceof String) {
            try {
                return Double.parseDouble((String) o);
            } catch (NumberFormatException e) {
                throw new RuntimeException("No es un número: " + o);
            }
        }
        throw new RuntimeException("Tipo no numérico: " + o.getClass().getSimpleName());
    }


    public void resetTokens(List<Token> newTokens) {
    this.tokens.clear();
    this.tokens.addAll(newTokens);
    this.pos = 0;
}


    // ========================
    // Funciones (llamadas)
    // ========================
    // Implementa funciones sencillas si lo deseas (print, toString, etc.)
    // name puede ser null si se hizo call sin identificador; en ese caso error.
    private Object invokeFunction(String name, List<Object> args) {
        if (name == null) throw new RuntimeException("Llamada a función sin nombre");

        switch (name) {
            case "print":
                // imprimir argumentos separados por espacio, devolver null
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < args.size(); i++) {
                    if (i > 0) sb.append(" ");
                    sb.append(String.valueOf(args.get(i)));
                }
                System.out.println(sb.toString());
                return null;
            case "len":
                if (args.size() != 1) throw new RuntimeException("len espera 1 argumento");
                Object a = args.get(0);
                if (a instanceof String) return (double) ((String) a).length();
                throw new RuntimeException("len solo acepta strings");
            default:
                throw new RuntimeException("Función no definida: " + name);
        }
    }

    // -----------------------
    // Método auxiliar público: obtener variables (opcional)
    // -----------------------
    public Map<String, Object> getVariables() {
        return variables;
    }
}
