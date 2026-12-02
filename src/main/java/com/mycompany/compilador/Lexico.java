package com.mycompany.compilador;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;


public class Lexico {

    /** Nombre del Excel que se genera en la carpeta del proyecto (y nombre por defecto al guardarlo en otra parte). */
    public static final String NOMBRE_EXCEL = "Carlos Tamayo - CI.xlsx";

    /** Filas de cada hoja que se mantienen en memoria antes de pasarlas al archivo temporal. */
    private static final int FILAS_EN_MEMORIA = 200;

    // ===== Tablas que no cambian: se preparan una sola vez por ejecución =====

    /** Matriz de transiciones (resources/Matriz Java.csv) ya convertida a enteros. */
    private static final int[][] MATRIZ = cargarMatriz();

    /** Columna de la matriz para cada carácter (0 = carácter no reconocido). */
    private static final int[] COLUMNA = new int[Character.MAX_VALUE + 1];

    /**
     * Token de cada palabra reservada del lenguaje. Cualquier otra palabra sin prefijo es un id (-109), incluidas
     * las de JavaScript que el lenguaje no usa (let, const, class, length...), igual que en el compilador de Meza.
     */
    private static final Map<String, Integer> TOKEN_PALABRA = new HashMap<>();
    /** Palabra de cada token de palabra reservada (índice = -token); null si no es palabra. */
    private static final String[] PALABRA_DE_TOKEN = new String[110];

    /**
     * Columna de la hoja "Contadores" que suma cada token (índice = -numeroToken). 0 = no se cuenta.
     * Los comentarios (columna 10) y las palabras reservadas (columna 11) se cuentan al leerlos.
     */
    private static final int[] COLUMNA_CONTADOR = new int[110];

    private static final int COL_COMENTARIOS = 10, COL_RESERVADAS = 11, NUM_CONTADORES = 33;

    static {
        asignarColumna("+-~*|&^,.;:/%<>=!?{}[]()\"'@#$¿¡_", 2); // del 2 al 33, en este orden
        asignarColumna("\n", 34);
        asignarColumna("\t", 35);
        asignarColumna(" ", 36);
        asignarColumnaFija("Aa", 37);
        asignarColumnaFija("B", 38);
        asignarColumnaFija("b", 39);
        asignarColumnaFija("Cc", 40);
        asignarColumnaFija("D", 41);
        asignarColumnaFija("dEeFf", 42);
        asignarColumnaFija("GgHhIiJjKk", 43);
        asignarColumnaFija("Ll", 44);
        asignarColumnaFija("MmNnÑñ", 45);
        asignarColumnaFija("O", 46);
        asignarColumnaFija("o", 47);
        asignarColumnaFija("áÁéÉíÍóÓúÚPpQqRrSsTtUuVvWw", 48);
        asignarColumnaFija("X", 49);
        asignarColumnaFija("x", 50);
        asignarColumnaFija("YyZz–—", 51);
        asignarColumnaFija("01", 52);
        asignarColumnaFija("234567", 53);
        asignarColumnaFija("89", 54);

        // Posición i = token -69 - i (los null son números que no corresponden a una palabra).
        String[] palabras = {"true", "false", "null", null, "reg", "var", "def", null, "main", "CLEAR", "SQRT", "POW",
            "SQRTV", "STRLEN", "concat", "copy", "val", "str", "sin", "cos", "tan", "chr", "pred", "succ", "inc", "dec",
            "sqr", "Console.read", "Console.log", "if", "while", "do", "return", "for", "switch", "else", "elseif",
            "break", "default", "case"};
        for (int i = 0; i < palabras.length; i++) {
            if (palabras[i] != null) {
                TOKEN_PALABRA.put(palabras[i], -69 - i); // true = -69 ... case = -108
                PALABRA_DE_TOKEN[69 + i] = palabras[i];
            }
        }
        TOKEN_PALABRA.put("console.read", -96);
        TOKEN_PALABRA.put("console.log", -97);

        // Identificadores
        for (int t = 60; t <= 67; t++) {
            COLUMNA_CONTADOR[t] = t - 59;             // -60 Cadena ... -67 Booleanas: columnas 1 a 8
        }
        COLUMNA_CONTADOR[109] = 9;                    // Registros
        // Constantes
        for (int t = 53; t <= 59; t++) {
            COLUMNA_CONTADOR[t] = t - 41;             // -53 Cadena ... -59 Exponencial: columnas 12 a 18
        }
        COLUMNA_CONTADOR[69] = COLUMNA_CONTADOR[70] = 19; // true, false
        COLUMNA_CONTADOR[71] = 20;                    // null
        // Operadores
        contarRango(1, 2, 21);                        // Postfix
        contarRango(3, 6, 22);                        // Lógicos binarios
        contarRango(7, 10, 23);                       // Control
        contarRango(11, 15, 24);                      // Matemáticos
        COLUMNA_CONTADOR[72] = 24;                    // #
        contarRango(16, 16, 25);                      // Exponente
        contarRango(17, 19, 26);                      // Turno
        contarRango(20, 26, 27);                      // Relacionales
        contarRango(27, 28, 28);                      // Sin igualdad de conversión
        contarRango(29, 31, 29);                      // Lógicos
        contarRango(32, 32, 30);                      // Ternario
        contarRango(33, 44, 31);                      // Asignación
        contarRango(45, 50, 32);                      // Agrupamiento
    }

