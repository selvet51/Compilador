package com.mycompany.compilador;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Stack;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

/**
 *
 * @author selvet
 */
public class Sintaxis {

    // ===== Tablas que no cambian: se preparan una sola vez por ejecución =====

    /** Matriz sintáctica (resources/Matriz Sintaxis.csv) ya convertida a enteros: [no terminal - 1][columna - 1]. */
    private static final int[][] MATRIZ = cargarMatriz();

    /** Columna de la matriz sintáctica para cada token (índice = -numeroToken; 0 = el token no tiene columna). */
    private static final int[] COLUMNA = new int[1000];

    /** Código de error de cada no terminal (cada fila de la matriz usa uno solo): ERROR_FILA[no terminal - 1]. */
    private static final int[] ERROR_FILA = erroresPorFila();

    private static int[] erroresPorFila() {
        int[] errores = new int[MATRIZ.length];
        for (int f = 0; f < MATRIZ.length; f++) {
            for (int celda : MATRIZ[f]) {
                if (celda > 500) {
                    errores[f] = celda;
                    break;
                }
            }
        }
        return errores;
    }

    private static int[][] cargarMatriz() {
        List<int[]> filas = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("resources/Matriz Sintaxis.csv"))) {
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

    /*
     * Acciones semánticas que van en la pila sintáctica (números 800 en adelante):
     * 800/801 cerrar/abrir zona de declaración, 802/803 abrir/cerrar ámbito, 804 insertar variable,
     * 805 salida de arreglo, 806 contar dimensión, 807 insertar constante, 808 insertar función,
     * 809 insertar parámetro, 810 fin de parámetros, 811 verificar id, 812/813 iniciar/terminar expresión,
     * 814 operando, 815 operador, 816 reducir operación, 817 operador de asignación, 818 id de registro,
     * 819 registro de una variable, 820-823 índices de arreglo, 824-828 condiciones, 829-833 operadores
     * unarios, 834-838 switch, 839-845 for, 846/847 return, 848 fin de función, 849-852 llamadas,
     * 853-856 funciones predefinidas, 857-862 etiquetas y saltos del código intermedio, 864/865 constante con signo,
 * 866-871 Console.read y Console.log (866/871 abrir, 867/870 cerrar argumento, 869 abrir argumento, 868 cerrar).
     */

    /** Producciones de la gramática: PRODUCCIONES[n] es el lado derecho de la producción n (vacío = ε). */
    private static final int[][] PRODUCCIONES = {
        null, // no hay producción 0
        {17, -77, -49, -50, -45, 800, 13, 18, 801, -46}, // 1
        {}, // 2
        {-73, 818, -60, 802, -45, 809, -60, 19, 810, -46, 803, 17}, // 3
        {}, // 4
        {-7, 809, -60, 19}, // 5
        {-74, 20, 804, -60, 22, 23, 813, -9, 17}, // 6
        {}, // 7
        {-73, 819, -60}, // 8
        {}, // 9
        {-7, 806, -55, 21}, // 10
        {}, // 11
        {-47, 806, -55, 21, 805, -48}, // 12
        {}, // 13
        {-7, 20, 804, -60, 22, 23}, // 14
        {-75, 808, -60, 802, 2, 1, 803, 848, 813, -9, 17}, // 15
        {807, -60, -33, 814, 4, 24, 813, -9, 17}, // 16
        {}, // 17
        {-7, 807, -60, -33, 814, 4, 24}, // 18
        {}, // 19
        {813, -9, 13, 18}, // 20
        {-49, 809, -60, 19, 810, -50}, // 21
        {12, 25}, // 22
        {}, // 23
        {815, -20, 12, 816, 25}, // 24
        {815, -23, 12, 816, 25}, // 25
        {815, -22, 12, 816, 25}, // 26
        {815, -25, 12, 816, 25}, // 27
        {815, -24, 12, 816, 25}, // 28
        {815, -21, 12, 816, 25}, // 29
        {8}, // 30
        {-11, 864, 8}, // 31
        {-12, 865, 8}, // 32
        {6, 26}, // 33
        {}, // 34
        {815, -31, 6, 816, 26}, // 35
        {815, -4, 6, 816, 26}, // 36
        {3, 27}, // 37
        {}, // 38
        {815, -30, 3, 816, 27}, // 39
        {815, -5, 3, 816, 27}, // 40
        {814, 4}, // 41
        {811, -60, 28}, // 42
        {-49, 849, 29, 850, -50}, // 43
        {851, 5, 852, 41}, // 44
        {}, // 45
        {-7, 869, 5, 870, 30}, // 46 (869/870 solo actúan en los argumentos de Console)
        {}, // 47
        {16, 5, 32, 813}, // 48
        {}, // 49
        {14, 31}, // 50
        {}, // 51
        {16, 5, 32, 813}, // 52
        {}, // 53
        {-32, 5, -10, 5}, // 54
        {829, -1, 811, -60, 830, 28}, // 55
        {829, -2, 811, -60, 830, 28}, // 56
        {-49, 5, -50}, // 57
        {-29, -49, 831, 5, 833, -50}, // 58
        {-3, -49, 832, 5, 833, -50}, // 59
        {15}, // 60
        {-58}, // 61
        {-53}, // 62
        {9}, // 63
        {-69}, // 64
        {-70}, // 65
        {-59}, // 66
        {-71}, // 67
        {-54}, // 68
        {-55}, // 69
        {-56}, // 70
        {-57}, // 71
        {7, 33}, // 72
        {}, // 73
        {815, -6, 7, 33, 816}, // 74 (^ asocia a la derecha: a ^ b ^ c = a ^ (b ^ c))
        {10, 34}, // 75
        {}, // 76
        {815, -13, 10, 816, 34}, // 77
        {815, -14, 10, 816, 34}, // 78
        {815, -72, 10, 816, 34}, // 79
        {815, -15, 10, 816, 34}, // 80
        {11, 35}, // 81
        {}, // 82
        {815, -12, 11, 816, 35}, // 83
        {815, -11, 11, 816, 35}, // 84
        {815, -17, 11, 816, 35}, // 85
        {815, -18, 11, 816, 35}, // 86
        {815, -19, 11, 816, 35}, // 87
        {}, // 88
        {-96, -49, 866, 5, 867, 30, -50, 868}, // 89
        {-97, -49, 871, 5, 867, -50, 868}, // 90
        {-98, -49, 824, 5, 828, -50, 13, 857, 36}, // 91
        {}, // 92
        {-105, -49, 825, 5, 828, -50, 13, 857, 36}, // 93
        {-104, 13, 858}, // 94
        {5}, // 95
        {-45, 13, 18, -46}, // 96
        {-99, -49, 826, 5, 828, -50, 13, 859}, // 97
        {-100, 860, 13, -99, -49, 827, 5, 828, -50}, // 98
        {-101, 846, 5, 847}, // 99
        {-102, -49, 802, 839, 5, 30, 37, -50, 13, 861, 803}, // 100
        {-10, 840, 5, 841}, // 101
        {813, -9, 842, 13, 843, 813, -9, 844, 5, 813, 845, 30}, // 102
        {-103, -49, 834, 5, 835, -50, -45, -108, 836, 5, 837, -10, 13, 38, 838, -46}, // 103
        {813, -9, 13, 38}, // 104
        {-106, 862, 39}, // 105
        {}, // 106
        {-107, -10, 13, 18}, // 107
        {-108, 836, 5, 837, -10, 13, 38}, // 108
        {820, -47, 822, 5, 823, 40, -48, 821}, // 109
        {853, -78, 856}, // 110
        {853, -79, -49, 854, 5, 855, -50, 856}, // 111
        {853, -80, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856}, // 112
        {853, -81, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856}, // 113
        {853, -82, -49, 854, 5, 855, -50, 856}, // 114
        {853, -83, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856}, // 115
        {853, -84, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856}, // 116
        {853, -85, -49, 854, 5, 855, -7, 854, 5, 855, -7, 854, 5, 855, -50, 856}, // 117
        {853, -86, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856}, // 118
        {853, -87, -49, 854, 5, 855, -50, 856}, // 119
        {853, -88, -49, 854, 5, 855, -50, 856}, // 120
        {853, -89, -49, 854, 5, 855, -50, 856}, // 121
        {853, -90, -49, 854, 5, 855, -50, 856}, // 122
        {853, -91, -49, 854, 5, 855, -50, 856}, // 123
        {853, -92, -49, 854, 5, 855, -50, 856}, // 124
        {853, -93, -49, 854, 5, 855, -50, 856}, // 125
        {853, -94, -49, 854, 5, 855, -50, 856}, // 126
        {853, -95, -49, 854, 5, 855, -50, 856}, // 127
        {817, -33, 812}, // 128
        {817, -34, 812}, // 129
        {817, -35, 812}, // 130
        {817, -37, 812}, // 131
        {817, -36, 812}, // 132
        {-7, 822, 5, 823, 40}, // 133
        {}, // 134
        {-7, 851, 5, 852, 41}, // 135
        {}, // 136
    };

    static {
        // {token, columna}: los ids con cualquier prefijo (y los de registro) comparten la columna 4.
        int[][] columnas = {
            {-73, 1}, {-74, 2}, {-75, 3}, {-60, 4}, {-61, 4}, {-62, 4}, {-63, 4}, {-64, 4},
            {-65, 4}, {-66, 4}, {-67, 4}, {-109, 4}, {-77, 5}, {-49, 6}, {-50, 7}, {-11, 8},
            {-12, 9}, {-58, 10}, {-53, 11}, {-69, 12}, {-70, 13}, {-59, 14}, {-71, 15}, {-54, 16},
            {-55, 17}, {-56, 18}, {-57, 19}, {-1, 20}, {-2, 21}, {-29, 22}, {-3, 23}, {-78, 24},
            {-79, 25}, {-80, 26}, {-81, 27}, {-82, 28}, {-83, 29}, {-84, 30}, {-85, 31}, {-86, 32},
            {-87, 33}, {-88, 34}, {-89, 35}, {-90, 36}, {-91, 37}, {-92, 38}, {-93, 39}, {-94, 40},
            {-95, 41}, {-96, 42}, {-97, 43}, {-98, 44}, {-45, 45}, {-46, 46}, {-99, 47}, {-100, 48},
            {-101, 49}, {-102, 50}, {-103, 51}, {-104, 52}, {-105, 53}, {-106, 54}, {-10, 55}, {-9, 56},
            {-47, 57}, {-48, 58}, {-33, 59}, {-34, 60}, {-35, 61}, {-37, 62}, {-36, 63}, {-7, 64},
            {-20, 65}, {-23, 66}, {-22, 67}, {-25, 68}, {-24, 69}, {-21, 70}, {-30, 71}, {-5, 72},
            {-31, 73}, {-4, 74}, {-32, 75}, {-6, 76}, {-13, 77}, {-14, 78}, {-72, 79}, {-15, 80},
            {-17, 81}, {-18, 82}, {-19, 83}, {-107, 84}, {-108, 85}, {-999, 86},
        };
        for(int[] par: columnas){
            COLUMNA[-par[0]] = par[1];
        }
    }

    private final TablaSimbolos tablaSimbolos = new TablaSimbolos();
    private int numeroDimensiones = 0, numeroDeParametros = 0;
    private String tamañoArreglo;
    private String ultimaVar, ultimaFunc;
    private String registroDeVar;
    private int enIndice = 0;

    private Stack<Integer> pilaSintactica = new Stack<>(), pilaAmbitos = new Stack<>();
    private int contadorAmbitos;
    private List<Error> listaErrores = new ArrayList<>();
    private List<Integer> ambitos;
    private int erroresAmbitosCont;
    /** Si el análisis se detuvo antes de terminar (error de fuerza bruta o se acabaron los tokens). */
    private boolean detenida;

    private boolean insertandoPrefijo = false;
    private Stack<Token> pilaOperadores = new Stack<>();
    private Stack<Token> pilaOperandos = new Stack<>();
    private final Compatibilidad compatibilidad = new Compatibilidad();
    private int[] contadoresTemporales = new int[9];
    Token tokenAsignado, tokenIgual;

    private HashMap<Integer, Integer> erroresAmbitos = new HashMap<>();

    private Workbook wb;
    private Sheet sheetSintaxis;
    private Sheet sheetAmbito;
    private Sheet sheetSimbolos;
    private Sheet sheetSemantica;
    private Sheet sheetSemantica2Base, sheetSemantica2Total, sheetSemantica3, sheetContCI, sheetCuadruplos;

    // ===== Código intermedio (cuádruplos) =====
    // Cada fila: etiqueta, acción, valor 1, valor 2, resultado. Se deja de generar en cuanto hay un error.
    private List<String[]> codigoIntermedio = new ArrayList<>();
    // Contadores de la hoja Cont-CI por ámbito: 8 tipos de temporal, 9 acciones, 5 etiquetas, DEF y main.
    private Map<Integer, int[]> contadoresCI = new TreeMap<>();
    private int etiquetasIf, etiquetasFor, etiquetasDo, etiquetasWhile, etiquetasSwitch;
    private Stack<int[]> pilaIfCI = new Stack<>();      // {etiqueta falsa (0 = aún no), etiqueta de fin (0 = aún no)}
    // JF de un elseif cuya etiqueta falsa se numera hasta que termina su cuerpo (por rama del if).
    private Map<int[], String[]> saltosPendientesIf = new IdentityHashMap<>();
    // Estilo centrado de las hojas Ámbito, Semántica 1 y de código intermedio.
    private CellStyle centrado;
    // Última fila agregada por emitir (null si no se agregó por haber errores).
    private String[] ultimaFila;
    private Stack<int[]> pilaWhileCI = new Stack<>();   // {etiqueta de inicio, etiqueta de salida}
    private Stack<Integer> pilaDoCI = new Stack<>();    // etiqueta de inicio
    private Stack<int[]> pilaForCI = new Stack<>();     // {condición, salida, cuerpo, incremento}
    private Stack<Object[]> pilaSwitchCI = new Stack<>(); // {etiqueta de fin, siguiente case, valor del switch}
    // Temporal del elemento de arreglo que recibe la asignación (#Dv[0] = ...).
    private String destinoCI;
    // Tokens del programa y posición del token actual (para mirar adelante sin consumir).
    private List<Token> tokensPendientes;
    private int posicionToken;
    private static final Set<String> ACCIONES_RELACIONALES = Set.of("<", ">", "<=", ">=", "==", "!=");
    private static final Set<String> ACCIONES_LOGICAS = Set.of("&&", "||", "!", "&", "|", "#", "~");
    private static final Set<String> ACCIONES_ARITMETICAS = Set.of("+", "-", "*", "/", "%", "^", "inc", "dec");
    private static final Set<String> ACCIONES_TURNO = Set.of("<<", ">>", ">>>");
    // Contadores de la hoja "Semántica 3": por función ("pow") y por parámetro ("pow_p1"): {veces, aceptados, errores}.
    private Map<String, int[]> contadoresFunciones = new HashMap<>();
    /** Una fila de la hoja "Semántica 1": una asignación con los temporales de su lado derecho. */
    private static class FilaAsignacion {
        final String texto;
        final int[] temporales;

        FilaAsignacion(String texto, int[] temporales) {
            this.texto = texto;
            this.temporales = temporales;
        }
    }
    // Asignaciones de cada línea, en orden (una fila por asignación, como en la referencia).
    private Map<Integer, List<FilaAsignacion>> asignacionesPorLinea = new TreeMap<>();
    // Temporales del lado derecho de la asignación que se está leyendo.
    private int[] temporalesAsignacion = new int[9];
    // Hoja "Semántica 1": solo cuentan los temporales del lado derecho de una asignación (entre 812 y 813).
    private boolean enLadoDerecho;
    // Destino de la asignación cuando es un elemento de arreglo: "#DL[#Di]" (null = el id solo).
    private String destinoSemantica;
    // Asignaciones dentro de una expresión (por ejemplo "if (#Dx > #Dy = 3)", que sale al recuperarse de un
    // error): estado de la expresión de afuera, que se restaura al terminar la asignación de adentro.
    private Stack<AsignacionExterna> pilaAsignacionesExternas = new Stack<>();
    // Hoja "Semántica 1": solo cuentan los errores que salen en el lado derecho de una asignación
    // (no los de condiciones, returns o el índice del destino).
    private Set<Error> erroresLadoDerecho = Collections.newSetFromMap(new IdentityHashMap<>());
    private int inicioErroresLadoDerecho;

    private static class AsignacionExterna {
        Stack<Token> operandos, operadores;
        int[] temporales;
        boolean ladoDerecho;
        int inicioErrores;
        Token asignado, igual;
        String destinoCI, destinoSemantica;
    }
    // Operando original (id del arreglo o de la función) que el código intermedio cambió por un temporal.
    private Map<Token, Token> originalesCI = new IdentityHashMap<>();
    // Temporales que salen de una operación, función predefinida o ! / ~ (en "Asignaciones" se escribe su tipo).
    private Set<Token> temporalesGenerados = Collections.newSetFromMap(new IdentityHashMap<>());

    // Reglas semánticas (se escriben en las hojas "Semantica 2" al terminar el análisis)
    private static final String DESC_REGLA1 = "La expresión debe ser lógica";
    private static final String DESC_REGLA2 = "El identificador debe ser del mismo tipo que la expresión";
    private static final String DESC_REGLA3 = "La cantidad de dimensiones utilizadas en un arreglo debe ser igual a la declarada";
    private static final String DESC_REGLA4 = "La expresión de una lista de arreglo debe ser entera";
    private static final String DESC_REGLA5 = "Los límites de una lista de arreglo deben estar en el mismo rango de la declaración";

    private static final String DESC_1060 = "PARA TIPO: la expresión del switch debe ser cadena o entera (#D)";
    private static final String DESC_1061 = "PARA CASE: el caso debe ser cadena o entero (#D) y del mismo tipo que la expresión";
    private static final String DESC_1070_INC = "Operador ++ o --: el identificador debe ser entero (#D)";
    private static final String DESC_1070_NOT = "Operador !: el valor debe ser booleano";
    private static final String DESC_1070_NEG = "Operador ~: el valor debe ser decimal, octal, binario o hexadecimal";
    private static final String DESC_1080 = "FOR INICIALIZACION: el for debe inicializar un identificador con =";
    private static final String DESC_1081 = "ID COMPARACION: la comparación debe ser lógica";
    private static final String DESC_1082 = "INCREMENTO O DECREMENTO: el identificador debe ser entero (#D)";
    private static final String DESC_1083 = "Manejo de cadenas: si el valor 2 es cadena, el valor 1 debe ser entero (#D)";
    private static final String DESC_1084 = "Manejo de arreglos: el valor 2 debe ser un arreglo del mismo tipo que el valor 1";
    private static final String DESC_1090 = "El identificador debe ser variable, parámetro o arreglo para recibir un valor";
    private static final String DESC_1100 = "El identificador debe estar declarado antes de ser utilizado";
    private static final String DESC_1110 = "El identificador debe ser de clase procedimiento al declarar un procedimiento";
    private static final String DESC_1120 = "El identificador debe ser de clase función al declarar una función";
    private static final String DESC_1130 = "La función debe contener por lo menos un return";
    private static final String DESC_1131 = "El return debe ser del mismo tipo que la función";
    private static final String DESC_1140 = "Un procedimiento no debe tener return";
    private static final String DESC_1150 = "La cantidad de parámetros debe ser igual a la declarada";
    private static final String DESC_1160 = "El tipo del parámetro debe ser igual al declarado";
    
    private List<ResultadoRegla> resultadosReglas = new ArrayList<>();
    // Tamaños por dimensión de cada variable declarada, con clave "ámbito|lexema" (int[0] si no es arreglo).
    private Map<String, int[]> arreglosDeclarados = new HashMap<>();
    private String claveVarDeclarada;
    private Stack<Contexto> pilaContextos = new Stack<>();
    private Token ultimoIdVerificado;
    // Ids usados que no están declarados (o están fuera de ámbito): se tratan como Variant.
    private Set<Token> idsNoDeclarados = Collections.newSetFromMap(new IdentityHashMap<>());
    private Token unarioPendiente;
    
    /** Función o procedimiento declarado con def: sus parámetros y cuántos return lleva. */
    private static class Funcion {
        Token id;
        int tipo;
        boolean procedimiento;
        List<Integer> tiposParametros = new ArrayList<>();
        int returns;
    }
    private Stack<Funcion> pilaFunciones = new Stack<>();
    // Funciones declaradas, con clave "ámbito|lexema".
    private Map<String, Funcion> funcionesDeclaradas = new HashMap<>();
    private Funcion funcionEnParametros;
    private boolean ultimoIdDeclarado;

    /** Una expresión que se evalúa aparte: una condición o un índice de arreglo. */
    private static class Expresion {
        int linea;
        List<Token> tokens = new ArrayList<>();
        StringBuilder texto = new StringBuilder();
        Token resultado;
        boolean aislada;
        // Estado de la expresión de afuera, que se restaura al cerrar esta.
        Stack<Token> operandosPrevios, operadoresPrevios;
        boolean prefijoPrevio;
    }

    /** Condición (clave 1010-1013) o uso de un arreglo (id declarado y sus índices). */
    private static class Contexto {
        static final int CONDICION = 0, ARREGLO = 1, UNARIO = 2, SWITCH = 3, FOR = 4, RETURN = 5, LLAMADA = 6, FUNCION_PREDEFINIDA = 7, CONSOLA = 8;
        static final int FASE_INICIALIZACION = 0, FASE_COMPARACION = 1, FASE_INCREMENTO = 2;
        boolean ladoIzquierdo;
        int tipo = CONDICION;
        String operador;
        int fase;
        Token valor1;
        int linea;
        boolean inicializacionVerificada;
        // Texto de la inicialización del for (lo que hay entre "for (" y el primer ";").
        StringBuilder textoInicializacion = new StringBuilder();
        int clave;
        Token arreglo;
        boolean declarado;
        Expresion actual;
        List<Expresion> expresiones = new ArrayList<>();
    }


    public Sintaxis(Workbook wb){
        this.wb = wb;
        // Estilo centrado de las hojas Ámbito, Semántica 1, Cuadruplo y Cont-CI.
        centrado = wb.createCellStyle();
        centrado.setAlignment(HorizontalAlignment.CENTER);
        centrado.setVerticalAlignment(VerticalAlignment.CENTER);
        pilaAmbitos.add(contadorAmbitos);
        erroresAmbitos.put(contadorAmbitos, 0);

        sheetSintaxis = wb.createSheet("Sintaxis");
        
        Row row1 = sheetSintaxis.createRow(0);
	row1.createCell(0).setCellValue("Errores");
	row1.createCell(1).setCellValue("PROGRAMA");
	row1.createCell(2).setCellValue("LISTA DE PARAMETROS");
        row1.createCell(3).setCellValue("EXP PAS");
        row1.createCell(4).setCellValue("CONSTANTE S/SIGNO");
        row1.createCell(5).setCellValue("CONST NUMÉRICA");
        row1.createCell(6).setCellValue("OR");
        row1.createCell(7).setCellValue("AND");
        row1.createCell(8).setCellValue("DECLARACIÓN CONSTANTES");
        row1.createCell(9).setCellValue("FACTOR");
        row1.createCell(10).setCellValue("ELEVACION");
        row1.createCell(11).setCellValue("TERMINO PASCAL");
        row1.createCell(12).setCellValue("Simple Exp Pascal");
        row1.createCell(13).setCellValue("STATU");
        row1.createCell(14).setCellValue("Funcion");
        row1.createCell(15).setCellValue("ASIG");
        row1.createCell(16).setCellValue("ARR");
        
        
        //SHEET DE ÁMBITO
        sheetAmbito = wb.createSheet("Ámbito");
        
        String[] encabezadoAmbito = {"Ambito", "Bin", "Dec", "Oct", "Hex", "Real", "exp", "Cadena", "Boolean", "Errores", "total"};
        Row row3 = sheetAmbito.createRow(0);
        for(int c = 0; c < encabezadoAmbito.length; c++){
            celdaCentrada(row3, c).setCellValue(encabezadoAmbito[c]);
        }
        
        
        
        
        
        
        //SHEET DE TABLA DE SÍMBOLOS
        sheetSimbolos = wb.createSheet("Tabla de Símbolos");
        
        Row row5 = sheetSimbolos.createRow(0);
        row5.createCell(0).setCellValue("id");
	row5.createCell(1).setCellValue("Tipo");
	row5.createCell(2).setCellValue("Clase");
        row5.createCell(3).setCellValue("Amb");
        row5.createCell(4).setCellValue("Tarr");
        row5.createCell(5).setCellValue("DimArr");
        row5.createCell(6).setCellValue("NoPar");
        row5.createCell(7).setCellValue("TParr");
        
        
        //SHEET DE SEMÁNTICA 1
        sheetSemantica = wb.createSheet("Semántica 1");
        
        String[] encabezadoSemantica = {"Linea", "TBin", "TDec", "TOct", "THex", "TReal", "Texp", "TCadena", "TBoolean", "TVariant", "Asignaciones", "Errores"};
        Row rowSemantica = sheetSemantica.createRow(0);
        for(int c = 0; c < encabezadoSemantica.length; c++){
            celdaCentrada(rowSemantica, c).setCellValue(encabezadoSemantica[c]);
        }
        sheetSemantica.setColumnWidth(10, 30 * 256);
        
        //SHEETS DE SEMÁNTICA 2
        sheetSemantica2Base = wb.createSheet("Semantica 2-Base");
        String[] encabezadoBase = {"Regla", "Función", "Tope Pila", "Valor Real", "Linea", "Edo", "Ambito"};
        Row rowBase = sheetSemantica2Base.createRow(0);
        for(int c = 0; c < encabezadoBase.length; c++){
            rowBase.createCell(c).setCellValue(encabezadoBase[c]);
        }
        sheetSemantica2Base.setColumnWidth(2, 30 * 256);
        sheetSemantica2Base.setColumnWidth(3, 30 * 256);
        
        sheetSemantica2Total = wb.createSheet("Semantica 2-Total");
        String[] encabezadoTotal = {"Reglas", "Aparecen", "Aceptada", "Errores"};
        Row rowTotal = sheetSemantica2Total.createRow(0);
        for(int c = 0; c < encabezadoTotal.length; c++){
            rowTotal.createCell(c).setCellValue(encabezadoTotal[c]);
        }
        
        //SHEET DE SEMÁNTICA 3
        sheetSemantica3 = wb.createSheet("Semántica 3");
        String[] encabezadoSemantica3 = {"Función", "Entradas", "Salida", "Aceptados", "Errores"};
        Row rowSemantica3 = sheetSemantica3.createRow(0);
        for(int c = 0; c < encabezadoSemantica3.length; c++){
            rowSemantica3.createCell(c).setCellValue(encabezadoSemantica3[c]);
        }
        sheetSemantica3.setColumnWidth(0, 14 * 256);

        //SHEETS DE CÓDIGO INTERMEDIO (primero Cuadruplo y luego Cont-CI); todas sus celdas van centradas
        sheetCuadruplos = wb.createSheet("Cuadruplo");
        sheetContCI = wb.createSheet("Cont-CI");
        String[] encabezadoCuadruplos = {"Etiqueta", "Acción", "Val1", "Val2", "Result"};
        Row rowCuadruplos = sheetCuadruplos.createRow(0);
        for(int c = 0; c < encabezadoCuadruplos.length; c++){
            celdaCentrada(rowCuadruplos, c).setCellValue(encabezadoCuadruplos[c]);
            sheetCuadruplos.setColumnWidth(c, 14 * 256);
        }
        
    }

    public List<Error> analizarSintaxis(List<Token> listaTokens) {
        // Veces que se expandió cada no terminal del 1 al 16 (hoja "Sintaxis").
        int[] expansiones = new int[17];

        listaTokens.add(new Token(-999, "$", 0));
        tokensPendientes = listaTokens;
        posicionToken = 0;
        pilaSintactica.clear();
        pilaAsignacionesExternas.clear();
        erroresLadoDerecho.clear();
        pilaSintactica.push(-999);
        pilaSintactica.push(1);

        while(!pilaSintactica.isEmpty()){
            if(posicionToken >= listaTokens.size()){
                detenida = true; // la recuperación de errores se comió hasta el $
                break;
            }
            int topePila = pilaSintactica.peek();
            Token tokenActual = listaTokens.get(posicionToken);
            int noTokenActual = tokenActual.getNumeroToken();

            if(topePila >= 800){ //ACCIÓN SEMÁNTICA
                pilaSintactica.pop();
                ejecutarAccion(topePila, tokenActual);
            }else if(topePila > 0){ //ES NO TERMINAL
                int columna = columnaDe(tokenActual);
                if(columna == 0){
                    // Token que el léxico reconoce pero la gramática no tiene (., **, ===, %=, =>...): como en
                    // el compilador de Meza ("No se esperaba X después de <no terminal>"), un error de sintaxis
                    // con el código de ese no terminal, y el análisis se detiene.
                    listaErrores.add(new Error(ERROR_FILA[topePila - 1], tokenActual.getLinea(), tokenActual.getLexema(), TipoError.SINTÁXIS));
                    detenida = true;
                    break;
                }
                int estadoActual = MATRIZ[topePila - 1][columna - 1];
                if(estadoActual > 500){
                    listaErrores.add(new Error(estadoActual, tokenActual.getLinea(), tokenActual.getLexema(), TipoError.SINTÁXIS));
                    posicionToken++;
                }else{
                    int noTerminal = pilaSintactica.pop();
                    if(noTerminal < expansiones.length){
                        expansiones[noTerminal]++;
                    }
                    int[] prod = PRODUCCIONES[estadoActual];
                    for(int i = prod.length - 1; i >= 0; i--){
                        pilaSintactica.push(prod[i]);
                    }
                }
            }else{ //ES TERMINAL
                if(esTokenId(noTokenActual)){
                    noTokenActual = -60;
                }
                if(topePila != noTokenActual){
                    // Error de fuerza bruta: como en el compilador de Meza ("Se esperaba ')' pero se encontró ';'"),
                    // se reporta y el análisis se detiene.
                    listaErrores.add(new Error(543, tokenActual.getLinea(), tokenActual.getLexema(), TipoError.SINTÁXIS,
                            "Se esperaba '" + textoTerminal(topePila) + "' pero se encontró '" + tokenActual.getLexema() + "'."));
                    detenida = true;
                    break;
                }
                if(topePila == -999){
                    break; // sintaxis completada
                }
                registrarToken(tokenActual);
                pilaSintactica.pop();
                posicionToken++;
            }
        }

        if(detenida){
            // El análisis se detuvo dentro de un switch: los case que ya se leyeron también se revisan (regla 1061),
            // como en el compilador de Meza, que revisa cada case al leerlo.
            for(Contexto contexto: new ArrayList<>(pilaContextos)){
                if(contexto.tipo == Contexto.SWITCH){
                    verificarSwitch(contexto);
                }
            }
        }

        llenarAmbitos();
        llenarSimbolos();
        llenarSemantica();
        llenarSemantica2();
        llenarSemantica3();
        llenarCodigoIntermedio();

        // Orden de las columnas de la hoja "Sintaxis": no terminal que va en cada una (después de "Errores").
        int[] ordenSintaxis = {1, 2, 3, 8, 9, 5, 6, 4, 7, 10, 11, 12, 13, 15, 16, 14};
        Row row2 = sheetSintaxis.createRow(1);
        row2.createCell(0).setCellValue(listaErrores.size());
        for(int c = 0; c < ordenSintaxis.length; c++){
            row2.createCell(c + 1).setCellValue(expansiones[ordenSintaxis[c]]);
        }

        // La base de datos se actualiza en segundo plano, ya sin hacer esperar al análisis.
        ConexionDB.guardarEnSegundoPlano(tablaSimbolos.getSimbolos());

        return listaErrores;
    }

    /** Si el análisis se detuvo antes de terminar (error de fuerza bruta o se acabaron los tokens). */
    public boolean isDetenida() {
        return detenida;
    }

    /** Símbolos de la gramática (índice = -token), para el error 543. */
    private static final String[] TEXTO_SIMBOLO = new String[51];
    static {
        String[][] simbolos = {{"1", "++"}, {"2", "--"}, {"3", "~"}, {"4", "|"}, {"5", "&"}, {"6", "^"}, {"7", ","},
            {"9", ";"}, {"10", ":"}, {"11", "+"}, {"12", "-"}, {"13", "*"}, {"14", "/"}, {"15", "%"}, {"17", "<<"},
            {"18", ">>"}, {"19", ">>>"}, {"20", "<"}, {"21", ">"}, {"22", "<="}, {"23", ">="}, {"24", "=="}, {"25", "!="},
            {"29", "!"}, {"30", "&&"}, {"31", "||"}, {"32", "?"}, {"33", "="}, {"34", "+="}, {"35", "-="}, {"36", "*="},
            {"37", "/="}, {"45", "{"}, {"46", "}"}, {"47", "["}, {"48", "]"}, {"49", "("}, {"50", ")"}};
        for(String[] simbolo: simbolos){
            TEXTO_SIMBOLO[Integer.parseInt(simbolo[0])] = simbolo[1];
        }
    }

    /** Texto de un terminal de la gramática para el mensaje del error 543. */
    private static String textoTerminal(int terminal) {
        if(terminal == -999){
            return "fin de archivo";
        }
        if(terminal == -60 || terminal == -109){
            return "id";
        }
        if(terminal <= -53 && terminal >= -59){
            return "constante";
        }
        if(-terminal < TEXTO_SIMBOLO.length && TEXTO_SIMBOLO[-terminal] != null){
            return TEXTO_SIMBOLO[-terminal];
        }
        String palabra = Lexico.palabraDeToken(terminal);
        return palabra != null ? palabra : String.valueOf(terminal);
    }

    /** Columna del token en la matriz sintáctica; 0 si la gramática no tiene ese token. */
    private static int columnaDe(Token token) {
        int indice = -token.getNumeroToken();
        if(indice <= 0 || indice >= COLUMNA.length){
            return 0;
        }
        return COLUMNA[indice];
    }

    /** Tipo con el que se guarda un id en la tabla de símbolos, según su prefijo. */
    private static String tipoDeclarado(Token token) {
        switch(token.getNumeroToken()){
            case -60: return "Cadena";
            case -61: return "Binario";
            case -62: return "Entero";
            case -63: return "Octal";
            case -64: return "Hexadecimal";
            case -65: return "Real";
            case -66: return "Exponencial";
            case -67: return "Booleano";
            default: return "?";
        }
    }

    /** Ejecuta la acción semántica (800 en adelante) que salió de la pila sintáctica. */
    private void ejecutarAccion(int accion, Token tokenActual) {
        String lexema = tokenActual.getLexema();
        switch(accion){
            case 800: //CERRAR ZONA DE DECLARACIÓN: empieza el código del método
                emitir("", "Metodo", nombreMetodo(), "", "");
                break;
            case 801: //ABRIR ZONA DE DECLARACIÓN: termina el código del método
                emitir("", "FinMetodo", nombreMetodo(), "", "");
                break;
            case 802: //ABRIR ÁMBITO
                pilaAmbitos.add(++contadorAmbitos);
                erroresAmbitos.put(contadorAmbitos, 0);
                break;
            case 803: //CERRAR ÁMBITO
                pilaAmbitos.pop();
                break;
            case 804: { //INSERTAR VARIABLE EN TABLA
                String tipo = registroDeVar != null ? "Registro" : tipoDeclarado(tokenActual);
                boolean insertada = insertarSimbolo(tokenActual, tipo, "Variable");
                claveVarDeclarada = null;
                if(insertada){
                    ultimaVar = lexema;
                    claveVarDeclarada = pilaAmbitos.peek() + "|" + lexema;
                    arreglosDeclarados.put(claveVarDeclarada, new int[0]);
                }
                if(registroDeVar != null){
                    if(insertada){
                        tablaSimbolos.asignarRegistro(lexema, pilaAmbitos.peek(), registroDeVar);
                    }
                    registroDeVar = null;
                }
                break;
            }
            case 805: //SALIDA DE ARREGLO
                numeroDimensiones = 0;
                tamañoArreglo = "";
                break;
            case 806: //AUMENTAR NUMERO DE DIMENSIONES
                numeroDimensiones++;
                if(claveVarDeclarada != null){
                    int[] previas = arreglosDeclarados.get(claveVarDeclarada);
                    int[] nuevas = Arrays.copyOf(previas, previas.length + 1);
                    try{
                        nuevas[previas.length] = Integer.parseInt(lexema);
                    }catch(NumberFormatException e){
                        nuevas[previas.length] = Integer.MAX_VALUE; // tamaño no numérico: no se puede decidir el rango
                    }
                    arreglosDeclarados.put(claveVarDeclarada, nuevas);
                }
                tamañoArreglo = numeroDimensiones == 1 ? lexema : tamañoArreglo + ", " + lexema;
                // Como en el procedimiento aumentarArreglo: se aplica a la última variable insertada.
                tablaSimbolos.aumentarArreglo(ultimaVar, tamañoArreglo, numeroDimensiones);
                break;
            case 807: //INSERTAR CONSTANTE EN TABLA
                insertarSimbolo(tokenActual, tipoDeclarado(tokenActual), "Constante");
                break;
            case 808: { //INSERTAR ID FUNCIÓN
                // Sin prefijo (token -109) es procedimiento; con prefijo es función.
                boolean procedimiento = tokenActual.getNumeroToken() == -109;
                boolean insertada = false;
                if(tablaSimbolos.ambitosDe(lexema).contains(pilaAmbitos.peek())){
                    // Como antes: el 542 de una función no se suma a los errores por ámbito.
                    listaErrores.add(new Error(542, tokenActual.getLinea(), lexema, TipoError.AMBITO));
                }else if(tablaSimbolos.insertarVariable(lexema, tipoDeclarado(tokenActual),
                        procedimiento ? "Procedimiento" : "Función", pilaAmbitos.peek(), tokenActual.getLinea())){
                    ultimaFunc = lexema;
                    insertada = true;
                }
                declararFuncion(tokenActual, procedimiento, insertada);
                break;
            }
            case 809: //INSERTAR PARÁMETRO DE FUNCIÓN
                if(funcionEnParametros != null){
                    funcionEnParametros.tiposParametros.add(Compatibilidad.tipoDeToken(tokenActual.getNumeroToken()));
                }
                tablaSimbolos.insertarParametro(lexema, tipoDeclarado(tokenActual), "Parametro", pilaAmbitos.peek(),
                        ultimaFunc, ++numeroDeParametros, tokenActual.getLinea());
                break;
            case 810: //FINAL DE PARÁMETROS DE FUNCION
                numeroDeParametros = 0;
                funcionEnParametros = null;
                tablaSimbolos.actualizarAmbitoFuncion(ultimaFunc, pilaAmbitos.peek().toString());
                break;
            case 811: { //VERFICAR QUE EXISTE ID
                // En la inicialización del for (y el valor 1 del for de cadenas o arreglos) no se escribe
                // la 1100 y el id conserva el tipo de su prefijo.
                // Solo la variable de control (la que recibe el valor), no los ids del lado derecho.
                boolean inicializacion = enInicializacionFor() && !insertandoPrefijo;
                // El for clásico (for (#Di = 0; ...)) siempre declara su variable de control en su ámbito; el for de
                // cadenas o arreglos (for (#Di : #DL)) solo si no existe.
                if(inicializacion && (esForClasico() || !simboloVisible(lexema))){
                    declararVariableFor(tokenActual);
                }
                boolean declarado = verificarSimbolo(tokenActual, !inicializacion) || inicializacion;
                ultimoIdVerificado = tokenActual;
                ultimoIdDeclarado = declarado;
                if(!declarado){
                    idsNoDeclarados.add(tokenActual);
                    if(insertandoPrefijo){
                        contarTemporal(tokenActual.getLinea(), Compatibilidad.VARIANT); // en Semántica 1 cuenta como TVariant
                    }
                }
                // Un id no declarado (o fuera de ámbito) se trata como Variant para no encadenar errores de tipo.
                Token operando = declarado ? tokenActual
                        : new Token(Compatibilidad.tokenTemporal(Compatibilidad.VARIANT), lexema, tokenActual.getLinea());
                if(insertandoPrefijo){
                    pilaOperandos.push(operando);
                }else if(enIndice == 0){
                    tokenAsignado = operando;
                }
                break;
            }
            case 812: //ACTIVAR ZONA DE INFIJO A PREFIJO (lado derecho de una asignación)
                insertandoPrefijo = true;
                enLadoDerecho = true;
                inicioErroresLadoDerecho = listaErrores.size();
                temporalesAsignacion = new int[9];
                pilaOperandos.clear();
                pilaOperadores.clear();
                break;
            case 813: { //DESACTIVAR ZONA DE INFIJO A POSTFIJO
                // 813 también cierra sentencias sin asignación (return, for...): solo hubo lado derecho si 812 lo abrió.
                boolean habiaLadoDerecho = enLadoDerecho;
                insertandoPrefijo = false;
                enLadoDerecho = false;
                if(!pilaOperandos.isEmpty() && tokenAsignado != null){
                    Token resultado = pilaOperandos.pop();
                    verificarAsignacion(resultado);
                    emitirAsignacion(resultado);
                }
                for(int i = inicioErroresLadoDerecho; i < listaErrores.size() && habiaLadoDerecho; i++){
                    erroresLadoDerecho.add(listaErrores.get(i));
                }
                destinoCI = null;
                destinoSemantica = null;
                pilaOperandos.clear();
                pilaOperadores.clear();
                if(!pilaAsignacionesExternas.isEmpty()){
                    // Termina una asignación de dentro de una expresión: se sigue con la expresión de afuera.
                    AsignacionExterna externa = pilaAsignacionesExternas.pop();
                    pilaOperandos = externa.operandos;
                    pilaOperadores = externa.operadores;
                    if(tokenAsignado != null){
                        pilaOperandos.push(tokenAsignado);
                    }
                    insertandoPrefijo = true;
                    enLadoDerecho = externa.ladoDerecho;
                    inicioErroresLadoDerecho = externa.inicioErrores;
                    temporalesAsignacion = externa.temporales;
                    tokenAsignado = externa.asignado;
                    tokenIgual = externa.igual;
                    destinoCI = externa.destinoCI;
                    destinoSemantica = externa.destinoSemantica;
                }
                break;
            }
            case 814: { //INSERTAR OPERANDO A PILA PREFIJO
                // Un signo (-2.5) no es operando: la constante se mete con su signo en 864/865.
                boolean signo = tokenActual.getNumeroToken() == -11 || tokenActual.getNumeroToken() == -12;
                if(insertandoPrefijo && !signo){
                    pilaOperandos.push(tokenActual);
                }
                break;
            }
            case 815: //INSERTAR OPERADOR A PILA PREFIJO
                if(insertandoPrefijo){
                    pilaOperadores.push(tokenActual);
                }
                break;
            case 816: //REDUCIR UNA OPERACIÓN
                if(insertandoPrefijo && pilaOperandos.size() >= 2 && !pilaOperadores.isEmpty()){
                    Token derecho = pilaOperandos.pop();
                    Token izquierdo = pilaOperandos.pop();
                    Token operador = pilaOperadores.pop();
                    pilaOperandos.push(generarTemporal(operador, izquierdo, derecho));
                }
                break;
            case 817: //CAPTURAR TOKEN DE ASIGNACIÓN
                if(insertandoPrefijo && !pilaOperandos.isEmpty()){
                    // Asignación dentro de una expresión: como en el compilador de Meza, el id de antes del "="
                    // recibe el valor, y al terminar vuelve a la expresión de afuera como operando.
                    AsignacionExterna externa = new AsignacionExterna();
                    externa.asignado = tokenAsignado;
                    externa.igual = tokenIgual;
                    externa.temporales = temporalesAsignacion;
                    externa.ladoDerecho = enLadoDerecho;
                    externa.inicioErrores = inicioErroresLadoDerecho;
                    externa.destinoCI = destinoCI;
                    externa.destinoSemantica = destinoSemantica;
                    tokenAsignado = pilaOperandos.pop();
                    externa.operandos = pilaOperandos;
                    externa.operadores = pilaOperadores;
                    pilaAsignacionesExternas.push(externa);
                    pilaOperandos = new Stack<>();
                    pilaOperadores = new Stack<>();
                    destinoCI = null;
                    destinoSemantica = null;
                }
                tokenIgual = tokenActual;
                break;
            case 818: //INSERTAR ID DE REGISTRO
                if(insertarSimbolo(tokenActual, "Registro", "Registro")){
                    ultimaFunc = lexema;
                }
                break;
            case 819: //VERIFICAR QUE EL REGISTRO DE UNA VARIABLE EXISTE
                verificarSimbolo(tokenActual);
                registroDeVar = lexema;
                break;
            case 820: { //ABRIR ÍNDICE DE ARREGLO
                enIndice++;
                Contexto arreglo = new Contexto();
                arreglo.tipo = Contexto.ARREGLO;
                arreglo.arreglo = ultimoIdVerificado;
                arreglo.declarado = ultimoIdDeclarado;
                arreglo.ladoIzquierdo = !insertandoPrefijo && enIndice == 1;
                pilaContextos.push(arreglo);
                break;
            }
            case 821: //CERRAR ÍNDICE DE ARREGLO
                enIndice--;
                if(!pilaContextos.isEmpty()){
                    Contexto arreglo = pilaContextos.pop();
                    verificarArreglo(arreglo);
                    emitirArreglo(arreglo);
                }
                break;
            case 822: //INICIO DE LA EXPRESIÓN DE UNA DIMENSIÓN
                if(!pilaContextos.isEmpty()){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                break;
            case 823: //FIN DE LA EXPRESIÓN DE UNA DIMENSIÓN
                if(!pilaContextos.isEmpty()){
                    cerrarExpresion(pilaContextos.peek());
                }
                break;
            case 824: case 825: case 826: case 827: { //ABRIR CONDICIÓN: if, elseif, while, do-while
                if(accion == 826){ // while: la etiqueta de inicio va antes de la condición
                    int inicio = ++etiquetasWhile;
                    pilaWhileCI.push(new int[]{inicio, 0});
                    emitir("Whi-E" + inicio, "", "", "", "");
                }
                Contexto condicion = new Contexto();
                condicion.clave = 1010 + (accion - 824);
                pilaContextos.push(condicion);
                abrirExpresion(condicion, tokenActual.getLinea());
                break;
            }
            case 828: //CERRAR CONDICIÓN
                if(!pilaContextos.isEmpty()){
                    Contexto condicion = pilaContextos.pop();
                    cerrarExpresion(condicion);
                    verificarCondicion(condicion);
                    emitirSaltoCondicion(condicion);
                }
                break;
            case 829: //GUARDAR EL OPERADOR ++ O --
                unarioPendiente = tokenActual;
                break;
            case 830: //VERIFICAR ++ O -- (REGLA 7)
                verificarIncrementoUnario();
                if(unarioPendiente != null && ultimoIdVerificado != null){
                    emitir("", unarioPendiente.getNumeroToken() == -1 ? "inc" : "dec", ultimoIdVerificado.getLexema(), "", "1");
                }
                break;
            case 831: case 832: { //ABRIR ! O ~
                Contexto unario = new Contexto();
                unario.tipo = Contexto.UNARIO;
                unario.operador = accion == 831 ? "!" : "~";
                pilaContextos.push(unario);
                abrirExpresion(unario, tokenActual.getLinea());
                break;
            }
            case 833: //CERRAR ! O ~ (REGLA 7)
                if(enContexto(Contexto.UNARIO)){
                    Contexto unario = pilaContextos.pop();
                    cerrarExpresion(unario);
                    verificarUnario(unario);
                }
                break;
            case 834: { //ABRIR SWITCH Y SU EXPRESIÓN
                pilaSwitchCI.push(new Object[]{++etiquetasSwitch, 0, ""});
                Contexto cambio = new Contexto();
                cambio.tipo = Contexto.SWITCH;
                pilaContextos.push(cambio);
                abrirExpresion(cambio, tokenActual.getLinea());
                break;
            }
            case 835: case 837: //CERRAR LA EXPRESIÓN DEL SWITCH O DE UN CASE
                if(enContexto(Contexto.SWITCH)){
                    cerrarExpresion(pilaContextos.peek());
                    if(accion == 835){
                        verificarExpresionSwitch(pilaContextos.peek());
                    }
                    emitirCaseSwitch(pilaContextos.peek(), accion == 835);
                }
                break;
            case 836: //ABRIR LA EXPRESIÓN DE UN CASE
                if(enContexto(Contexto.SWITCH)){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                break;
            case 838: //CERRAR SWITCH (REGLA 6)
                if(enContexto(Contexto.SWITCH)){
                    verificarSwitch(pilaContextos.pop());
                }
                if(!pilaSwitchCI.isEmpty()){
                    Object[] cambio = pilaSwitchCI.pop();
                    if((int) cambio[1] != 0){
                        emitir("Switch-E" + cambio[1], "", "", "", "");
                    }
                    emitir("Switch-E" + cambio[0], "", "", "", "");
                }
                break;
            case 839: { //ABRIR FOR
                Contexto ciclo = new Contexto();
                ciclo.tipo = Contexto.FOR;
                ciclo.fase = Contexto.FASE_INICIALIZACION;
                ciclo.linea = tokenActual.getLinea();
                pilaContextos.push(ciclo);
                break;
            }
            case 840: //FOR DE CADENAS O ARREGLOS: ABRIR EL VALOR 2
                if(enContexto(Contexto.FOR)){
                    Contexto ciclo = pilaContextos.peek();
                    ciclo.valor1 = tokenAsignado;
                    abrirExpresion(ciclo, tokenActual.getLinea());
                }
                break;
            case 841: //FOR DE CADENAS O ARREGLOS: CERRAR EL VALOR 2 (REGLA 8)
                if(enContexto(Contexto.FOR)){
                    Contexto ciclo = pilaContextos.pop();
                    cerrarExpresion(ciclo);
                    verificarForEach(ciclo);
                    emitirEncabezadoForEach(ciclo);
                }
                break;
            case 842: //FOR: ABRIR LA COMPARACIÓN
                if(enContexto(Contexto.FOR)){
                    Contexto ciclo = pilaContextos.peek();
                    if(!ciclo.inicializacionVerificada){ //CLAVE 1080: la inicialización no fue una asignación
                        String inicializacion = ciclo.textoInicializacion.length() > 0 ? ciclo.textoInicializacion.toString() : "-";
                        agregarResultado(ciclo.linea, 8, 1080, DESC_1080, false, inicializacion, 565, "id");
                    }
                    ciclo.fase = Contexto.FASE_COMPARACION;
                    int condicionFor = ++etiquetasFor;
                    pilaForCI.push(new int[]{condicionFor, 0, 0, 0});
                    emitir("For-E" + condicionFor, "", "", "", "");
                    abrirExpresion(ciclo, tokenActual.getLinea());
                }
                break;
            case 843: //FOR: CERRAR LA COMPARACIÓN (CLAVE 1081)
                if(enContexto(Contexto.FOR)){
                    Contexto ciclo = pilaContextos.peek();
                    cerrarExpresion(ciclo);
                    verificarComparacionFor(ciclo);
                    Expresion comparacion = ciclo.expresiones.get(ciclo.expresiones.size() - 1);
                    int[] etiquetas = pilaForCI.peek();
                    String condicionFor = operandoCondicion(comparacion.resultado);
                    etiquetas[1] = ++etiquetasFor;
                    emitir("", "JF", condicionFor, "", "For-E" + etiquetas[1]);
                    etiquetas[2] = ++etiquetasFor;
                    emitir("", "JMP", "", "", "For-E" + etiquetas[2]);
                    etiquetas[3] = ++etiquetasFor;
                    emitir("For-E" + etiquetas[3], "", "", "", "");
                }
                break;
            case 844: //FOR: ABRIR EL INCREMENTO (no aísla las pilas: puede ser una asignación)
                if(enContexto(Contexto.FOR)){
                    Contexto ciclo = pilaContextos.peek();
                    ciclo.fase = Contexto.FASE_INCREMENTO;
                    capturarExpresion(ciclo, tokenActual.getLinea());
                }
                break;
            case 845: //FOR: CERRAR EL INCREMENTO (CLAVE 1082)
                if(enContexto(Contexto.FOR)){
                    Contexto ciclo = pilaContextos.pop();
                    cerrarExpresion(ciclo);
                    verificarIncrementoFor(ciclo);
                    int[] etiquetas = pilaForCI.peek();
                    emitir("", "JMP", "", "", "For-E" + etiquetas[0]);
                    emitir("For-E" + etiquetas[2], "", "", "", "");
                }
                break;
            case 846: { //ABRIR LA EXPRESIÓN DEL RETURN
                Contexto retorno = new Contexto();
                retorno.tipo = Contexto.RETURN;
                pilaContextos.push(retorno);
                abrirExpresion(retorno, tokenActual.getLinea());
                break;
            }
            case 847: //CERRAR EL RETURN (REGLAS 13 Y 14)
                if(enContexto(Contexto.RETURN)){
                    Contexto retorno = pilaContextos.pop();
                    cerrarExpresion(retorno);
                    verificarReturn(retorno);
                    if(!pilaFunciones.isEmpty() && !retorno.expresiones.isEmpty() && retorno.expresiones.get(0).resultado != null){
                        emitir("", "CALL", "return", "", "");
                        emitir("", "", retorno.expresiones.get(0).resultado.getLexema(), "", "TD" + pilaFunciones.peek().id.getLexema());
                    }
                }
                break;
            case 848: //FIN DE LA FUNCIÓN O PROCEDIMIENTO (REGLAS 13 Y 14)
                if(!pilaFunciones.isEmpty()){
                    terminarFuncion(pilaFunciones.pop());
                }
                break;
            case 849: { //ABRIR LLAMADA A FUNCIÓN O PROCEDIMIENTO
                Contexto llamada = new Contexto();
                llamada.tipo = Contexto.LLAMADA;
                llamada.arreglo = ultimoIdVerificado;
                llamada.declarado = ultimoIdDeclarado;
                pilaContextos.push(llamada);
                break;
            }
            case 850: //CERRAR LLAMADA (REGLAS 15 Y 16)
                if(enContexto(Contexto.LLAMADA)){
                    Contexto llamada = pilaContextos.pop();
                    verificarLlamada(llamada);
                    emitirLlamada(llamada);
                    marcarLlamadaVacia(llamada);
                }
                break;
            case 851: //ABRIR UN ARGUMENTO
                if(enContexto(Contexto.LLAMADA)){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                break;
            case 852: //CERRAR UN ARGUMENTO
                if(enContexto(Contexto.LLAMADA)){
                    cerrarExpresion(pilaContextos.peek());
                }
                break;
            case 853: { //ABRIR FUNCIÓN PREDEFINIDA (SEMÁNTICA 3); el token actual es su nombre
                Contexto funcion = new Contexto();
                funcion.tipo = Contexto.FUNCION_PREDEFINIDA;
                funcion.clave = tokenActual.getNumeroToken();
                funcion.operador = lexema;
                funcion.linea = tokenActual.getLinea();
                pilaContextos.push(funcion);
                break;
            }
            case 854: //ABRIR UN PARÁMETRO DE LA FUNCIÓN PREDEFINIDA
                if(enContexto(Contexto.FUNCION_PREDEFINIDA)){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                break;
            case 855: //CERRAR UN PARÁMETRO DE LA FUNCIÓN PREDEFINIDA
                if(enContexto(Contexto.FUNCION_PREDEFINIDA)){
                    cerrarExpresion(pilaContextos.peek());
                }
                break;
            case 856: //CERRAR FUNCIÓN PREDEFINIDA (SEMÁNTICA 3)
                if(enContexto(Contexto.FUNCION_PREDEFINIDA)){
                    verificarFuncionPredefinida(pilaContextos.pop());
                }
                break;
            case 857: //CI: FIN DE LA RAMA DE UN IF O ELSEIF
                if(!pilaIfCI.isEmpty()){
                    int[] ramas = pilaIfCI.peek();
                    int siguiente = tokenActual.getNumeroToken();
                    if(siguiente == -105 || siguiente == -104){ // sigue un elseif o un else
                        if(ramas[1] == 0){
                            ramas[1] = ++etiquetasIf;
                        }
                        emitir("", "JMP", "", "", "if-E" + ramas[1]);
                        numerarFalsaPendiente(ramas);
                        if(ramas[0] != ramas[1]){
                            emitir("if-E" + ramas[0], "", "", "", "");
                        }
                    }else{
                        numerarFalsaPendiente(ramas);
                        if(ramas[0] != ramas[1]){
                            emitir("if-E" + ramas[0], "", "", "", "");
                        }
                        if(ramas[1] != 0){
                            emitir("if-E" + ramas[1], "", "", "", "");
                        }
                        pilaIfCI.pop();
                    }
                }
                break;
            case 858: //CI: FIN DEL ELSE
                if(!pilaIfCI.isEmpty()){
                    emitir("if-E" + pilaIfCI.pop()[1], "", "", "", "");
                }
                break;
            case 859: //CI: FIN DEL WHILE
                if(!pilaWhileCI.isEmpty()){
                    int[] ciclo = pilaWhileCI.pop();
                    emitir("", "JMP", "", "", "Whi-E" + ciclo[0]);
                    emitir("Whi-E" + ciclo[1], "", "", "", "");
                }
                break;
            case 860: { //CI: INICIO DEL DO-WHILE
                int inicio = ++etiquetasDo;
                pilaDoCI.push(inicio);
                emitir("do-E" + inicio, "", "", "", "");
                break;
            }
            case 861: //CI: FIN DEL FOR
                if(!pilaForCI.isEmpty()){
                    int[] etiquetas = pilaForCI.pop();
                    emitir("", "JMP", "", "", "For-E" + etiquetas[3]);
                    emitir("For-E" + etiquetas[1], "", "", "", "");
                }
                break;
            case 862: //CI: BREAK DE UN CASE
                if(!pilaSwitchCI.isEmpty()){
                    Object[] cambio = pilaSwitchCI.peek();
                    emitir("", "JMP", "", "", "Switch-E" + cambio[0]);
                    if((int) cambio[1] != 0){
                        emitir("Switch-E" + cambio[1], "", "", "", "");
                        cambio[1] = 0;
                    }
                }
                break;
            case 864: case 865: //CONSTANTE CON SIGNO (+5, -2.5)
                if(insertandoPrefijo){
                    String conSigno = (accion == 865 ? "-" : "") + lexema;
                    pilaOperandos.push(new Token(tokenActual.getNumeroToken(), conSigno, tokenActual.getLinea()));
                }
                break;
            case 866: case 871: { //ABRIR Console.read / Console.log Y SU PRIMER ARGUMENTO
                Contexto consola = new Contexto();
                consola.tipo = Contexto.CONSOLA;
                consola.operador = accion == 866 ? "Console.read" : "Console.log";
                consola.linea = tokenActual.getLinea();
                pilaContextos.push(consola);
                abrirExpresion(consola, tokenActual.getLinea());
                break;
            }
            case 869: //ABRIR OTRO ARGUMENTO DE Console (en otras listas no hace nada)
                if(enContexto(Contexto.CONSOLA)){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                break;
            case 867: case 870: //CERRAR UN ARGUMENTO DE Console
                if(enContexto(Contexto.CONSOLA)){
                    cerrarExpresion(pilaContextos.peek());
                }
                break;
            case 868: //CERRAR Console: CALL y sus argumentos, sin valor de salida
                if(enContexto(Contexto.CONSOLA)){
                    Contexto consola = pilaContextos.pop();
                    List<String> argumentos = new ArrayList<>();
                    for(Expresion argumento: consola.expresiones){
                        argumentos.add(argumento.resultado == null ? argumento.texto.toString() : argumento.resultado.getLexema());
                    }
                    emitir("", "CALL", consola.operador, "", "");
                    emitirArgumentos(argumentos, "void");
                }
                break;
            default:
                throw new IllegalStateException("Acción semántica desconocida en la pila: " + accion);
        }
    }

    /** Si el contexto de arriba de la pila es de ese tipo. */
    private boolean enContexto(int tipo) {
        return !pilaContextos.isEmpty() && pilaContextos.peek().tipo == tipo;
    }

    /** Hoja "Ámbito": por ámbito los símbolos de cada tipo, sus errores y el total de los tipos; al final la fila Total. */
    private void llenarAmbitos() {
        int numeroAmbitos = contadorAmbitos + 1;
        int[][] arregloTabla = tablaSimbolos.tablaAmbitos(numeroAmbitos);
        int[] totales = new int[11];
        for(int i = 0; i < numeroAmbitos; i++){
            Row rowAmbito = sheetAmbito.createRow(i + 1);
            celdaCentrada(rowAmbito, 0).setCellValue(String.valueOf(i));
            int total = 0; // solo los 8 tipos
            for(int j = 1; j < 9; j++){
                celdaCentrada(rowAmbito, j).setCellValue(String.valueOf(arregloTabla[i][j]));
                totales[j] += arregloTabla[i][j];
                total += arregloTabla[i][j];
            }
            celdaCentrada(rowAmbito, 9).setCellValue(String.valueOf(erroresAmbitos.get(i)));
            celdaCentrada(rowAmbito, 10).setCellValue(String.valueOf(total));
            totales[9] += erroresAmbitos.get(i);
            totales[10] += total;
        }

        Row rowFinal = sheetAmbito.createRow(contadorAmbitos + 2);
        celdaCentrada(rowFinal, 0).setCellValue("Total");
        for(int j = 1; j < 11; j++){
            celdaCentrada(rowFinal, j).setCellValue(String.valueOf(totales[j]));
        }
    }

    /** Hoja "Tabla de Símbolos". */
    private void llenarSimbolos() {
        int contador = 0;
        for(Simbolo simbolo: tablaSimbolos.getSimbolos()){
            Row rowSimbolo = sheetSimbolos.createRow(++contador);
            rowSimbolo.createCell(0).setCellValue(simbolo.getId());
            rowSimbolo.createCell(1).setCellValue(simbolo.getTipo());
            rowSimbolo.createCell(2).setCellValue(simbolo.getClase());
            rowSimbolo.createCell(3).setCellValue(simbolo.getAmbito());
            rowSimbolo.createCell(4).setCellValue(simbolo.getTamaño_arreglo());
            rowSimbolo.createCell(5).setCellValue(simbolo.getDimension_arreglo());
            rowSimbolo.createCell(6).setCellValue(simbolo.getNumero_parametros());
            rowSimbolo.createCell(7).setCellValue(simbolo.getPertenece_funcion());
        }
    }

    /** Revisa que el id esté declarado en un ámbito visible; si no, agrega el error 540 o 541 y regresa false. */
    private boolean verificarSimbolo(Token token) {
        return verificarSimbolo(token, true);
    }

    /** Igual, pero con registrar en false no escribe la fila 1100 (los errores 540/541 sí se agregan). */
    private boolean verificarSimbolo(Token token, boolean registrar) {
        ambitos = tablaSimbolos.ambitosDe(token.getLexema());

        if(!ambitos.isEmpty()){
            boolean coincide = false;
            for(Integer ambito: ambitos){
                if(pilaAmbitos.contains(ambito)){
                    coincide = true;
                    break;
                }
            }
            if(!coincide){
                erroresAmbitosCont++;
                erroresAmbitos.put(pilaAmbitos.peek(), erroresAmbitos.get(pilaAmbitos.peek()) + 1);
                listaErrores.add(new Error(541, token.getLinea(), token.getLexema(), TipoError.AMBITO));
                if(registrar){
                    agregarResultado(token.getLinea(), 10, 1100, DESC_1100, false, token.getLexema(), 0, "id");
                }
                return false;
            }
        }else{
            erroresAmbitosCont++;
            erroresAmbitos.put(pilaAmbitos.peek(), erroresAmbitos.get(pilaAmbitos.peek()) + 1);
            listaErrores.add(new Error(540, token.getLinea(), token.getLexema(), TipoError.AMBITO));
            if(registrar){
                agregarResultado(token.getLinea(), 10, 1100, DESC_1100, false, token.getLexema(), 0, "id");
            }
            return false;
        }
        if(registrar){
            agregarResultado(token.getLinea(), 10, 1100, DESC_1100, true, token.getLexema(), 0, "id");
        }
        return true;
    }

    /** Inserta el id en el ámbito actual; si ya existe en él agrega el error 542. */
    private boolean insertarSimbolo(Token token, String tipo, String clase) {
        ambitos = tablaSimbolos.ambitosDe(token.getLexema());
        if(ambitos.contains(pilaAmbitos.peek())){
            erroresAmbitosCont++;
            erroresAmbitos.put(pilaAmbitos.peek(), erroresAmbitos.get(pilaAmbitos.peek()) + 1);
            listaErrores.add(new Error(542, token.getLinea(), token.getLexema(), TipoError.AMBITO));
            return false;
        }
        return tablaSimbolos.insertarVariable(token.getLexema(), tipo, clase, pilaAmbitos.peek(), token.getLinea());
    }

    /**
     * Llena la hoja "Semántica 1": una fila por línea con sus temporales, asignaciones y
     * errores de Semántica 1, y la fila de totales pegada a la última línea.
     */
    private void llenarSemantica() {
        Map<Integer, Integer> erroresPorLinea = new TreeMap<>();
        for(Error error: listaErrores){
            // Errores de tipos en operaciones (547-554, también los de una asignación compuesta como -=)
            // y asignaciones incompatibles (555).
            int numero = error.getNumeroError();
            boolean deSemantica1 = error.getTipoError().equals("Semántica 1") || (numero >= 547 && numero <= 555);
            if(deSemantica1 && erroresLadoDerecho.contains(error)){
                erroresPorLinea.merge(error.getLinea(), 1, Integer::sum);
            }
        }

        // Solo las líneas con asignaciones (o con errores de Semántica 1).
        TreeSet<Integer> lineas = new TreeSet<>(asignacionesPorLinea.keySet());
        lineas.addAll(erroresPorLinea.keySet());

        int[] totalTemporales = new int[9];
        int totalAsignaciones = 0, totalErrores = 0;
        int fila = 0;

        for(int linea: lineas){
            List<FilaAsignacion> asignaciones = new ArrayList<>(asignacionesPorLinea.getOrDefault(linea, Collections.emptyList()));
            if(asignaciones.isEmpty()){
                asignaciones.add(new FilaAsignacion("", new int[9])); // línea solo con errores
            }
            // Una fila por asignación; los errores de la línea van en la primera.
            for(int k = 0; k < asignaciones.size(); k++){
                FilaAsignacion asignacion = asignaciones.get(k);
                Row row = sheetSemantica.createRow(++fila);
                celdaCentrada(row, 0).setCellValue(linea);
                for(int i = 0; i < 9; i++){
                    celdaCentrada(row, i + 1).setCellValue(asignacion.temporales[i]);
                    totalTemporales[i] += asignacion.temporales[i];
                }
                celdaCentrada(row, 10).setCellValue(asignacion.texto);
                if(!asignacion.texto.isEmpty()){
                    totalAsignaciones++;
                }
                int errores = k == 0 ? erroresPorLinea.getOrDefault(linea, 0) : 0;
                celdaCentrada(row, 11).setCellValue(errores);
                totalErrores += errores;
            }
        }

        Row rowTotales = sheetSemantica.createRow(++fila);
        celdaCentrada(rowTotales, 0).setCellValue("Totales");
        for(int i = 0; i < 9; i++){
            celdaCentrada(rowTotales, i + 1).setCellValue(totalTemporales[i]);
        }
        celdaCentrada(rowTotales, 10).setCellValue(totalAsignaciones);
        celdaCentrada(rowTotales, 11).setCellValue(totalErrores);
    }

    /**
     * Revisa que el resultado de la expresión quepa en la variable asignada (error 555).
     * En asignaciones compuestas se evalúa como x = x op expresión.
     */
    private void verificarAsignacion(Token resultado) {
        if(tokenAsignado == null){
            return; // no debería pasar; mejor no tronar
        }
        if(!pilaAsignacionesExternas.isEmpty() && (enContexto(Contexto.CONDICION) || enContexto(Contexto.SWITCH))){
            // Asignación dentro de una condición o de un case: como en el compilador de Meza, no tiene fila en
            // Semántica 1 ni regla 1020 (solo genera su cuádruplo), pero sí se revisa que el id pueda recibir un
            // valor (1090). Dentro de los argumentos de Console sí cuenta como una asignación normal.
            String clase = claseDeSimbolo(tokenAsignado.getLexema());
            boolean recibe = clase == null || clase.equals("Variable") || clase.equals("Parametro") || clase.equals("Arreglo");
            agregarResultado(tokenAsignado.getLinea(), 9, 1090, DESC_1090, recibe, tokenAsignado.getLexema(), 570, "id");
            return;
        }
        int tipoVariable = Compatibilidad.tipoDeToken(tokenAsignado.getNumeroToken());
        int tipoValor = Compatibilidad.tipoDeToken(resultado.getNumeroToken());
        int tipoResultado = tipoValor;
        String destino = destinoSemantica != null ? destinoSemantica : tokenAsignado.getLexema();
        asignacionesPorLinea.computeIfAbsent(tokenAsignado.getLinea(), k -> new ArrayList<>())
                .add(new FilaAsignacion(destino + " -> " + textoValor(resultado), temporalesAsignacion.clone()));

        // Clave 1080: como en los compiladores de referencia, solo se revisa que el for tenga inicialización
        // (aquí la tiene); el caso sin asignación da ERROR en la acción 842.
        if(enInicializacionFor()){
            agregarResultado(tokenAsignado.getLinea(), 8, 1080, DESC_1080, true, tokenAsignado.getLexema(), 565, "id");
            pilaContextos.peek().inicializacionVerificada = true;
            return;
        }

        int tabla = -1;
        switch(tokenIgual.getNumeroToken()){
            case -34: tabla = Compatibilidad.SUMA; break;
            case -35: tabla = Compatibilidad.RESTA; break;
            case -36: tabla = Compatibilidad.MULT; break;
            case -37: tabla = Compatibilidad.DIV; break;
            default: break;
        }
        boolean aceptada = true;
        if(tabla >= 0){
            int valor = compatibilidad.consultar(tabla, tipoVariable, tipoValor);
            if(valor > 500){
                // Error de tipos de la operación (547-550): Semántica 1, como los de los operadores.
                listaErrores.add(new Error(valor, tokenAsignado.getLinea(), tokenIgual.getLexema(), TipoError.SEMANTICA));
                tipoValor = Compatibilidad.VARIANT;
                aceptada = false;
            }else{
                tipoValor = Compatibilidad.tipoDeResultado(valor);
            }
        }

        // Una salida void (CLEAR, copy, val) no se puede asignar.
        boolean vacio = resultado.getLexema().equals("TVoid");
        if(vacio || !Compatibilidad.cabe(tipoVariable, tipoValor)){
            // Asignación incompatible: en Semántica 1, como en el compilador de Meza.
            listaErrores.add(new Error(555, tokenAsignado.getLinea(), tokenAsignado.getLexema(), TipoError.SEMANTICA));
            aceptada = false;
        }

        // Regla 2: 1020 para =, 1021 para += y 1022 para -=, *= y /=. El error ya se agregó arriba.
        int clave = 1022;
        if(tokenIgual.getNumeroToken() == -33){
            clave = 1020;
        }else if(tokenIgual.getNumeroToken() == -34){
            clave = 1021;
        }
        agregarResultado(tokenAsignado.getLinea(), 2, clave, DESC_REGLA2, aceptada, tokenAsignado.getLexema(), 0, "id");

        // Regla 9: solo variable, parámetro o arreglo pueden recibir un valor. Un id sin declarar (Variant) se acepta.
        String clase = claseDeSimbolo(tokenAsignado.getLexema());
        boolean recibe = clase == null || clase.equals("Variable") || clase.equals("Parametro") || clase.equals("Arreglo");
        agregarResultado(tokenAsignado.getLinea(), 9, 1090, DESC_1090, recibe, tokenAsignado.getLexema(), 570, "id");
    }

    /** Si se está leyendo la inicialización de un for (o el valor 1 de un for de cadenas o arreglos). */
    private boolean enInicializacionFor() {
        if(pilaContextos.isEmpty()){
            return false;
        }
        Contexto contexto = pilaContextos.peek();
        return contexto.tipo == Contexto.FOR && contexto.fase == Contexto.FASE_INICIALIZACION && contexto.actual == null;
    }

    /** Clase del símbolo (Variable, Parametro, Arreglo, Función...) visible desde el ámbito actual, o null si no existe. */
    private String claseDeSimbolo(String lexema) {
        List<Simbolo> simbolos = tablaSimbolos.getSimbolos();
        for(int i = pilaAmbitos.size() - 1; i >= 0; i--){
            for(Simbolo simbolo: simbolos){
                if(simbolo.getId().equals(lexema) && simbolo.getAmbito() == pilaAmbitos.get(i)){
                    return simbolo.getClase();
                }
            }
        }
        return null;
    }

    /** Tipo de un id usado: Variant si no está declarado, si no el que le da su prefijo. */
    private int tipoDeId(Token id) {
        return idsNoDeclarados.contains(id) ? Compatibilidad.VARIANT : Compatibilidad.tipoDeToken(id.getNumeroToken());
    }

    private boolean esEnteroOVariant(int tipo) {
        return tipo == 1 || tipo == Compatibilidad.VARIANT;
    }

    /** Regla 7 con ++ o --: el id que sigue al operador debe ser entero (#D). */
    private void verificarIncrementoUnario() {
        if(unarioPendiente == null || ultimoIdVerificado == null){
            return;
        }
        boolean aceptada = esEnteroOVariant(tipoDeId(ultimoIdVerificado));
        agregarResultado(ultimoIdVerificado.getLinea(), 7, 1070, DESC_1070_INC, aceptada,
                unarioPendiente.getLexema() + ultimoIdVerificado.getLexema(), 562, "id");
    }

    /**
     * Regla 7 con ! o ~: revisa el valor de ( OR ) y deja en la pila de afuera el resultado del operador,
     * porque el contexto aislado se lo quitó (! da un Boolean y ~ conserva el tipo).
     */
    private void verificarUnario(Contexto unario) {
        if(unario.expresiones.isEmpty()){
            return;
        }
        Expresion expresion = unario.expresiones.get(0);
        if(expresion.resultado == null){
            return;
        }
        int tipo = Compatibilidad.tipoDeToken(expresion.resultado.getNumeroToken());
        boolean negacion = unario.operador.equals("!");
        boolean aceptada;
        if(negacion){
            aceptada = tipo == 7 || tipo == Compatibilidad.VARIANT;
        }else{
            aceptada = tipo <= 3 || tipo == Compatibilidad.VARIANT;
        }
        agregarResultado(expresion.linea, 7, 1070, negacion ? DESC_1070_NOT : DESC_1070_NEG, aceptada,
                unario.operador + "(" + expresion.texto + ")", negacion ? 563 : 564, Compatibilidad.nombreTipo(tipo));
        int tipoResultado = negacion ? 7 : tipo;
        Token temporal = nuevoTemporal(tipoResultado, expresion.linea);
        contarTemporal(expresion.linea, tipoResultado);
        emitir("", unario.operador, expresion.resultado.getLexema(), "", temporal.getLexema());
        if(insertandoPrefijo){
            pilaOperandos.push(temporal);
        }
    }

    /** Un tipo válido para switch y case: cadena (6) o decimal (1). */
    private boolean esCadenaODecimal(int tipo) {
        return tipo == 1 || tipo == 6;
    }

    /** Regla 6, clave 1060: la expresión del switch es cadena o #D (Variant se acepta). */
    private void verificarExpresionSwitch(Contexto cambio) {
        if(cambio.expresiones.isEmpty() || cambio.expresiones.get(0).resultado == null){
            return;
        }
        Expresion exp = cambio.expresiones.get(0);
        int tipoExp = Compatibilidad.tipoDeToken(exp.resultado.getNumeroToken());
        boolean expValida = esCadenaODecimal(tipoExp) || tipoExp == Compatibilidad.VARIANT;
        agregarResultado(exp.linea, 6, 1060, DESC_1060, expValida, exp.texto.toString(), 560, Compatibilidad.nombreTipo(tipoExp));
    }

    /**
     * Regla 6, clave 1061: cada case es cadena o #D y del mismo tipo que la expresión. Si la expresión
     * es Variant o dio ERROR en 1060, su tipo es el del primer case válido. Se revisan todos los case.
     */
    private void verificarSwitch(Contexto cambio) {
        if(cambio.expresiones.isEmpty() || cambio.expresiones.get(0).resultado == null){
            return;
        }
        Expresion exp = cambio.expresiones.get(0);
        int tipoExp = Compatibilidad.tipoDeToken(exp.resultado.getNumeroToken());

        List<Expresion> casos = cambio.expresiones.subList(1, cambio.expresiones.size());
        int tipoEfectivo = esCadenaODecimal(tipoExp) ? tipoExp : -1;
        if(tipoEfectivo < 0){
            for(Expresion caso: casos){
                if(caso.resultado != null && esCadenaODecimal(Compatibilidad.tipoDeToken(caso.resultado.getNumeroToken()))){
                    tipoEfectivo = Compatibilidad.tipoDeToken(caso.resultado.getNumeroToken());
                    break;
                }
            }
        }
        for(Expresion caso: casos){
            if(caso.resultado == null){
                continue;
            }
            int tipoCaso = Compatibilidad.tipoDeToken(caso.resultado.getNumeroToken());
            boolean aceptado = tipoCaso == Compatibilidad.VARIANT
                    || (esCadenaODecimal(tipoCaso) && (tipoEfectivo < 0 || tipoCaso == tipoEfectivo));
            agregarResultado(caso.linea, 6, 1061, DESC_1061, aceptado, caso.texto.toString(), 561, Compatibilidad.nombreTipo(tipoCaso));
        }
    }

    /** Clave 1081: la comparación del for debe ser lógica. */
    private void verificarComparacionFor(Contexto ciclo) {
        Expresion comparacion = ciclo.expresiones.isEmpty() ? null : ciclo.expresiones.get(ciclo.expresiones.size() - 1);
        if(comparacion == null || comparacion.resultado == null){
            return;
        }
        int tipo = Compatibilidad.tipoDeToken(comparacion.resultado.getNumeroToken());
        boolean aceptada = tipo == 7 || tipo == Compatibilidad.VARIANT;
        agregarResultado(comparacion.linea, 8, 1081, DESC_1081, aceptada, comparacion.texto.toString(), 566, Compatibilidad.nombreTipo(tipo));
    }

    /** Clave 1082: el incremento es ++x, --x o una asignación sobre un id entero (#D). Otra cosa es ERROR. */
    private void verificarIncrementoFor(Contexto ciclo) {
        Expresion incremento = ciclo.expresiones.isEmpty() ? null : ciclo.expresiones.get(ciclo.expresiones.size() - 1);
        if(incremento == null || incremento.tokens.isEmpty()){
            return;
        }
        Token id = null;
        int primero = incremento.tokens.get(0).getNumeroToken();
        if((primero == -1 || primero == -2) && incremento.tokens.size() > 1){
            id = incremento.tokens.get(1);
        }else{
            for(Token token: incremento.tokens){
                if(token.getNumeroToken() <= -33 && token.getNumeroToken() >= -37){
                    id = incremento.tokens.get(0);
                    break;
                }
            }
        }
        boolean aceptada = id != null && esEnteroOVariant(tipoDeId(id));
        agregarResultado(incremento.linea, 8, 1082, DESC_1082, aceptada, incremento.texto.toString(), 567, id != null ? "id" : "-");
    }

    /**
     * Claves 1083 y 1084: for(valor1 : valor2). Si valor2 es cadena, valor1 debe ser #D (1083). Si es arreglo,
     * valor1 debe ser del mismo tipo (1084). Un valor2 Variant se toma como arreglo del tipo de valor1; si
     * ambos son Variant se aceptan las dos claves.
     */
    private void verificarForEach(Contexto ciclo) {
        if(ciclo.valor1 == null || ciclo.expresiones.isEmpty() || ciclo.expresiones.get(0).resultado == null){
            return;
        }
        Expresion valor2 = ciclo.expresiones.get(0);
        int tipo1 = Compatibilidad.tipoDeToken(ciclo.valor1.getNumeroToken());
        int tipo2 = Compatibilidad.tipoDeToken(valor2.resultado.getNumeroToken());
        boolean variant1 = tipo1 == Compatibilidad.VARIANT, variant2 = tipo2 == Compatibilidad.VARIANT;
        String lexema = ciclo.valor1.getLexema() + " : " + valor2.texto;

        boolean esArreglo = false;
        if(valor2.tokens.size() == 1 && !idsNoDeclarados.contains(valor2.tokens.get(0))){
            int[] dimensiones = buscarDimensiones(valor2.tokens.get(0).getLexema());
            esArreglo = dimensiones != null && dimensiones.length > 0;
        }

        if(esArreglo){
            boolean aceptada = variant1 || variant2 || tipo1 == tipo2;
            agregarResultado(valor2.linea, 8, 1084, DESC_1084, aceptada, lexema, 569, Compatibilidad.nombreTipo(tipo2));
        }else if(variant2){
            if(variant1){
                agregarResultado(valor2.linea, 8, 1083, DESC_1083, true, lexema, 568, Compatibilidad.nombreTipo(tipo2));
            }
            agregarResultado(valor2.linea, 8, 1084, DESC_1084, true, lexema, 569, Compatibilidad.nombreTipo(tipo2));
        }else if(tipo2 == 6){
            agregarResultado(valor2.linea, 8, 1083, DESC_1083, variant1 || tipo1 == 1, lexema, 568, Compatibilidad.nombreTipo(tipo2));
        }else{
            agregarResultado(valor2.linea, 8, 1084, DESC_1084, false, lexema, 569, Compatibilidad.nombreTipo(tipo2)); // no es cadena ni arreglo
        }
    }

    /**
     * Registra una verificación de regla para las hojas "Semantica 2". Si no se aceptó y se da un número de
     * error (mayor a 0), también lo agrega a la lista de errores como semántico. El tope de pila es lo que
     * se evaluó (id, tipo del temporal, nº de dimensiones o parámetros...) para la hoja "Semantica 2-Base".
     */
    private void agregarResultado(int linea, int regla, int clave, String descripcion, boolean aceptada, String lexema, int numeroError, String topePila) {
        agregarResultado(linea, regla, clave, descripcion, aceptada, lexema, numeroError, topePila, TipoError.SEMANTICA2);
    }

    /** Igual, indicando el tipo del error (Semántica 2 para las 16 reglas, Semántica 3 para las funciones predefinidas). */
    private void agregarResultado(int linea, int regla, int clave, String descripcion, boolean aceptada, String lexema,
            int numeroError, String topePila, TipoError tipoError) {
        resultadosReglas.add(new ResultadoRegla(linea, regla, clave, descripcion, aceptada, lexema, pilaAmbitos.peek(), topePila));
        if(!aceptada && numeroError > 0){
            listaErrores.add(new Error(numeroError, linea, lexema, tipoError));
        }
    }

    /**
     * Empieza a evaluar una expresión aparte (condición o índice): guarda las pilas de la
     * expresión de afuera y arranca unas limpias para no mezclar sus operandos.
     */
    private void abrirExpresion(Contexto contexto, int linea) {
        Expresion expresion = new Expresion();
        expresion.linea = linea;
        expresion.operandosPrevios = pilaOperandos;
        expresion.operadoresPrevios = pilaOperadores;
        expresion.prefijoPrevio = insertandoPrefijo;
        expresion.aislada = true;
        pilaOperandos = new Stack<>();
        pilaOperadores = new Stack<>();
        insertandoPrefijo = true;
        contexto.actual = expresion;
    }

    /** Como abrirExpresion pero sin tocar las pilas: solo junta los tokens y el texto (para un incremento que puede ser asignación). */
    private void capturarExpresion(Contexto contexto, int linea) {
        Expresion expresion = new Expresion();
        expresion.linea = linea;
        contexto.actual = expresion;
    }

    /** Termina la expresión abierta: toma su resultado y restaura las pilas de afuera. */
    private void cerrarExpresion(Contexto contexto) {
        Expresion expresion = contexto.actual;
        if(expresion == null){
            return;
        }
        if(expresion.aislada){
            expresion.resultado = pilaOperandos.isEmpty() ? null : pilaOperandos.pop();
            pilaOperandos = expresion.operandosPrevios;
            pilaOperadores = expresion.operadoresPrevios;
            insertandoPrefijo = expresion.prefijoPrevio;
        }
        contexto.expresiones.add(expresion);
        contexto.actual = null;
    }

    /** Agrega el token consumido a todas las expresiones que están abiertas, para tener su texto y sus tokens. */
    private void registrarToken(Token token) {
        for(Contexto contexto: pilaContextos){
            if(contexto.actual != null){
                contexto.actual.tokens.add(token);
                contexto.actual.texto.append(token.getLexema());
            }else if(contexto.tipo == Contexto.FOR && contexto.fase == Contexto.FASE_INICIALIZACION && token.getNumeroToken() != -9){
                contexto.textoInicializacion.append(token.getLexema());
            }
        }
    }

    /** Regla 1 (claves 1010 a 1013): la expresión de la condición debe ser lógica. */
    private void verificarCondicion(Contexto condicion) {
        if(condicion.expresiones.isEmpty() || condicion.expresiones.get(0).resultado == null){
            return;
        }
        Expresion expresion = condicion.expresiones.get(0);
        int tipo = Compatibilidad.tipoDeToken(expresion.resultado.getNumeroToken());
        // Variant (id no declarado o error previo en la expresión) no se vuelve a reportar.
        boolean aceptada = tipo == 7 || tipo == Compatibilidad.VARIANT;
        agregarResultado(expresion.linea, 1, condicion.clave, DESC_REGLA1, aceptada, expresion.texto.toString(), 556, Compatibilidad.nombreTipo(tipo));
    }

    /** Tamaños declarados del id visible desde el ámbito actual, o null si no se declaró en ningún ámbito abierto. */
    private int[] buscarDimensiones(String lexema) {
        for(int i = pilaAmbitos.size() - 1; i >= 0; i--){
            int[] tamaños = arreglosDeclarados.get(pilaAmbitos.get(i) + "|" + lexema);
            if(tamaños != null){
                return tamaños;
            }
        }
        return null;
    }

    /**
     * Reglas 3, 4 y 5 (claves 1030, 1040 y 1050) para un uso de arreglo, por cada índice: la 3, si pasa
     * la 4 y si pasa la 5.
     */
    private void verificarArreglo(Contexto uso) {
        Token id = uso.arreglo;
        if(id == null || !uso.declarado){
            return; // sin declarar: ya se reportó 540 o 541
        }
        int[] tamaños = buscarDimensiones(id.getLexema());
        int declaradas = tamaños == null ? 0 : tamaños.length;

        String topeDimensiones = declaradas > 0 ? String.valueOf(declaradas) : "-";

        // Por cada índice se revisa la cadena 3 -> 4 -> 5. Un índice que sobra da 1030 ERROR.
        for(int i = 0; i < uso.expresiones.size(); i++){
            Expresion indice = uso.expresiones.get(i);
            boolean declarada = i < declaradas;
            agregarResultado(id.getLinea(), 3, 1030, DESC_REGLA3, declarada, id.getLexema(), 557, topeDimensiones);
            if(!declarada || indice.resultado == null){
                continue;
            }
            int tipo = Compatibilidad.tipoDeToken(indice.resultado.getNumeroToken());
            // Entera: Bin, Dec, Oct o Hex. Variant no se vuelve a reportar.
            boolean entera = tipo <= 3 || tipo == Compatibilidad.VARIANT;
            agregarResultado(indice.linea, 4, 1040, DESC_REGLA4, entera, indice.texto.toString(), 558, Compatibilidad.nombreTipo(tipo));
            if(!entera){
                continue;
            }

            // Solo se revisa el rango si el índice es una constante sola (5 o -1). Una expresión (4*25, x+A)
            // da un temporal cuyo valor no se conoce al compilar, así que se acepta.
            boolean constanteSola = indice.tokens.size() == 1
                    || (indice.tokens.size() == 2 && (indice.tokens.get(0).getNumeroToken() == -11 || indice.tokens.get(0).getNumeroToken() == -12));
            Long valor = constanteSola ? EvaluadorConstante.evaluar(indice.tokens) : null;
            boolean enRango = valor == null || (valor >= 0 && valor < tamaños[i]);
            agregarResultado(indice.linea, 5, 1050, DESC_REGLA5, enRango, indice.texto.toString(), 559, Compatibilidad.nombreTipo(tipo));
        }
        if(uso.expresiones.size() < declaradas){
            agregarResultado(id.getLinea(), 3, 1030, DESC_REGLA3, false, id.getLexema(), 557, topeDimensiones); // faltan índices
        }
    }

    /**
     * Reglas 11 y 12 al declarar con def: un id sin prefijo debe quedar con clase Procedimiento (1110)
     * y uno con prefijo con clase Función (1120). Deja la función lista para sus parámetros y returns.
     */
    private void declararFuncion(Token id, boolean procedimiento, boolean insertada) {
        Funcion funcion = new Funcion();
        funcion.id = id;
        funcion.procedimiento = procedimiento;
        funcion.tipo = Compatibilidad.tipoDeToken(id.getNumeroToken());
        if(insertada){
            funcionesDeclaradas.put(pilaAmbitos.peek() + "|" + id.getLexema(), funcion);
        }
        pilaFunciones.push(funcion);
        funcionEnParametros = funcion;

        String clase = claseDeSimbolo(id.getLexema());
        if(procedimiento){
            agregarResultado(id.getLinea(), 11, 1110, DESC_1110, "Procedimiento".equals(clase), id.getLexema(), 571, "proc");
        }else{
            agregarResultado(id.getLinea(), 12, 1120, DESC_1120, "Función".equals(clase), id.getLexema(), 572, "func");
        }
    }

    /** Función o procedimiento visible desde el ámbito actual, o null si no hay. */
    private Funcion buscarFuncion(String lexema) {
        for(int i = pilaAmbitos.size() - 1; i >= 0; i--){
            Funcion funcion = funcionesDeclaradas.get(pilaAmbitos.get(i) + "|" + lexema);
            if(funcion != null){
                return funcion;
            }
        }
        return null;
    }

    /** Regla 13, clave 1131: el return de una función debe ser de su tipo. Regla 14, clave 1140: un procedimiento no lleva return. */
    private void verificarReturn(Contexto retorno) {
        if(pilaFunciones.isEmpty() || retorno.expresiones.isEmpty()){
            return; // return fuera de una función
        }
        Funcion funcion = pilaFunciones.peek();
        funcion.returns++;
        Expresion expresion = retorno.expresiones.get(0);
        String lexema = "return " + expresion.texto;
        if(funcion.procedimiento){
            agregarResultado(expresion.linea, 14, 1140, DESC_1140, false, lexema, 575, "return");
            return;
        }
        int tipo = expresion.resultado == null ? Compatibilidad.VARIANT : Compatibilidad.tipoDeToken(expresion.resultado.getNumeroToken());
        agregarResultado(expresion.linea, 13, 1131, DESC_1131, Compatibilidad.cabe(funcion.tipo, tipo), lexema, 574, nombreTipoCorto(funcion.tipo));
    }

    /**
     * Al terminar una función, clave 1130: debe tener por lo menos un return. Un procedimiento sin return
     * da 1140 ACEPT. Las filas llevan la línea del def para que salgan antes que las de sus return.
     */
    private void terminarFuncion(Funcion funcion) {
        if(funcion.procedimiento){
            if(funcion.returns == 0){
                agregarResultado(funcion.id.getLinea(), 14, 1140, DESC_1140, true, funcion.id.getLexema(), 575, "}");
            }
        }else{
            agregarResultado(funcion.id.getLinea(), 13, 1130, DESC_1130, funcion.returns > 0, funcion.id.getLexema(), 573, "return");
        }
    }

    /**
     * Por cada argumento, regla 15 (1150): debe tener un parámetro declarado en su posición; si sobra da
     * ERROR y no se revisa la 16. Si pasa, regla 16 (1160): debe ser del tipo de ese parámetro. Si faltan
     * argumentos se agrega una 1150 ERROR al final.
     */
    private void verificarLlamada(Contexto llamada) {
        if(llamada.arreglo == null || !llamada.declarado){
            return; // no declarado: ya está la fila 1100
        }
        Funcion funcion = buscarFuncion(llamada.arreglo.getLexema());
        if(funcion == null){
            return; // no es función ni procedimiento
        }
        String nombre = llamada.arreglo.getLexema();
        int parametros = funcion.tiposParametros.size();
        for(int i = 0; i < llamada.expresiones.size(); i++){
            Expresion argumento = llamada.expresiones.get(i);
            boolean declarado = i < parametros;
            agregarResultado(argumento.linea, 15, 1150, DESC_1150, declarado, nombre, 576, String.valueOf(parametros));
            if(!declarado){
                continue; // sobra este argumento
            }
            int tipo = argumento.resultado == null ? Compatibilidad.VARIANT : Compatibilidad.tipoDeToken(argumento.resultado.getNumeroToken());
            boolean aceptado = Compatibilidad.cabe(funcion.tiposParametros.get(i), tipo);
            agregarResultado(argumento.linea, 16, 1160, DESC_1160, aceptado, argumento.texto.toString(), 577, nombreTipoCorto(funcion.tiposParametros.get(i)));
        }
        if(llamada.expresiones.size() < parametros){
            agregarResultado(llamada.arreglo.getLinea(), 15, 1150, DESC_1150, false, nombre, 576, "-"); // faltan argumentos
        }
    }

    private static final int[] CLAVES = {1010, 1011, 1012, 1013, 1020, 1021, 1022, 1030, 1040, 1050, 1060, 1061, 1070,
        1080, 1081, 1082, 1083, 1084, 1090, 1100, 1110, 1120, 1130, 1131, 1140, 1150, 1160};

    // ===== Semántica 3: funciones predefinidas (resources/TablaFunciones.xlsx) =====

    /** Tipos permitidos por cada regla de entrada (índices de Compatibilidad: 0 Bin ... 7 Boolean). */
    private static final Map<Integer, int[]> TIPOS_ENTRADA = new HashMap<>();
    /** Reglas de entrada en las que el parámetro tiene que ser un identificador (no constante ni expresión). */
    private static final Set<Integer> ENTRADA_SOLO_ID = Set.of(2006, 2007);
    /** Por cada token de función: la regla de entrada de cada parámetro y, al final, la regla de salida. */
    private static final Map<Integer, int[]> REGLAS_FUNCION = new HashMap<>();
    static {
        TIPOS_ENTRADA.put(2002, new int[]{1, 4, 5});
        TIPOS_ENTRADA.put(2003, new int[]{0, 1, 2, 3, 4, 5});
        TIPOS_ENTRADA.put(2004, new int[]{1});
        TIPOS_ENTRADA.put(2005, new int[]{6});
        TIPOS_ENTRADA.put(2006, new int[]{6});
        TIPOS_ENTRADA.put(2007, new int[]{0, 1, 2, 3});
        TIPOS_ENTRADA.put(2008, new int[]{0, 1, 2, 3, 4, 5, 7});
        TIPOS_ENTRADA.put(2009, new int[]{0, 1, 2, 3});
        TIPOS_ENTRADA.put(2010, new int[]{4, 5});

        REGLAS_FUNCION.put(-78, new int[]{2011});                   // CLEAR (sin parámetros: 2001)
        REGLAS_FUNCION.put(-79, new int[]{2002, 2012});             // SQRT
        REGLAS_FUNCION.put(-80, new int[]{2003, 2004, 2013});       // POW
        REGLAS_FUNCION.put(-81, new int[]{2002, 2004, 2012});       // SQRTV
        REGLAS_FUNCION.put(-82, new int[]{2005, 2014});             // STRLEN
        REGLAS_FUNCION.put(-83, new int[]{2005, 2005, 2015});       // concat
        REGLAS_FUNCION.put(-84, new int[]{2006, 2005, 2011});       // copy
        REGLAS_FUNCION.put(-85, new int[]{2007, 2007, 2004, 2011}); // val
        REGLAS_FUNCION.put(-86, new int[]{2008, 2006, 2016});       // str
        REGLAS_FUNCION.put(-87, new int[]{2002, 2012});             // sin
        REGLAS_FUNCION.put(-88, new int[]{2002, 2012});             // cos
        REGLAS_FUNCION.put(-89, new int[]{2002, 2012});             // tan
        REGLAS_FUNCION.put(-90, new int[]{2009, 2015});             // chr
        REGLAS_FUNCION.put(-91, new int[]{2010, 2017});             // pred
        REGLAS_FUNCION.put(-92, new int[]{2010, 2017});             // succ
        REGLAS_FUNCION.put(-93, new int[]{2009, 2018});             // inc
        REGLAS_FUNCION.put(-94, new int[]{2009, 2018});             // dec
        REGLAS_FUNCION.put(-95, new int[]{2002, 2012});             // sqr
    }

    /** Tope Pila de cada regla de entrada y de salida en la hoja "Semantica 2-Base": los tipos que acepta o genera. */
    private static final Map<Integer, String> DESC_ENTRADA = Map.of(
            2002, "TDec/TReal/TExp/id", 2003, "TBin/TDec/TOct/THex/TReal/TExp/id", 2004, "TDec/id",
            2005, "TCadena/id", 2006, "id TCadena", 2007, "id TBin/TDec/TOct/THex",
            2008, "TBin/TDec/TOct/THex/TReal/TExp/TBoolean/id", 2009, "TBin/TDec/TOct/THex/id", 2010, "TReal/TExp/id");
    private static final Map<Integer, String> DESC_SALIDA = Map.of(
            2011, "TVoid", 2012, "TExp", 2013, "TBin/TDec/TOct/THex/TReal/TExp", 2014, "TDec", 2015, "TCadena",
            2016, "TBoolean", 2017, "TReal/TExp", 2018, "TBin/TDec/TOct/THex");
    private static final String[] NOMBRES_TEMPORAL = {"TBin", "TDec", "TOct", "THex", "TReal", "TExp", "TCadena", "TBoolean", "TVariant"};

    private ResultadoRegla ultimoResultado() {
        return resultadosReglas.get(resultadosReglas.size() - 1);
    }

    /** Valores permitidos en val_p3 cuando es una constante (la base del número). */
    private static final Set<Long> BASES_VAL = Set.of(2L, 8L, 10L, 16L);

    /**
     * Verifica una llamada a una función predefinida: cada parámetro contra su regla de entrada
     * (2001-2010) y luego la salida (2011-2018), que siempre se acepta. Si el parámetro 1 no es válido,
     * pow, pred y succ devuelven Exp, e inc y dec devuelven Dec. El temporal de salida queda como
     * operando de la expresión de afuera.
     */
    private void verificarFuncionPredefinida(Contexto funcion) {
        int[] reglas = REGLAS_FUNCION.get(funcion.clave);
        if(reglas == null){
            return;
        }
        int linea = funcion.linea;
        String nombre = NOMBRES_FUNCION.get(funcion.clave);

        if(funcion.clave == -78){
            agregarResultado(linea, 2001, 2001, "", true, "-", 578, "Sin parametros", TipoError.SEMANTICA3);
            ultimoResultado().setFuncion(nombre);
        }
        int tipoPrimero = Compatibilidad.VARIANT;
        for(int i = 0; i < reglas.length - 1 && i < funcion.expresiones.size(); i++){
            Expresion parametro = funcion.expresiones.get(i);
            int clave = reglas[i];
            int tipo = parametro.resultado == null ? Compatibilidad.VARIANT : Compatibilidad.tipoDeToken(parametro.resultado.getNumeroToken());
            // La salida de CLEAR, copy o val (void) no sirve como parámetro de nada.
            boolean vacio = parametro.resultado != null && parametro.resultado.getLexema().equals("TVoid");
            // null tampoco se acepta como parámetro de una función predefinida.
            boolean nulo = parametro.tokens.size() == 1 && parametro.tokens.get(0).getNumeroToken() == -71;
            boolean aceptado = tipo == Compatibilidad.VARIANT && !vacio && !nulo;
            for(int permitido: TIPOS_ENTRADA.get(clave)){
                aceptado |= tipo == permitido;
            }
            // 2006 y 2007 piden un identificador (también un elemento de arreglo). Una expresión que ya dio
            // error antes (Variant) se acepta sin volver a penalizarla.
            boolean variantPorError = tipo == Compatibilidad.VARIANT && !vacio && !nulo && !esIdentificador(parametro.tokens);
            if(ENTRADA_SOLO_ID.contains(clave) && !variantPorError){
                aceptado &= esIdentificador(parametro.tokens);
            }
            if(funcion.clave == -85 && i == 2 && aceptado){
                // val_p3: si es constante solo se permiten 2, 8, 10 o 16.
                Long valor = EvaluadorConstante.evaluar(parametro.tokens);
                aceptado = valor == null || BASES_VAL.contains(valor);
            }
            if(i == 0){
                // Para la salida, un p1 inválido o no declarado (Variant) cuenta como inválido.
                tipoPrimero = aceptado && tipo != Compatibilidad.VARIANT ? tipo : -1;
            }
            contarFuncion(nombre + "_p" + (i + 1), aceptado);
            agregarResultado(parametro.linea, clave, clave, "", aceptado, parametro.texto.toString(),
                    578 + (clave - 2001), clave == 2004 && funcion.clave == -85 ? "TDec(2,8,10,16)/id" : DESC_ENTRADA.get(clave),
                    TipoError.SEMANTICA3);
            ultimoResultado().setFuncion(nombre + "_p" + (i + 1));
        }

        // Tipo del temporal de salida.
        int salida = reglas[reglas.length - 1];
        boolean vacia = salida == 2011;
        int tipoSalida;
        switch(salida){
            case 2012: tipoSalida = 5; break;           // Exp
            case 2014: tipoSalida = 1; break;           // Dec
            case 2015: tipoSalida = 6; break;           // Cadena
            case 2016: tipoSalida = 7; break;           // Boolean
            case 2013: tipoSalida = tipoPrimero == 4 || tipoPrimero < 0 ? 5 : tipoPrimero; break; // tipo de p1 (Real da Exp), o Exp
            case 2017: tipoSalida = tipoPrimero >= 0 ? tipoPrimero : 5; break; // tipo de p1, o Exp
            case 2018: tipoSalida = tipoPrimero >= 0 ? tipoPrimero : 1; break;            // tipo de p1, o Dec
            default: tipoSalida = Compatibilidad.VARIANT; break; // void
        }

        Token temporal;
        if(vacia){
            temporal = new Token(Compatibilidad.tokenTemporal(Compatibilidad.VARIANT), "TVoid", linea);
        }else{
            temporal = nuevoTemporal(tipoSalida, linea);
            contarTemporal(linea, tipoSalida);
        }
        List<String> argumentos = new ArrayList<>();
        for(Expresion parametro: funcion.expresiones){
            argumentos.add(parametro.resultado == null ? "" : parametro.resultado.getLexema());
        }
        if(funcion.clave == -78){
            emitir("", "CALL", "CLEAR", "", "void"); // CLEAR no lleva argumentos: una sola fila
        }else{
            emitir("", "CALL", nombre.toLowerCase(), "", "");
            emitirArgumentos(argumentos, vacia ? "void" : temporal.getLexema());
        }
        String tope = DESC_SALIDA.get(salida);
        String valorSalida = vacia ? "TVoid" : NOMBRES_TEMPORAL[tipoSalida];
        contarFuncion(nombre, true);
        agregarResultado(linea, salida, salida, "", true, valorSalida, 588, tope, TipoError.SEMANTICA3);
        ultimoResultado().setFuncion(nombre);

        if(insertandoPrefijo){
            pilaOperandos.push(temporal);
        }
    }

    /** Nombre de cada función predefinida en la hoja "Semántica 3", en el orden en que se listan. */
    private static final Map<Integer, String> NOMBRES_FUNCION = new TreeMap<>(Map.ofEntries(
            Map.entry(-78, "CLEAR"), Map.entry(-90, "chr"), Map.entry(-83, "concat"), Map.entry(-84, "copy"),
            Map.entry(-88, "cos"), Map.entry(-94, "dec"), Map.entry(-93, "inc"), Map.entry(-80, "pow"),
            Map.entry(-91, "pred"), Map.entry(-87, "sin"), Map.entry(-95, "sqr"), Map.entry(-79, "sqrt"),
            Map.entry(-81, "sqrtv"), Map.entry(-86, "str"), Map.entry(-82, "strlen"), Map.entry(-92, "succ"),
            Map.entry(-89, "tan"), Map.entry(-85, "val")));

    private void contarFuncion(String nombre, boolean aceptado) {
        int[] cuenta = contadoresFunciones.computeIfAbsent(nombre, k -> new int[3]);
        cuenta[0]++;
        cuenta[aceptado ? 1 : 2]++;
    }

    /**
     * Llena la hoja "Semántica 3": por cada función una fila con sus llamadas (Salida) y, debajo, una por
     * parámetro (función_pN) con sus Entradas; en ambas cuántas se aceptaron y cuántas dieron error.
     */
    private void llenarSemantica3() {
        List<String> nombres = new ArrayList<>(NOMBRES_FUNCION.values());
        Collections.sort(nombres); // CLEAR primero y luego las demás en orden alfabético, como en el ejemplo
        int fila = 0;
        for(String nombre: nombres){
            int token = 0;
            for(Map.Entry<Integer, String> entrada: NOMBRES_FUNCION.entrySet()){
                if(entrada.getValue().equals(nombre)){
                    token = entrada.getKey();
                }
            }
            int[] cuenta = contadoresFunciones.getOrDefault(nombre, new int[3]);
            Row row = sheetSemantica3.createRow(++fila);
            row.createCell(0).setCellValue(nombre);
            row.createCell(2).setCellValue(cuenta[0]);
            row.createCell(3).setCellValue(cuenta[1]);
            row.createCell(4).setCellValue(cuenta[2]);

            int parametros = REGLAS_FUNCION.get(token).length - 1;
            for(int p = 1; p <= parametros; p++){
                int[] cuentaParametro = contadoresFunciones.getOrDefault(nombre + "_p" + p, new int[3]);
                Row rowParametro = sheetSemantica3.createRow(++fila);
                rowParametro.createCell(0).setCellValue(nombre + "_p" + p);
                rowParametro.createCell(1).setCellValue(cuentaParametro[0]);
                rowParametro.createCell(3).setCellValue(cuentaParametro[1]);
                rowParametro.createCell(4).setCellValue(cuentaParametro[2]);
            }
        }
    }

    /** Si la expresión es solo un identificador, o un elemento de arreglo (id[...]). */
    private static boolean esIdentificador(List<Token> tokens) {
        if(tokens.isEmpty() || !esTokenId(tokens.get(0).getNumeroToken())){
            return false;
        }
        if(tokens.size() == 1){
            return true;
        }
        if(tokens.get(1).getNumeroToken() != -47 || tokens.get(tokens.size() - 1).getNumeroToken() != -48){
            return false;
        }
        int profundidad = 0;
        for(int i = 1; i < tokens.size(); i++){
            int numero = tokens.get(i).getNumeroToken();
            if(numero == -47){
                profundidad++;
            }else if(numero == -48){
                profundidad--;
                if(profundidad == 0 && i != tokens.size() - 1){
                    return false; // el corchete de id[...] se cierra antes del final: es una expresión
                }
            }
        }
        return profundidad == 0;
    }

    /**
     * Una llamada a un procedimiento del usuario no devuelve nada: el operando que dejó su id en la
     * expresión se cambia por un temporal void (TVoid), que ninguna regla acepta.
     */
    private void marcarLlamadaVacia(Contexto llamada) {
        if(llamada.arreglo == null || !insertandoPrefijo || pilaOperandos.isEmpty()){
            return;
        }
        Funcion funcion = buscarFuncion(llamada.arreglo.getLexema());
        if(funcion != null && funcion.procedimiento && pilaOperandos.peek().getLexema().equals(llamada.arreglo.getLexema())){
            pilaOperandos.pop();
            pilaOperandos.push(new Token(Compatibilidad.tokenTemporal(Compatibilidad.VARIANT), "TVoid", llamada.arreglo.getLinea()));
        }
    }

    // ===================== CÓDIGO INTERMEDIO =====================

    /**
     * Si ya no se genera código intermedio: hay algún error de ámbito o semántico. Como en el compilador de Meza,
     * los errores léxicos y los de sintaxis de los que el análisis se recupera (517, 533...) no cortan; un error
     * de sintaxis que detiene el análisis termina todo de todos modos.
     */
    private boolean codigoCortado() {
        for(Error error: listaErrores){
            if(!error.getTipoError().equals("Sintáxis")){
                return true;
            }
        }
        return false;
    }

    /**
     * Agrega un cuádruplo y lo cuenta en la hoja Cont-CI del ámbito actual. En cuanto existe cualquier
     * error (léxico, sintáctico, de ámbito o semántico) se deja de generar, así la hoja queda cortada ahí.
     */
    private void emitir(String etiqueta, String accion, String valor1, String valor2, String resultado) {
        ultimaFila = null;
        int[] cuenta = contadoresCI.computeIfAbsent(pilaAmbitos.peek(), k -> new int[24]);
        // Los métodos (DEF y Main), y el temporal de retorno TDnombre de cada función, se cuentan en Cont-CI
        // aunque ya no se genere código por un error.
        boolean metodo = accion.equals("Metodo");
        if(metodo){
            cuenta[23]++;
            if(!valor1.equals("Main")){
                cuenta[22]++;
                Funcion funcion = pilaFunciones.isEmpty() ? null : pilaFunciones.peek();
                if(funcion != null && !funcion.procedimiento && funcion.tipo < 8){
                    cuenta[funcion.tipo]++;
                }
            }
        }
        if(codigoCortado()){
            return;
        }
        ultimaFila = new String[]{etiqueta, accion, valor1, valor2, resultado};
        codigoIntermedio.add(ultimaFila);
        if(!etiqueta.isEmpty()){
            if(etiqueta.startsWith("if-E")) cuenta[17]++;
            else if(etiqueta.startsWith("For-E")) cuenta[18]++;
            else if(etiqueta.startsWith("do-E")) cuenta[19]++;
            else if(etiqueta.startsWith("Whi-E")) cuenta[20]++;
            else if(etiqueta.startsWith("Switch-E")) cuenta[21]++;
        }
        if(accion.equals("ARR")) cuenta[8]++;
        else if(accion.equals("CALL")) cuenta[9]++;
        else if(accion.equals("=")) cuenta[10]++;
        else if(ACCIONES_RELACIONALES.contains(accion)) cuenta[11]++;
        else if(ACCIONES_LOGICAS.contains(accion)) cuenta[12]++;
        else if(ACCIONES_ARITMETICAS.contains(accion)) cuenta[13]++;
        else if(ACCIONES_TURNO.contains(accion)) cuenta[14]++;
        else if(accion.equals("JF")) cuenta[15]++;
        else if(accion.equals("JMP") || accion.equals("JT")) cuenta[16]++; // el JT del do-while cuenta como salto
    }

    /** Nuevo temporal del tipo dado (TDec1, Texp2...), contado en Cont-CI si se está generando código. */
    private Token nuevoTemporal(int tipo, int linea) {
        String nombre = Compatibilidad.prefijoTemporal(tipo) + (++contadoresTemporales[tipo]);
        if(!codigoCortado() && tipo < 8){
            contadoresCI.computeIfAbsent(pilaAmbitos.peek(), k -> new int[24])[tipo]++;
        }
        Token temporal = new Token(Compatibilidad.tokenTemporal(tipo), nombre, linea);
        temporalesGenerados.add(temporal);
        return temporal;
    }

    /** Cuenta un temporal en la hoja "Semántica 1", solo si es parte del lado derecho de una asignación. */
    private void contarTemporal(int linea, int tipo) {
        if(enLadoDerecho){
            temporalesAsignacion[tipo]++;
        }
    }

    /**
     * Valor de una asignación en la hoja "Semántica 1": el tipo si es el temporal de una operación o función
     * predefinida (TDec, Texp...); si no, el operando tal cual (id, constante, arreglo o función de usuario).
     */
    private String textoValor(Token resultado) {
        Token original = originalesCI.getOrDefault(resultado, resultado);
        // Un id no declarado (o fuera de ámbito) se trata como Variant: se escribe TVariant.
        if(temporalesGenerados.contains(original)
                || (original.getNumeroToken() == Compatibilidad.tokenTemporal(Compatibilidad.VARIANT)
                    && !original.getLexema().equals("TVoid"))){ // la salida void de CLEAR, copy o val se queda como TVoid
            return Compatibilidad.nombreTipo(Compatibilidad.tipoDeToken(original.getNumeroToken()));
        }
        return original.getLexema();
    }

    /** Si el for que se está leyendo es clásico (for (#Di = 0; ...)) y no de cadenas o arreglos (for (#Di : x)). */
    private boolean esForClasico() {
        int siguiente = posicionToken + 1;
        return siguiente >= tokensPendientes.size() || tokensPendientes.get(siguiente).getNumeroToken() != -10;
    }

    private static boolean esTemporal(Token token) {
        return token.getNumeroToken() <= -110 && token.getNumeroToken() >= -118;
    }

    /** Nombre del método que se está generando: la función cuyo cuerpo se lee, o Main. */
    private String nombreMetodo() {
        return pilaFunciones.isEmpty() ? "Main" : pilaFunciones.peek().id.getLexema();
    }

    /** Valores de una llamada o arreglo de dos en dos por fila; el resultado va en la última fila. */
    private void emitirArgumentos(List<String> valores, String resultado) {
        if(valores.isEmpty()){
            emitir("", "", "", "", resultado);
            return;
        }
        for(int i = 0; i < valores.size(); i += 2){
            boolean ultima = i + 2 >= valores.size();
            emitir("", "", valores.get(i), i + 1 < valores.size() ? valores.get(i + 1) : "", ultima ? resultado : "");
        }
    }

    /** Asignación: "= destino resultado"; en las compuestas (+=, -=...) primero la operación con un temporal. */
    private void emitirAsignacion(Token resultado) {
        if(tokenAsignado == null || tokenIgual == null){
            return;
        }
        String destino = destinoCI != null ? destinoCI : tokenAsignado.getLexema();
        int tabla = -1;
        String operador = null;
        switch(tokenIgual.getNumeroToken()){
            case -34: tabla = Compatibilidad.SUMA; operador = "+"; break;
            case -35: tabla = Compatibilidad.RESTA; operador = "-"; break;
            case -36: tabla = Compatibilidad.MULT; operador = "*"; break;
            case -37: tabla = Compatibilidad.DIV; operador = "/"; break;
            default: break;
        }
        if(operador == null){
            emitir("", "=", destino, "", resultado.getLexema());
            return;
        }
        int valor = compatibilidad.consultar(tabla, Compatibilidad.tipoDeToken(tokenAsignado.getNumeroToken()),
                Compatibilidad.tipoDeToken(resultado.getNumeroToken()));
        Token temporal = nuevoTemporal(valor > 500 ? Compatibilidad.VARIANT : Compatibilidad.tipoDeResultado(valor), resultado.getLinea());
        emitir("", operador, destino, resultado.getLexema(), temporal.getLexema());
        emitir("", "=", destino, "", temporal.getLexema());
    }

    /**
     * Acceso a un arreglo: "ARR nombre" y sus índices; el elemento queda en un temporal. Si el arreglo recibe
     * la asignación ese temporal es el destino, si no reemplaza al id en la expresión.
     */
    private void emitirArreglo(Contexto uso) {
        if(uso.arreglo == null){
            return;
        }
        String nombre = uso.arreglo.getLexema();
        List<String> indices = new ArrayList<>();
        for(Expresion indice: uso.expresiones){
            indices.add(indice.resultado == null ? indice.texto.toString() : indice.resultado.getLexema());
        }
        Token elemento = nuevoTemporal(Compatibilidad.tipoDeToken(uso.arreglo.getNumeroToken()), uso.arreglo.getLinea());
        emitir("", "ARR", nombre, "", "");
        emitirArgumentos(indices, elemento.getLexema());
        if(uso.ladoIzquierdo){
            destinoCI = elemento.getLexema();
            List<String> textos = new ArrayList<>();
            for(Expresion indice: uso.expresiones){
                textos.add(indice.texto.toString());
            }
            destinoSemantica = nombre + "[" + String.join(",", textos) + "]";
        }else if(insertandoPrefijo && !pilaOperandos.isEmpty() && pilaOperandos.peek().getLexema().equals(nombre)){
            originalesCI.put(elemento, pilaOperandos.pop());
            pilaOperandos.push(elemento);
        }
    }

    /** Llamada a una función o procedimiento del usuario: "CALL nombre", sus argumentos y el resultado TDnombre (o void). */
    private void emitirLlamada(Contexto llamada) {
        if(llamada.arreglo == null){
            return;
        }
        String nombre = llamada.arreglo.getLexema();
        Funcion funcion = buscarFuncion(nombre);
        List<String> argumentos = new ArrayList<>();
        for(Expresion argumento: llamada.expresiones){
            argumentos.add(argumento.resultado == null ? argumento.texto.toString() : argumento.resultado.getLexema());
        }
        boolean procedimiento = funcion != null && funcion.procedimiento;
        emitir("", "CALL", nombre, "", "");
        emitirArgumentos(argumentos, procedimiento ? "void" : "TD" + nombre);
        if(funcion != null && !procedimiento && insertandoPrefijo && !pilaOperandos.isEmpty()
                && pilaOperandos.peek().getLexema().equals(nombre)){
            Token retorno = new Token(Compatibilidad.tokenTemporal(funcion.tipo), "TD" + nombre, llamada.arreglo.getLinea());
            originalesCI.put(retorno, pilaOperandos.pop());
            pilaOperandos.push(retorno);
        }
    }

    /** La condición de un salto: si no es un temporal (un id o una constante) se compara con true. */
    private String operandoCondicion(Token resultado) {
        if(resultado == null){
            return "";
        }
        if(esTemporal(resultado)){
            return resultado.getLexema();
        }
        Token temporal = nuevoTemporal(7, resultado.getLinea());
        emitir("", "==", resultado.getLexema(), "true", temporal.getLexema());
        return temporal.getLexema();
    }

    /** Salto al cerrar la condición de un if, elseif, while (JF) o do-while (JT). */
    private void emitirSaltoCondicion(Contexto condicion) {
        if(condicion.expresiones.isEmpty() || condicion.expresiones.get(0).resultado == null){
            return;
        }
        String operando = operandoCondicion(condicion.expresiones.get(0).resultado);
        switch(condicion.clave){
            case 1010: {
                int falsa = ++etiquetasIf;
                pilaIfCI.push(new int[]{falsa, 0});
                emitir("", "JF", operando, "", "if-E" + falsa);
                break;
            }
            case 1011: {
                if(pilaIfCI.isEmpty()){
                    break;
                }
                int[] ramas = pilaIfCI.peek();
                if(hayMasRamas()){
                    // La etiqueta falsa se numera al terminar el cuerpo del elseif (después de las de los
                    // if que tenga adentro); por ahora el JF queda pendiente.
                    ramas[0] = 0;
                    emitir("", "JF", operando, "", "");
                    if(ultimaFila != null){
                        saltosPendientesIf.put(ramas, ultimaFila);
                    }
                }else{
                    if(ramas[1] == 0){
                        ramas[1] = ++etiquetasIf;
                    }
                    ramas[0] = ramas[1]; // último elseif sin else: si es falso va directo al fin
                    emitir("", "JF", operando, "", "if-E" + ramas[0]);
                }
                break;
            }
            case 1012:
                if(!pilaWhileCI.isEmpty()){
                    int[] ciclo = pilaWhileCI.peek();
                    ciclo[1] = ++etiquetasWhile;
                    emitir("", "JF", operando, "", "Whi-E" + ciclo[1]);
                }
                break;
            case 1013:
                if(!pilaDoCI.isEmpty()){
                    emitir("", "JT", operando, "", "do-E" + pilaDoCI.pop());
                }
                break;
            default: break;
        }
    }

    /** Si la etiqueta falsa del elseif quedó pendiente, le da número ahora y completa su JF. */
    private void numerarFalsaPendiente(int[] ramas) {
        if(ramas[0] != 0){
            return;
        }
        ramas[0] = ++etiquetasIf;
        String[] salto = saltosPendientesIf.remove(ramas);
        if(salto != null){
            salto[4] = "if-E" + ramas[0];
        }
    }

    /** Revisa, sin consumir tokens, si después del cuerpo del elseif actual viene otro elseif o un else. */
    private boolean hayMasRamas() {
        List<Token> tokens = tokensPendientes; // en posicionToken está el ")" de la condición
        int i = posicionToken + 1;
        if(tokens == null || i >= tokens.size()){
            return false;
        }
        int profundidad = 0;
        if(tokens.get(i).getNumeroToken() == -45){
            for(; i < tokens.size(); i++){
                int numero = tokens.get(i).getNumeroToken();
                if(numero == -45){
                    profundidad++;
                }else if(numero == -46 && --profundidad == 0){
                    i++;
                    break;
                }
            }
        }else{
            for(; i < tokens.size(); i++){
                int numero = tokens.get(i).getNumeroToken();
                if(numero == -49 || numero == -47 || numero == -45){
                    profundidad++;
                }else if(numero == -50 || numero == -48 || numero == -46){
                    if(profundidad == 0){
                        break;
                    }
                    profundidad--;
                }else if(profundidad == 0 && (numero == -9 || numero == -104 || numero == -105)){
                    break;
                }
            }
        }
        return i < tokens.size() && (tokens.get(i).getNumeroToken() == -105 || tokens.get(i).getNumeroToken() == -104);
    }

    /** Switch: guarda el valor de la expresión; en cada case compara, y si es falso salta al siguiente case. */
    private void emitirCaseSwitch(Contexto cambio, boolean esExpresion) {
        if(pilaSwitchCI.isEmpty() || cambio.expresiones.isEmpty()){
            return;
        }
        Object[] datos = pilaSwitchCI.peek();
        Expresion ultima = cambio.expresiones.get(cambio.expresiones.size() - 1);
        String valor = ultima.resultado == null ? ultima.texto.toString() : ultima.resultado.getLexema();
        if(esExpresion){
            datos[2] = valor;
            return;
        }
        if((int) datos[1] != 0){
            emitir("Switch-E" + datos[1], "", "", "", "");
        }
        Token comparacion = nuevoTemporal(7, ultima.linea);
        emitir("", "==", (String) datos[2], valor, comparacion.getLexema());
        datos[1] = ++etiquetasSwitch;
        emitir("", "JF", comparacion.getLexema(), "", "Switch-E" + datos[1]);
    }

    /**
     * Encabezado del for de cadenas o arreglos: un índice que va de 0 a len(valor2) y, en cada vuelta,
     * valor1 = valor2[índice].
     */
    private void emitirEncabezadoForEach(Contexto ciclo) {
        if(ciclo.valor1 == null || ciclo.expresiones.isEmpty()){
            return;
        }
        Expresion valor2 = ciclo.expresiones.get(0);
        String coleccion = valor2.resultado == null ? valor2.texto.toString() : valor2.resultado.getLexema();
        int linea = ciclo.valor1.getLinea();
        Token indice = nuevoTemporal(1, linea);
        emitir("", "=", indice.getLexema(), "", "0");
        int condicion = ++etiquetasFor;
        emitir("For-E" + condicion, "", "", "", "");
        Token longitud = nuevoTemporal(1, linea);
        emitir("", "CALL", "len", "", "");
        emitir("", "", coleccion, "", longitud.getLexema());
        Token comparacion = nuevoTemporal(7, linea);
        emitir("", "<", indice.getLexema(), longitud.getLexema(), comparacion.getLexema());
        int salida = ++etiquetasFor;
        emitir("", "JF", comparacion.getLexema(), "", "For-E" + salida);
        int cuerpo = ++etiquetasFor;
        emitir("", "JMP", "", "", "For-E" + cuerpo);
        int incremento = ++etiquetasFor;
        emitir("For-E" + incremento, "", "", "", "");
        emitir("", "inc", indice.getLexema(), "", "1");
        emitir("", "JMP", "", "", "For-E" + condicion);
        emitir("For-E" + cuerpo, "", "", "", "");
        Token elemento = nuevoTemporal(Compatibilidad.tipoDeToken(ciclo.valor1.getNumeroToken()), linea);
        emitir("", "ARR", coleccion, "", "");
        emitir("", "", indice.getLexema(), "", elemento.getLexema());
        emitir("", "=", ciclo.valor1.getLexema(), "", elemento.getLexema());
        pilaForCI.push(new int[]{condicion, salida, cuerpo, incremento});
    }

    /** Si el id está declarado en algún ámbito abierto (sin reportar error). */
    private boolean simboloVisible(String lexema) {
        for(Integer ambito: tablaSimbolos.ambitosDe(lexema)){
            if(pilaAmbitos.contains(ambito)){
                return true;
            }
        }
        return false;
    }

    /** Declara en el ámbito del for una variable de control que no estaba declarada. */
    private void declararVariableFor(Token id) {
        if(tablaSimbolos.insertarVariable(id.getLexema(), tipoDeclarado(id), "Variable", pilaAmbitos.peek(), id.getLinea())){
            arreglosDeclarados.put(pilaAmbitos.peek() + "|" + id.getLexema(), new int[0]);
        }
    }

    /** Llena las hojas Cuadruplo (el código intermedio generado) y Cont-CI (contadores por ámbito). */
    private void llenarCodigoIntermedio() {
        int fila = 0;
        for(String[] cuadruplo: codigoIntermedio){
            Row row = sheetCuadruplos.createRow(++fila);
            for(int c = 0; c < cuadruplo.length; c++){
                Cell celda = celdaCentrada(row, c);
                if(esEnteroSinSigno(cuadruplo[c])){
                    celda.setCellValue(Double.parseDouble(cuadruplo[c])); // las constantes enteras van como número
                }else{
                    celda.setCellValue(cuadruplo[c]);
                }
            }
        }

        String[] columnas = {"Ámbitos", "TBin", "TDec", "TOct", "THex", "TReal", "TExp", "TCadena", "TBoolean",
            "ARR", "CALL", "=", "Op-Rel", "Ope-Log", "Oper-Arit", "Op-Turno", "JF", "JMP",
            "if-E", "For-E", "do-E", "Whi-E", "Switch-E", "DEF", "Main"};
        Row grupos = sheetContCI.createRow(0);
        celdaCentrada(grupos, 1).setCellValue("Temporales");
        celdaCentrada(grupos, 9).setCellValue("Acciones");
        celdaCentrada(grupos, 18).setCellValue("Etiquetas");
        Row encabezado = sheetContCI.createRow(1);
        for(int c = 0; c < columnas.length; c++){
            celdaCentrada(encabezado, c).setCellValue(columnas[c]);
        }
        int[] totales = new int[24];
        fila = 1;
        for(int ambito = 0; ambito <= contadorAmbitos; ambito++){
            int[] cuenta = contadoresCI.getOrDefault(ambito, new int[24]);
            Row row = sheetContCI.createRow(++fila);
            celdaCentrada(row, 0).setCellValue(ambito);
            for(int c = 0; c < 24; c++){
                celdaCentrada(row, c + 1).setCellValue(cuenta[c]);
                totales[c] += cuenta[c];
            }
        }
        Row rowTotales = sheetContCI.createRow(++fila);
        celdaCentrada(rowTotales, 0).setCellValue("Totales");
        for(int c = 0; c < 24; c++){
            celdaCentrada(rowTotales, c + 1).setCellValue(totales[c]);
        }
    }

    private static boolean esEnteroSinSigno(String texto) {
        if(texto.isEmpty()){
            return false;
        }
        for(int i = 0; i < texto.length(); i++){
            if(texto.charAt(i) < '0' || texto.charAt(i) > '9'){
                return false;
            }
        }
        return true;
    }

    private Cell celdaCentrada(Row row, int columna) {
        Cell celda = row.createCell(columna);
        celda.setCellStyle(centrado);
        return celda;
    }

    /** Si el token es un identificador (con prefijo de tipo o sin prefijo). */
    private static boolean esTokenId(int numeroToken) {
        return (numeroToken <= -60 && numeroToken >= -67) || numeroToken == -109;
    }

    /** Nombre del tipo sin la "T" de temporal: Bin, Dec, ... Variant. */
    private static String nombreTipoCorto(int tipo) {
        String[] nombres = {"Bin", "Dec", "Oct", "Hex", "Real", "Exp", "Cadena", "Boolean", "Variant"};
        return nombres[tipo];
    }

    /**
     * Llena las hojas "Semantica 2-Base" (una fila por verificación, ordenadas por línea) y
     * "Semantica 2-Total" (cuántas veces aparece cada clave, aceptadas y errores).
     */
    private void llenarSemantica2() {
        List<ResultadoRegla> ordenados = new ArrayList<>(resultadosReglas);
        ordenados.sort(Comparator.comparingInt(ResultadoRegla::getLinea));
        Map<Integer, int[]> conteo = new HashMap<>();

        int fila = 0;
        for(ResultadoRegla resultado: ordenados){
            Row row = sheetSemantica2Base.createRow(++fila);
            row.createCell(0).setCellValue(resultado.getClave());
            row.createCell(1).setCellValue(resultado.getFuncion());
            row.createCell(2).setCellValue(resultado.getTopePila());
            row.createCell(3).setCellValue(resultado.getLexema());
            row.createCell(4).setCellValue(resultado.getLinea());
            row.createCell(5).setCellValue(resultado.getResultado());
            row.createCell(6).setCellValue(resultado.getAmbito());

            int[] cuenta = conteo.computeIfAbsent(resultado.getClave(), k -> new int[3]);
            cuenta[0]++;
            cuenta[resultado.isAceptada() ? 1 : 2]++;
        }

        fila = 0;
        for(int clave: CLAVES){
            int[] cuenta = conteo.getOrDefault(clave, new int[3]);
            Row row = sheetSemantica2Total.createRow(++fila);
            row.createCell(0).setCellValue(clave);
            row.createCell(1).setCellValue(cuenta[0]);
            row.createCell(2).setCellValue(cuenta[1]);
            row.createCell(3).setCellValue(cuenta[2]);
        }
    }

    /**
     * Consulta la matriz de compatibilidad con (izquierdo, derecho), registra el
     * cuádruplo "operador, izquierdo, derecho, temporal" y regresa el temporal.
     * Si los tipos son incompatibles se reporta el error y el temporal es Variant.
     */
    private Token generarTemporal(Token operador, Token izquierdo, Token derecho) {
        int tabla = Compatibilidad.tablaDeOperador(operador.getNumeroToken());
        int tipo = Compatibilidad.VARIANT;

        if(operador.getNumeroToken() == -72 && Compatibilidad.tipoDeToken(izquierdo.getNumeroToken()) == 7
                && Compatibilidad.tipoDeToken(derecho.getNumeroToken()) == 7){
            tipo = 7; // # entre booleanos da booleano, igual que & y |
        }else if(tabla >= 0){
            int valor = compatibilidad.consultar(tabla,
                    Compatibilidad.tipoDeToken(izquierdo.getNumeroToken()),
                    Compatibilidad.tipoDeToken(derecho.getNumeroToken()));
            if(valor > 500){
                listaErrores.add(new Error(valor, operador.getLinea(), operador.getLexema(), TipoError.SEMANTICA));
            }else{
                tipo = Compatibilidad.tipoDeResultado(valor);
            }
        }

        Token temporal = nuevoTemporal(tipo, operador.getLinea());
        contarTemporal(operador.getLinea(), tipo);
        emitir("", operador.getLexema(), izquierdo.getLexema(), derecho.getLexema(), temporal.getLexema());
        return temporal;
    }
}
