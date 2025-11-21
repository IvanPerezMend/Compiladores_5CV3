public class EmailParser {
    private String input; // Cadena que contiene el email a analizar
    private int pos;      // Posición actual dentro de la cadena (índice del parser)

    public EmailParser(String input) {
        // normalizamos la entrada 
        this.input = input.toLowerCase().trim();
        this.pos = 0; // El análisis en posición 0
    }

    // peek(): devuelve el carácter actual sin consumirlo
    private char peek() {
        if (pos < input.length()) return input.charAt(pos);
        return '\0'; // Si ya no hay caracteres -> retorna el carácter nulo
    }
/*
**********GRAMATICA****************
EMAIL   → LOCAL "@" DOMINIO
LOCAL   → PALABRA
DOMINIO → PALABRA "." EXT
PALABRA → LETRA PALABRA | LETRA
EXT     → "com" | "mx" | "org"
LETRA   → a | b | c | ... | z
*/

    // consume(c): avanza solo si el siguiente carácter es 'c'
    private void consume(char c) {
        if (peek() == c) {
            pos++; // se avanza a la siguiente posición
        } else {
            // Si el carácter no coincide, se lanza un error sintáctico
            throw new RuntimeException("Error: esperaba '" + c + "' en posición " + pos);
        }
    }

    // Regla gramatical:
    // EMAIL → LOCAL "@" DOMINIO
    public void parseEmail() {
        parseLocal();   // analiza la parte local antes del @
        consume('@');   // verifica el @
        parseDominio(); // analiza la parte del dominio después del @
    }

    // LOCAL → PALABRA
    private void parseLocal() {
        parsePalabra(); // una palabra formada por letras
    }

    // DOMINIO → PALABRA "." EXT
    private void parseDominio() {
        parsePalabra(); // primera parte del dominio (ej. "gmail")
        consume('.');   // debe venir un punto '.'
        parseExt();     // verificar extensión válida (com, mx, org)
    }

    // PALABRA → LETRA PALABRA | LETRA
    // Es decir: una letra seguida de más letras opcionales (una o más letras)
    private void parsePalabra() {
        parseLetra(); // primera letra obligatoria
        // Mientras sigan habiendo letras, seguir consumiendo
        while (Character.isLetter(peek())) {
            parseLetra();
        }
    }

    // EXT → "com" | "mx" | "org"
    // Verifica si la extensión es válida avanzando los caracteres correspondientes
    private void parseExt() {
        if (input.startsWith("com", pos)) {
            pos += 3; // consumir "com"
        } else if (input.startsWith("mx", pos)) {
            pos += 2; // consumir "mx"
        } else if (input.startsWith("org", pos)) {
            pos += 3; // consumir "org"
        } else {
            throw new RuntimeException("Error: extensión inválida en posición " + pos);
        }
    }

    // LETRA → a|b|c|...|z
    // Verifica que el carácter actual sea una letra minúscula
    private void parseLetra() {
        char c = peek();
        if (c >= 'a' && c <= 'z') {
            pos++; // avanzar si es una letra válida
        } else {
            throw new RuntimeException("Error: esperaba letra en posición " + pos);
        }
    }

    // Método público para iniciar el análisis completo
    public boolean parse() {
        parseEmail(); // ejecutar la regla principal
        return pos == input.length(); // verdadero solo si se consumió toda la cadena
    }

    public static void main(String[] args) {
        // Casos de prueba
        String[] tests = {
            "usuario@dominio.com",
            "abc@xyz.mx",
            "nombre@servidor.org",
            "mal@dominio.xyz" // inválido p
        };

        for (String test : tests) {
            EmailParser parser = new EmailParser(test);
            try {
                if (parser.parse()) {
                    System.out.println("\n"+ test + "' es un EMAIL válido.");
                } else {
                    System.out.println( test + "' es inválido.");
                }
            } catch (Exception e) {
                System.out.println( test + "' inválido: " + e.getMessage()+"\n");
            }
        }
    }
}
