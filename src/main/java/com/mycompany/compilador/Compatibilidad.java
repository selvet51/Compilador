package com.mycompany.compilador;

import java.io.BufferedReader;
import java.io.FileReader;

/**
 * Matriz de compatibilidad de tipos (resources/COMPATIBILIDAD.csv).
 *
 * El archivo trae 8 tablas de 9 filas cada una, en este orden: SUMA, RESTA, MULT,
 * DIV, REL, REL2, LOG y RESTO. Cada fila es: tabla, tipo izquierdo y el resultado
 * para cada tipo derecho. Los tipos se indexan igual que las columnas del CSV:
 * 0 Bin, 1 Dec, 2 Oct, 3 Hex, 4 Real, 5 Exp, 6 Cadena, 7 Boolean, 8 Variant.
 *
 * Valores de la matriz: mayor a 500 = error, negativo = tipo resultante
 * (-1 Bin ... -8 Boolean), 0 = Variant.
 */
public class Compatibilidad {

    public static final int VARIANT = 8;

    public static final int SUMA = 0, RESTA = 1, MULT = 2, DIV = 3, REL = 4, REL2 = 5, LOG = 6, RESTO = 7;
    private static final String[] NOMBRES_TABLAS = {"SUMA", "RESTA", "MULT", "DIV", "REL", "REL2", "LOG", "RESTO"};

    private static final int[] TOKEN_TEMPORAL = {-110, -111, -112, -113, -114, -115, -116, -117, -118};

    private static final int NUM_TIPOS = 9;

    /** Matriz ya convertida a enteros: [tabla * 9 + izquierdo][derecho]. Se lee una sola vez por ejecución. */
    private static final int[][] MATRIZ = cargar();

    private static int[][] cargar() {
        int numFilas = NOMBRES_TABLAS.length * NUM_TIPOS;
        String[][] filas = new String[numFilas][];
        int i = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader("resources/COMPATIBILIDAD.csv"))) {
            reader.readLine(); // encabezado
            String line;
            while ((line = reader.readLine()) != null && i < numFilas) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                filas[i] = line.split(",");
                i++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // Si alguien cambia el orden de las tablas en el CSV, se avisa en lugar de leer mal.
        for (int tabla = 0; tabla < NOMBRES_TABLAS.length; tabla++) {
            String[] fila = filas[tabla * NUM_TIPOS];
            if (fila == null || !NOMBRES_TABLAS[tabla].equals(fila[0].trim())) {
                System.err.println("COMPATIBILIDAD.csv: se esperaba la tabla " + NOMBRES_TABLAS[tabla]
                        + " en la fila " + (tabla * NUM_TIPOS + 2) + " del archivo.");
            }
        }
        int[][] matriz = new int[numFilas][];
        for (int f = 0; f < numFilas; f++) {
            if (filas[f] == null) {
                continue;
            }
            matriz[f] = new int[NUM_TIPOS];
            for (int derecho = 0; derecho < NUM_TIPOS; derecho++) {
                matriz[f][derecho] = Integer.parseInt(filas[f][2 + derecho].trim());
            }
        }
        return matriz;
    }

    /** Valor crudo de la matriz para (tabla, izquierdo, derecho). */
    public int consultar(int tabla, int izquierdo, int derecho) {
        return MATRIZ[tabla * NUM_TIPOS + izquierdo][derecho];
    }

    /** Tabla que le toca a un operador, o -1 si no hay tabla para él. */
    public static int tablaDeOperador(int tokenOperador) {
        switch (tokenOperador) {
            case -11: return SUMA;                                     // +
            case -12: return RESTA;                                    // -
            case -13: return MULT;                                     // *
            case -14: return DIV;                                      // /
            case -20: case -21: case -22: case -23:
                return REL;                                            // <, >, <=, >=
            case -24: case -25: return REL2;                           // ==, !=
            case -30: case -31: case -4: case -5: case -72: return LOG; // &&, ||, |, &, # (xor lógico)
            case -15: case -6:
            case -17: case -18: case -19: return RESTO;                // %, ^, <<, >>, >>>
            default: return -1;
        }
    }

    /** Índice de tipo (0 a 8) de un token operando; Variant si no se reconoce. */
    public static int tipoDeToken(int numeroToken) {
        switch (numeroToken) {
            case -54: case -61: case -110: return 0;
            case -55: case -62: case -111: return 1;
            case -56: case -63: case -112: return 2;
            case -57: case -64: case -113: return 3;
            case -58: case -65: case -114: return 4;
            case -59: case -66: case -115: return 5;
            case -53: case -60: case -116: return 6;
            case -69: case -70: case -67: case -117: return 7;
            default: return VARIANT;
        }
    }

    /**
     * Si un valor de tipo tipoValor cabe en una variable de tipo tipoVariable.
     * Solo se permite el mismo tipo o ensanchar (Dec a Real o Exp, Real a Exp);
     * Variant nunca da error para no repetir errores en cascada.
     */
    public static boolean cabe(int tipoVariable, int tipoValor) {
        if (tipoVariable == VARIANT || tipoValor == VARIANT || tipoVariable == tipoValor) {
            return true;
        }
        if (tipoValor == 1) {                       // Dec
            return tipoVariable == 4 || tipoVariable == 5;
        }
        if (tipoValor == 4) {                       // Real
            return tipoVariable == 5;
        }
        return false;
    }

    /** Convierte el valor de la matriz (negativo o 0) a índice de tipo. */
    public static int tipoDeResultado(int valor) {
        return valor < 0 ? -valor - 1 : VARIANT;
    }

    /** Nombre del tipo como aparece en la hoja "Semántica 1": TBin, TDec, ... TVariant. */
    public static String nombreTipo(int tipo) {
        return NOMBRES_TIPO[tipo];
    }

    private static final String[] NOMBRES_TIPO = {"TBin", "TDec", "TOct", "THex", "TReal", "Texp", "TCadena", "TBoolean", "TVariant"};

    public static int tokenTemporal(int tipo) {
        return TOKEN_TEMPORAL[tipo];
    }

    /** Prefijo de los temporales en el código intermedio: TBin, TDec, TOct, THex, TReal, Texp, TCadena, TBoolean, TVariant. */
    public static String prefijoTemporal(int tipo) {
        return NOMBRES_TIPO[tipo]; // los mismos nombres que en la hoja "Semántica 1"
    }
}
