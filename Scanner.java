import java.util.ArrayList;
import java.util.List;

public class Scanner {

    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    private int pos = 0;

    public Scanner(String source) {
        this.source = source;
    }

    public List<Token> scan() throws Exception {
        while (!isAtEnd()) {
            char c = advance();

            switch (c) {

                // ===========================
                // Operadores de un carácter
                // ===========================
                case '+':
                    addToken(TipoToken.PLUS, "+");
                    break;
                case '-':
                    addToken(TipoToken.MINUS, "-");
                    break;
                case '*':
                    addToken(TipoToken.STAR, "*");
                    break;
                case '/':
                    addToken(TipoToken.SLASH, "/");
                    break;
                case '%':
                    addToken(TipoToken.MOD, "%");
                    break;
                case '=':
                    addToken(TipoToken.EQUAL, "=");
                    break;

                // ===========================
                // Símbolos
                // ===========================
                case '(':
                    addToken(TipoToken.LEFT_PAREN, "(");
                    break;
                case ')':
                    addToken(TipoToken.RIGHT_PAREN, ")");
                    break;
                case ',':
                    addToken(TipoToken.COMMA, ",");
                    break;
                case ';':
                    addToken(TipoToken.SEMICOLON, ";");
                    break;

                // ===========================
                // Ignorar espacios / tabs
                // ===========================
                case ' ':
                case '\t':
                case '\r':
                case '\n':
                    break;

                // ===========================
                // Strings
                // ===========================
                case '"':
                    scanString();
                    break;

                default:
                    // Número
                    if (isDigit(c)) {
                        scanNumber(c);
                    }
                    // Identificador o palabra reservada
                    else if (isLetter(c)) {
                        scanIdentifier(c);
                    }
                    // Error léxico
                    else {
                        throw new Exception("Caracter no reconocido: '" + c + "'");
                    }
            }
        }

        // Token final
        tokens.add(new Token(TipoToken.EOF, "$"));
        return tokens;
    }

    // =============================================================
    // Helpers
    // =============================================================

    private boolean isAtEnd() {
        return pos >= source.length();
    }

    private char advance() {
        return source.charAt(pos++);
    }

    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(pos);
    }

    private void addToken(TipoToken tipo, String lexema) {
        tokens.add(new Token(tipo, lexema));
    }

    // =============================================================
    // Reconocer STRINGS
    // =============================================================
    private void scanString() throws Exception {
        StringBuilder sb = new StringBuilder();

        while (!isAtEnd() && peek() != '"') {
            sb.append(advance());
        }

        if (isAtEnd()) {
            throw new Exception("Cadena sin cerrar");
        }

        advance(); // cerrar comillas

        addToken(TipoToken.STRING, sb.toString());
    }

    // =============================================================
    // Reconocer NÚMEROS
    // =============================================================
    private void scanNumber(char first) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);

        while (!isAtEnd() && isDigit(peek())) {
            sb.append(advance());
        }

        addToken(TipoToken.NUMBER, sb.toString());
    }

    // =============================================================
    // Reconocer IDENTIFICADORES y palabra reservada NULL
    // =============================================================
    private void scanIdentifier(char first) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);

        while (!isAtEnd() && (isLetter(peek()) || isDigit(peek()) || peek() == '_')) {
            sb.append(advance());
        }

        String lexema = sb.toString();

        // Palabra reservada
        if (lexema.equals("null")) {
            addToken(TipoToken.NULL, lexema);
        } else {
            addToken(TipoToken.IDENTIFIER, lexema);
        }
    }

    // =============================================================
    // Verificadores
    // =============================================================
    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') ||
               (c >= 'A' && c <= 'Z');
    }
}
