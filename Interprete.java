import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class Interprete {

    static boolean existenErrores = false;

    // Parser con estado (solo uno durante toda la ejecución del REPL)
    static Parser parserGlobal = null;

    public static void main(String[] args) throws IOException {
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        for (;;) {
            System.out.print(">>> ");
            String linea = reader.readLine();
            if (linea == null) break; // Ctrl + D
            ejecutar(linea);
            existenErrores = false;
        }
    }

    private static void ejecutar(String source) {
        try {
            Scanner scanner = new Scanner(source);
            List<Token> tokens = scanner.scan();

            // Si aún no existe el parser, lo creamos
            if (parserGlobal == null) {
                parserGlobal = new Parser(tokens); 
            } else {
                // Si ya existe, solo actualizamos los tokens
                parserGlobal.resetTokens(tokens);
            }

            Object result = parserGlobal.parse();

            if (result != null) {
                System.out.println(result);
            }

        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
        }
    }

    static void error(int linea, String mensaje) {
        reportar(linea, "", mensaje);
    }

    private static void reportar(int linea, String posicion, String mensaje) {
        System.err.println(
                "[linea " + linea + "] Error " + posicion + ": " + mensaje
        );
        existenErrores = true;
    }

}