    /** Asigna columnas consecutivas: el primer carácter a desde, el segundo a desde + 1, etc. */
    private static void asignarColumna(String caracteres, int desde) {
        for (int i = 0; i < caracteres.length(); i++) {
            COLUMNA[caracteres.charAt(i)] = desde + i;
        }
    }

    /** Asigna la misma columna a todos los caracteres. */
    private static void asignarColumnaFija(String caracteres, int columna) {
        for (int i = 0; i < caracteres.length(); i++) {
            COLUMNA[caracteres.charAt(i)] = columna;
        }
    }

    private static void contarRango(int desde, int hasta, int columna) {
        for (int t = desde; t <= hasta; t++) {
            COLUMNA_CONTADOR[t] = columna;
        }
    }

    private static int[][] cargarMatriz() {
        List<int[]> filas = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("resources/Matriz Java.csv"))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] celdas = linea.split(",");
                int[] fila = new int[celdas.length];
                for (int i = 0; i < celdas.length; i++) {
                    fila[i] = Integer.parseInt(celdas[i].trim());
                }
                filas.add(fila);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return filas.toArray(new int[0][]);
    }

    /**
     * Carga las tablas del compilador y las clases de Apache POI y del driver de MySQL sin escribir
     * nada en disco ni en la base de datos. La ventana lo llama en segundo plano al abrir, para que la
     * primera compilación no pague ese tiempo.
     */
    public static void precalentar() throws Exception {
        Class.forName(Sintaxis.class.getName());
        Class.forName(Compatibilidad.class.getName());
        SXSSFWorkbook wb = new SXSSFWorkbook(FILAS_EN_MEMORIA);
        try {
            Sheet[] hojas = {wb.createSheet("Tokens"), wb.createSheet("Errores"), wb.createSheet("Contadores")};
            escribirEncabezados(wb, hojas[0], hojas[1], hojas[2]);
            Row row = hojas[0].createRow(1);
            row.createCell(0).setCellValue(1);
            row.createCell(1).setCellValue("x");
            wb.write(OutputStream.nullOutputStream());
        } finally {
            wb.dispose();
            wb.close();
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignorado) {
            // sin driver no hay nada que precargar
        }
    }

    // ===== Estado de cada análisis =====

    private List<Token> listaTokens = new ArrayList<>();
    private List<Error> listaErrores = new ArrayList<>();
    private boolean sintaxisDetenida;
    /**
     * Cadena que sigue abierta al terminar el archivo (termina en "\" sin salto de línea final): error 501 que,
     * como en el compilador de Meza, se lista después de los errores de sintaxis. null si no hubo.
     */
    private Error errorCadenaFinal;

    /** Agrega un error léxico. Los errores léxicos no cortan el código intermedio (como en Meza). */
    private void errorLexico(Error error) {
        listaErrores.add(error);
    }

    public void consultar(String texto) throws IOException {
        listaTokens = new ArrayList<>();
        listaErrores = new ArrayList<>();
        errorCadenaFinal = null;
        int[] contadores = new int[NUM_CONTADORES];

        analizarLexico(texto, contadores);

        // Libro "en streaming": las filas se van escribiendo a disco y no se guarda todo el libro en memoria
        // (con programas grandes era lo más lento). Todas las hojas se llenan de arriba hacia abajo.
        SXSSFWorkbook wb = new SXSSFWorkbook(FILAS_EN_MEMORIA);
        Sheet sheetTokens = wb.createSheet("Tokens");
        Sheet sheetErrores = wb.createSheet("Errores");
        Sheet sheetContadores = wb.createSheet("Contadores");
        escribirEncabezados(wb, sheetTokens, sheetErrores, sheetContadores);

        int fila = 1;
        for (Token token : listaTokens) {
            int numeroToken = token.getNumeroToken();
            Row row = sheetTokens.createRow(fila++);
            row.createCell(0).setCellValue(numeroToken);
            row.createCell(1).setCellValue(token.getLexema());
            row.createCell(2).setCellValue(token.getLinea());
            if (numeroToken < 0 && -numeroToken < COLUMNA_CONTADOR.length && COLUMNA_CONTADOR[-numeroToken] > 0) {
                contadores[COLUMNA_CONTADOR[-numeroToken]]++;
            }
        }

        // En la columna "Errores" de los contadores van solo los errores léxicos.
        contadores[0] = listaErrores.size() + (errorCadenaFinal != null ? 1 : 0);
        Row rowContadores = sheetContadores.createRow(2);
        for (int c = 0; c < NUM_CONTADORES; c++) {
            rowContadores.createCell(c).setCellValue(contadores[c]);
        }

        Sintaxis sintaxis = new Sintaxis(wb);
        listaErrores.addAll(sintaxis.analizarSintaxis(new ArrayList<>(listaTokens)));
        if (errorCadenaFinal != null) {
            listaErrores.add(errorCadenaFinal);
        }
        sintaxisDetenida = sintaxis.isDetenida();

        fila = 1;
        for (Error error : listaErrores) {
            Row row = sheetErrores.createRow(fila++);
            row.createCell(0).setCellValue(error.getNumeroError());
            row.createCell(1).setCellValue(error.getDescripcion());
            row.createCell(2).setCellValue(error.getLexema());
            row.createCell(3).setCellValue(error.getTipoError());
            row.createCell(4).setCellValue(error.getLinea());
        }

        try (OutputStream salida = new BufferedOutputStream(new FileOutputStream(NOMBRE_EXCEL))) {
            wb.write(salida);
        } finally {
            wb.dispose(); // borra los archivos temporales
            wb.close();
        }
    }

    /** Recorre el texto con la matriz de transiciones y llena las listas de tokens y errores léxicos. */
    private void analizarLexico(String texto, int[] contadores) throws IOException {
        int estadoActual = 0, lineaActual = 1;
        StringBuilder lexemaActual = new StringBuilder();
        boolean enComentario = false;
        boolean escapado = false; // dentro de una cadena, el carácter anterior fue "\"

        try (BufferedReader reader = new BufferedReader(new StringReader(texto))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String actuales = linea + "\n";
                for (int j = 0; j < actuales.length(); j++) {
                    char caracterActual = actuales.charAt(j);
                    int columna = COLUMNA[caracterActual];

                    if (esCadena(estadoActual)) {
                        if (escapado) {
                            // Secuencia de escape (\n, \t, \", \\, o "\" al final de la línea): el carácter
                            // escapado siempre es parte de la cadena, aunque sea una comilla o un salto de línea.
                            columna = COLUMNA['a'];
                            escapado = false;
                        } else if (caracterActual == '\\') {
                            columna = COLUMNA['a'];
                            escapado = true;
                        } else if (columna == 0) {
                            columna = COLUMNA['a']; // dentro de una cadena se acepta cualquier carácter
                        }
                    } else if (columna == 0 && esComentario(estadoActual)) {
                        // Dentro de un comentario se acepta cualquier carácter: se trata como una letra.
                        columna = COLUMNA['a'];
                    }
                    if (columna != 0) {
                        estadoActual = MATRIZ[estadoActual][columna - 1];
                    } else {
                        // Carácter que no existe en el lenguaje: el error lleva solo ese carácter y el carácter no
                        // entra al lexema que se estaba formando (así "#Dx€" deja el token #Dx limpio, como en Meza).
                        errorLexico(new Error(500, lineaActual, String.valueOf(caracterActual), TipoError.LÉXICO));
                        continue;
                    }

                    if (estadoActual >= 500) {
                        errorLexico(new Error(estadoActual, lineaActual, lexemaActual.toString() + caracterActual, TipoError.LÉXICO));
                        estadoActual = 0;
                        lexemaActual.setLength(0);
                        if (caracterActual != '_') {
                            j--; // se vuelve a leer el carácter desde el estado 0
                        }
                        enComentario = false;
                    }
                    if (estadoActual == 25 || estadoActual == 26) {
                        enComentario = true;
                    }
                    if (estadoActual < 0) {
                        String lexema = lexemaActual.toString();
                        if (estadoActual == -51 || estadoActual == -52) {
                            contadores[COL_COMENTARIOS]++;
                        } else if (estadoActual != -68) {
                            listaTokens.add(new Token(estadoActual, lexema, lineaActual));
                        } else if (TOKEN_PALABRA.containsKey(lexema)) {
                            listaTokens.add(new Token(TOKEN_PALABRA.get(lexema), lexema, lineaActual));
                            if (!lexema.equals("true") && !lexema.equals("false") && !lexema.equals("null")) {
                                contadores[COL_RESERVADAS]++;
                            }
                        } else {
                            // Id sin prefijo (registro o procedimiento). También las palabras de JavaScript que el
                            // lenguaje no usa (let, const, class, length...): como en el compilador de Meza, son ids.
                            listaTokens.add(new Token(-109, lexema, lineaActual));
                        }
                        estadoActual = 0;
                        lexemaActual.setLength(0);
                        j--; // el carácter que cerró el token se vuelve a leer
                        enComentario = false;
                    } else if (estadoActual != 0) {
                        lexemaActual.append(caracterActual);
                    }
                }
                lineaActual++;
            }
        }

        if (enComentario) {
            errorLexico(new Error(514, lineaActual, lexemaActual.toString(), TipoError.LÉXICO));
        } else if (esCadena(estadoActual)) {
            // Solo llega aquí una cadena cuyo último carácter es "\" sin salto de línea final: el salto que se
            // agrega a cada línea quedó escapado. Se quita del lexema; la línea es la de la cadena.
            String lexema = lexemaActual.toString();
            if (lexema.endsWith("\n")) {
                lexema = lexema.substring(0, lexema.length() - 1);
            }
            errorCadenaFinal = new Error(501, lineaActual - 1, lexema, TipoError.LÉXICO);
        }
    }

    /** Texto de una palabra reservada a partir de su número de token (null si el token no es una palabra). */
    static String palabraDeToken(int token) {
        int indice = -token;
        return indice > 0 && indice < PALABRA_DE_TOKEN.length ? PALABRA_DE_TOKEN[indice] : null;
    }

    // Estados de la matriz dentro de una cadena: 55 = entre comillas dobles, 57 = entre comillas simples.
    private static boolean esCadena(int estado) {
        return estado == 55 || estado == 57;
    }

    // Estados de la matriz dentro de un comentario: 24 = comentario de línea, 25 y 26 = comentario de bloque.
    private static boolean esComentario(int estado) {
        return estado == 24 || estado == 25 || estado == 26;
    }

    private static final String[] ENCABEZADO_GRUPOS = {"Errores", "Identificadores", null, null, null, null, null, null,
        null, null, null, "Palabras Reservadas", "Constantes", null, null, null, null, null, null, null, null,
        "Operadores de Postfix", "Operadores Lógicos Binarios", "Operadores de Control", "Operadores Matemáticos",
        "Operadores Exponente", "Operadores de Turno", "Operadores Relacionales", "Operadores sin Igualdad de Conversión",
        "Operadores Lógicos", "Operadores Ternarios", "Operadores de Asignación", "Operadores de Agrupamiento"};

    private static final String[] ENCABEZADO_TIPOS = {null, "Cadena", "Numérica Binario", "Numérica Decimal",
        "Numérica Octal", "Numérica Hexadecimal", "Real", "Exponencial", "Booleanas", "Registros", "Comentarios", null,
        "Cadena", "Numérica Binario", "Numérica Decimal", "Numérica Octal", "Numérica Hexadecimal", "Real",
        "Exponencial", "Booleanas", "Nula"};

    /** Ancho de cada columna de la hoja "Contadores" (0 = el ancho por defecto). */
    private static final int[] ANCHOS_CONTADORES = {0, 0, 4000, 4000, 4000, 5000, 0, 4000, 4000, 4000, 4000, 5000, 0,
        4000, 4000, 4000, 5000, 0, 4000, 4000, 0, 5000, 5000, 5000, 5000, 5000, 5000, 5000, 6000, 5000, 5000, 5000, 5000};

    private static void escribirEncabezados(Workbook wb, Sheet sheetTokens, Sheet sheetErrores, Sheet sheetContadores) {
        Row row1 = sheetTokens.createRow(0);
        row1.createCell(0).setCellValue("Estado");
        row1.createCell(1).setCellValue("Lexema");
        row1.createCell(2).setCellValue("Linea");
        sheetTokens.setColumnWidth(1, 15000);

        CellStyle centrado = wb.createCellStyle();
        centrado.setAlignment(HorizontalAlignment.CENTER);
        centrado.setVerticalAlignment(VerticalAlignment.CENTER);
        String[] encabezadoErrores = {"Estado", "Descripción", "Lexema", "Tipo", "Línea"};
        Row row2 = sheetErrores.createRow(0);
        for (int c = 0; c < encabezadoErrores.length; c++) {
            Cell cell = row2.createCell(c);
            cell.setCellStyle(centrado);
            cell.setCellValue(encabezadoErrores[c]);
        }
        sheetErrores.setColumnWidth(1, 90 * 256);

        for (int c = 0; c < ANCHOS_CONTADORES.length; c++) {
            if (ANCHOS_CONTADORES[c] > 0) {
                sheetContadores.setColumnWidth(c, ANCHOS_CONTADORES[c]);
            }
        }

        //(filaInicio, filaFin, colInicio, colFin)
        sheetContadores.addMergedRegion(new CellRangeAddress(0, 1, 0, 0));   // Errores
        sheetContadores.addMergedRegion(new CellRangeAddress(0, 0, 1, 9));   // Identificadores
        sheetContadores.addMergedRegion(new CellRangeAddress(0, 1, 11, 11)); // Palabras Reservadas
        sheetContadores.addMergedRegion(new CellRangeAddress(0, 0, 12, 20)); // Constantes
        for (int c = 21; c <= 32; c++) {
            sheetContadores.addMergedRegion(new CellRangeAddress(0, 1, c, c)); // cada tipo de operador
        }

        CellStyle style = wb.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Row row3 = sheetContadores.createRow(0);
        for (int c = 0; c < ENCABEZADO_GRUPOS.length; c++) {
            if (ENCABEZADO_GRUPOS[c] != null) {
                Cell cell = row3.createCell(c);
                cell.setCellStyle(style);
                cell.setCellValue(ENCABEZADO_GRUPOS[c]);
            }
        }

        Row row4 = sheetContadores.createRow(1);
        for (int c = 0; c < ENCABEZADO_TIPOS.length; c++) {
            if (ENCABEZADO_TIPOS[c] != null) {
                row4.createCell(c).setCellValue(ENCABEZADO_TIPOS[c]);
            }
        }
    }

    public List<Token> getListaTokens() {
        return listaTokens;
    }

    public List<Error> getListaErrores() {
        return listaErrores;
    }

    /** Si el análisis sintáctico se detuvo antes de llegar al final del programa. */
    public boolean isSintaxisDetenida() {
        return sintaxisDetenida;
    }
}
