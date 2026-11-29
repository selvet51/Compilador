package com.mycompany.compilador;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tabla de símbolos en memoria. Reemplaza las llamadas a MySQL que se hacían durante el análisis
 * (una conexión nueva por cada consulta), que eran lo que más tardaba.
 *
 * Imita exactamente a los procedimientos almacenados de resources/23130417.sql:
 * - Los ids se comparan como lo hace MySQL con su collation por defecto (utf8mb4_0900_ai_ci):
 *   sin distinguir mayúsculas ni acentos ("#Dñandú" = "#DNANDU").
 * - Los UPDATE afectan a todas las filas con ese id (en cualquier ámbito), igual que en el SQL.
 * - Un valor más largo que su columna VARCHAR hace fallar la llamada sin cambiar nada (modo estricto).
 *
 * Al terminar el análisis, ConexionDB copia la tabla a la base de datos en un solo viaje.
 */
public class TablaSimbolos {

    private static final int MAX_ID = 50, MAX_TIPO = 15, MAX_CLASE = 30, MAX_TAMANO = 20, MAX_PERTENECE = 50;
    private static final Pattern MARCAS = Pattern.compile("\\p{M}+");

    /** Filas en orden de inserción (el id_tabla de la base de datos). */
    private final List<Simbolo> filas = new ArrayList<>();
    /** Clave de comparación de cada fila, en el mismo orden que filas. */
    private final List<String> claves = new ArrayList<>();

    /** Clave de comparación al estilo utf8mb4_0900_ai_ci: sin acentos y en minúsculas. */
    static String clave(String texto) {
        if (texto == null) {
            return null;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) > 127) {
                texto = MARCAS.matcher(Normalizer.normalize(texto, Normalizer.Form.NFD)).replaceAll("");
                break;
            }
        }
        return texto.toLowerCase(Locale.ROOT);
    }

    /** Si el valor no cabe en un VARCHAR(max): en modo estricto MySQL rechaza toda la llamada. */
    private static boolean excede(String valor, int max) {
        return valor != null && valor.codePointCount(0, valor.length()) > max;
    }

    /** Ámbitos de todas las filas con ese id (procedimientos verificarSimbolo y buscarPorId). */
    public List<Integer> ambitosDe(String id) {
        List<Integer> ambitos = new ArrayList<>();
        if (id == null || excede(id, MAX_ID)) {
            return ambitos;
        }
        String c = clave(id);
        for (int i = 0; i < filas.size(); i++) {
            if (claves.get(i).equals(c)) {
                ambitos.add(filas.get(i).getAmbito());
            }
        }
        return ambitos;
    }

    /** Procedimiento insertarVariable. */
    public boolean insertarVariable(String id, String tipo, String clase, int ambito, int linea) {
        if (id == null || excede(id, MAX_ID) || excede(tipo, MAX_TIPO) || excede(clase, MAX_CLASE)) {
            return false;
        }
        agregar(new Simbolo(id, tipo, clase, ambito, linea));
        return true;
    }

    /** Procedimiento insertarParametro: inserta el parámetro y suma 1 a numero_parametros de las filas de la función. */
    public boolean insertarParametro(String id, String tipo, String clase, int ambito, String perteneceFuncion,
            int numeroParametros, int linea) {
        if (id == null || excede(id, MAX_ID) || excede(tipo, MAX_TIPO) || excede(clase, MAX_CLASE)
                || excede(perteneceFuncion, MAX_PERTENECE)) {
            return false;
        }
        Simbolo parametro = new Simbolo(id, tipo, clase, ambito, linea);
        parametro.setPertenece_funcion(perteneceFuncion);
        parametro.setNumero_parametros(numeroParametros);
        agregar(parametro);
        for (Simbolo fila : filasCon(perteneceFuncion)) {
            fila.setNumero_parametros(fila.getNumero_parametros() + 1);
        }
        return true;
    }

    /** Procedimiento aumentarArreglo: todas las filas con ese id pasan a ser Arreglo. */
    public boolean aumentarArreglo(String id, String tamanoArreglo, int dimensionArreglo) {
        if (excede(id, MAX_ID) || excede(tamanoArreglo, MAX_TAMANO)) {
            return false;
        }
        for (Simbolo fila : filasCon(id)) {
            fila.setTamaño_arreglo(tamanoArreglo);
            fila.setDimension_arreglo(dimensionArreglo);
            fila.setClase("Arreglo");
        }
        return true;
    }

    /** Procedimiento actualizarAmbitoFuncion. */
    public boolean actualizarAmbitoFuncion(String id, String perteneceFuncion) {
        if (excede(id, MAX_ID) || excede(perteneceFuncion, MAX_PERTENECE)) {
            return false;
        }
        for (Simbolo fila : filasCon(id)) {
            fila.setPertenece_funcion(perteneceFuncion);
        }
        return true;
    }

    /** Procedimiento asignarRegistro: solo la fila con ese id en ese ámbito. */
    public boolean asignarRegistro(String id, int ambito, String registro) {
        if (excede(id, MAX_ID) || excede(registro, MAX_PERTENECE)) {
            return false;
        }
        for (Simbolo fila : filasCon(id)) {
            if (fila.getAmbito() == ambito) {
                fila.setPertenece_funcion(registro);
            }
        }
        return true;
    }

    /** Todas las filas en orden de inserción (procedimientos mostrarSimbolos y mostrarFinal). */
    public List<Simbolo> getSimbolos() {
        return filas;
    }

    public int contar() {
        return filas.size();
    }

    /**
     * Procedimiento tablaAmbitos: por ámbito, [ámbito, Bin, Dec, Oct, Hex, Real, Exp, Cadena, Booleano].
     * Los ámbitos sin símbolos quedan en 0.
     */
    public int[][] tablaAmbitos(int numeroAmbitos) {
        int[][] tabla = new int[numeroAmbitos][9];
        for (int k = 0; k < numeroAmbitos; k++) {
            tabla[k][0] = k;
        }
        for (Simbolo fila : filas) {
            int columna = columnaTipo(fila.getTipo());
            if (columna > 0) {
                tabla[fila.getAmbito()][columna]++;
            }
        }
        return tabla;
    }

    /**
     * Procedimiento ObtenerTotalesSimbolos (sus primeras 8 columnas). Igual que en el SQL,
     * Bin, Oct, Hex y Exp siempre van en 0.
     */
    public int[] totales() {
        int[] totales = new int[8];
        for (Simbolo fila : filas) {
            int columna = columnaTipo(fila.getTipo());
            if (columna == 2 || columna == 5 || columna == 7 || columna == 8) {
                totales[columna - 1]++;
            }
        }
        return totales;
    }

    private static int columnaTipo(String tipo) {
        switch (tipo) {
            case "Binario": return 1;
            case "Entero": return 2;
            case "Octal": return 3;
            case "Hexadecimal": return 4;
            case "Real": return 5;
            case "Exponencial": return 6;
            case "Cadena": return 7;
            case "Booleano": return 8;
            default: return 0;
        }
    }

    private void agregar(Simbolo simbolo) {
        filas.add(simbolo);
        claves.add(clave(simbolo.getId()));
    }

    /** Filas cuyo id coincide (WHERE id = ?); ninguna si el id es null. */
    private List<Simbolo> filasCon(String id) {
        List<Simbolo> resultado = new ArrayList<>();
        if (id == null) {
            return resultado;
        }
        String c = clave(id);
        for (int i = 0; i < filas.size(); i++) {
            if (claves.get(i).equals(c)) {
                resultado.add(filas.get(i));
            }
        }
        return resultado;
    }
}
