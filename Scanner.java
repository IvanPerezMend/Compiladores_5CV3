import java.util.ArrayList;
import java.util.List;

public class Scanner {

    private final String source; //source--Texto que el usuario escribe 
    private final List<Token> tokens = new ArrayList<>(); //se guardan los tokens en una lista

    private int pos = 0; //inicializa en la posicion 0

    public Scanner(String source) {
        this.source = source;    //Guarda la frase del usuario para analizarla despues
    }

    public List<Token> scan() throws Exception {
        while (!isAtEnd()) {     ///Mientras no se llegue al final de la lista tomara el sig. caracter 
            char c = advance();  //y compara que tipo de token es 

            switch (c) {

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

                case ' ':
                case '\t':
                case '\r':
                case '\n':
                    break;

                
                // para texto en comillas 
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

        // se agrega simbolo de $ de terminacion de cadena 
        tokens.add(new Token(TipoToken.EOF, "$"));
        return tokens;
    }

    
    private boolean isAtEnd() {
        return pos >= source.length();
    }

    private char advance() {     ///avanza y devuelve el siguiente caracter 
        return source.charAt(pos++);
    }

    private char peek() {  ////mira el siguiente caracter sin avanzar
        if (isAtEnd()) return '\0';    ///representa el caracter nulo
        return source.charAt(pos); ///charAt----devuelve un caracter de un indice especifico 
    }

    private void addToken(TipoToken tipo, String lexema) { ///crea un nuevo token y lo pone en la lista 
        tokens.add(new Token(tipo, lexema));
    }

    
    // Reconocer strings y genera un token de tipo string 
    
    private void scanString() throws Exception {
        StringBuilder sb = new StringBuilder(); /// StringBuilder--- se encarga del manejo de cadenas de caracteres 
                                                ///lo modifica y lo guarda en memoria es decir es mutable 
        while (!isAtEnd() && peek() != '"') {
            sb.append(advance());    ////append----agrega los datos de tipo StringBuilder
        }

        if (isAtEnd()) {
            throw new Exception("Cadena sin cerrar");
        }

        advance(); // cerrar comillas

        addToken(TipoToken.STRING, sb.toString());
    }

   
    // Reconocer NÚMEROS
    
    private void scanNumber(char first) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);

        while (!isAtEnd() && isDigit(peek())) {
            sb.append(advance());
        }

        addToken(TipoToken.NUMBER, sb.toString());
    }

    
    // Reconocer IDENTIFICADORES y palabra reservada NULL
    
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

    // Verificadores
    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') ||
               (c >= 'A' && c <= 'Z');
    }
}
