/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.compilador;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Stack;
import javax.swing.JOptionPane;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

/**
 *
 * @author selvet
 */
public class Sintaxis {
    
    private ConexionDB conexionDB;
    private boolean enArreglo = false;
    private int numeroDimensiones = 0, numeroDeParametros = 0;
    private String tamañoArreglo;
    private String ultimaVar, ultimaConst, ultimaFunc, ultimoPar;
    private String registroDeVar;
    private int enIndice = 0;
    private HashMap<Integer, List<Integer>> producciones;
    private HashMap<Integer, String> valorNoTerminales;
    private HashMap<Integer, String> valorTokens;
    private HashMap<Integer, Integer> valorColumna;
    private BufferedReader reader = null;
    //private BufferedWriter areasWriter = null;

    private String line = "";
    private boolean declaracion = true, ejecucion = false;
    static private int numFilas = 41;
    static private int numColumnas = 86;
    static private String[][] matriz = new String[numFilas][numColumnas];
    private Stack<Integer> pilaSintactica, pilaAmbitos;
    private int contadorAmbitos;
    private LinkedList<Integer> listaNoTokens;
    private LinkedList<Error> listaErrores;
    private List<Integer> ambitos, totales;
    private int erroresAmbitosCont;
    
    private boolean insertandoPrefijo = false;
    private Stack<Token> pilaPrefijo, pilaOperadores;
    private Stack<Token> pilaOperandos;
    private Compatibilidad compatibilidad;
    private int[] contadoresTemporales = new int[9];
    private List<String> cuadruplos = new LinkedList<>();
    Token tokenAsignado, tokenIgual;
    
    private HashMap<Integer, Integer> erroresAmbitos;
    
    
    private Workbook wb;
    private Sheet sheetSintaxis;
    private Sheet sheetErrores;
    private Sheet sheetAmbito;
    private Sheet sheetSimbolos;
    private Sheet sheetSemantica;
    private Sheet sheetSemantica2Base, sheetSemantica2Total, sheetSemantica3, sheetContCI, sheetCuadruplos;
    
    // ===== Código intermedio (cuádruplos) =====
    // Cada fila: etiqueta, acción, valor 1, valor 2, resultado. Se deja de generar en cuanto hay un error.
    private List<String[]> codigoIntermedio = new ArrayList<>();
    private boolean hayErroresPrevios = false;
    // Contadores de la hoja Cont-CI por ámbito: 8 tipos de temporal, 9 acciones, 5 etiquetas, DEF y main.
    private Map<Integer, int[]> contadoresCI = new TreeMap<>();
    private int etiquetasIf, etiquetasFor, etiquetasDo, etiquetasWhile, etiquetasSwitch;
    private Stack<int[]> pilaIfCI = new Stack<>();      // {etiqueta falsa, etiqueta de fin (0 = aún no)}
    private Stack<int[]> pilaWhileCI = new Stack<>();   // {etiqueta de inicio, etiqueta de salida}
    private Stack<Integer> pilaDoCI = new Stack<>();    // etiqueta de inicio
    private Stack<int[]> pilaForCI = new Stack<>();     // {condición, salida, cuerpo, incremento}
    private Stack<Object[]> pilaSwitchCI = new Stack<>(); // {etiqueta de fin, siguiente case, valor del switch}
    // Temporal del elemento de arreglo que recibe la asignación (#Dv[0] = ...).
    private String destinoCI;
    private LinkedList<Token> tokensPendientes;
    private static final Set<String> ACCIONES_RELACIONALES = Set.of("<", ">", "<=", ">=", "==", "!=");
    private static final Set<String> ACCIONES_LOGICAS = Set.of("&&", "||", "!", "&", "|", "#", "~");
    private static final Set<String> ACCIONES_ARITMETICAS = Set.of("+", "-", "*", "/", "%", "^", "inc", "dec");
    private static final Set<String> ACCIONES_TURNO = Set.of("<<", ">>", ">>>");
    // Contadores de la hoja "Semántica 3": por función ("pow") y por parámetro ("pow_p1"): {veces, aceptados, errores}.
    private Map<String, int[]> contadoresFunciones = new HashMap<>();
    private Map<Integer, int[]> temporalesPorLinea = new TreeMap<>();
    private Map<Integer, List<String>> asignacionesPorLinea = new TreeMap<>();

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
    private static final String DESC_1080 = "FOR INICIALIZACION: el identificador y la expresión deben ser enteros (#D)";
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
    
    private List<ResultadoRegla> resultadosReglas = new LinkedList<>();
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
        List<Token> tokens = new LinkedList<>();
        StringBuilder texto = new StringBuilder();
        Token resultado;
        boolean aislada;
        // Estado de la expresión de afuera, que se restaura al cerrar esta.
        Stack<Token> operandosPrevios, operadoresPrevios;
        boolean prefijoPrevio;
    }

    /** Condición (clave 1010-1013) o uso de un arreglo (id declarado y sus índices). */
    private static class Contexto {
        static final int CONDICION = 0, ARREGLO = 1, UNARIO = 2, SWITCH = 3, FOR = 4, RETURN = 5, LLAMADA = 6, FUNCION_PREDEFINIDA = 7;
        static final int FASE_INICIALIZACION = 0, FASE_COMPARACION = 1, FASE_INCREMENTO = 2;
        boolean ladoIzquierdo;
        int tipo = CONDICION;
        String operador;
        int fase;
        Token valor1;
        int linea;
        boolean inicializacionVerificada;
        int clave;
        Token arreglo;
        boolean declarado;
        Expresion actual;
        List<Expresion> expresiones = new LinkedList<>();
    }

    
    private int contPROGRAMA = 0, contLISTADEPARAMETROS = 0, contEXP_PAS = 0, contDECLARACIONCONSTANTES = 0, contOR = 0, contAND = 0, contFACTOR = 0, contCONSTSINSIGNO = 0, contCONSTNUMERICA = 0,
                contELEVACION = 0, contTERMINOPASCAL = 0, contSIMPLEPASCAL = 0, contSTATU = 0, contARR = 0, contFUNCION = 0, contASIG = 0;
    
    
    
    
    public Sintaxis(Workbook wb, Sheet sheetErrores){
        int i = 0;
        this.wb = wb;
        this.sheetErrores = sheetErrores;

        try {
            reader = new BufferedReader(new FileReader("resources/Matriz Sintaxis.csv"));
            while((line = reader.readLine()) != null){
            	matriz[i] = line.split(",");
            	i++;
            }
            


        	
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
        try {
            reader.close();
	} catch (IOException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		}
        }
        
        erroresAmbitos = new HashMap<>();
        erroresAmbitosCont = 0;
        listaErrores = new LinkedList<>();
        totales = new LinkedList<>();
        
        valorTokens = new HashMap<>();
        
        conexionDB = new ConexionDB();
        conexionDB.conectar();
        
        if(conexionDB.borrarTodo()){
            System.out.println("Se han borrado todos los símbolos previos.");
        }
        
        //DEBUGGING
        
        valorTokens.put(-1, "++");
        valorTokens.put(-2, "--");
        valorTokens.put(-3, "~");
        valorTokens.put(-4, "|");
        valorTokens.put(-5, "&");
        valorTokens.put(-6, "^");
        valorTokens.put(-7, ",");
        valorTokens.put(-9, ";");
        valorTokens.put(-10, ":");
        valorTokens.put(-11, "+");
        valorTokens.put(-12, "-");
        valorTokens.put(-13, "*");
        valorTokens.put(-14, "/");
        valorTokens.put(-15, "%");
        valorTokens.put(-17, "<<");
        valorTokens.put(-18, ">>");
        valorTokens.put(-19, ">>>");
        valorTokens.put(-20, "<");
        valorTokens.put(-21, ">");
        valorTokens.put(-22, "<=");
        valorTokens.put(-23, ">=");
        valorTokens.put(-24, "==");
        valorTokens.put(-25, "!=");
        valorTokens.put(-29, "!");
        valorTokens.put(-30, "&&");
        valorTokens.put(-31, "||");
        valorTokens.put(-32, "?");
        valorTokens.put(-33, "=");
        valorTokens.put(-34, "+=");
        valorTokens.put(-35, "-=");
        valorTokens.put(-36, "*=");
        valorTokens.put(-37, "/=");
        valorTokens.put(-45, "{");
        valorTokens.put(-46, "}");
        valorTokens.put(-47, "[");
        valorTokens.put(-48, "]");
        valorTokens.put(-49, "(");
        valorTokens.put(-50, ")");
        valorTokens.put(-53, "Const cadena");
        valorTokens.put(-54, "Binario");
        valorTokens.put(-55, "Const Decimal");
        valorTokens.put(-56, "Const Octal");
        valorTokens.put(-57, "Const Hexadecimal");
        valorTokens.put(-58, "Const Real");
        valorTokens.put(-59, "Const Exponencial");
        valorTokens.put(-60, "id");
        valorTokens.put(-61, "Id Binario");
        valorTokens.put(-62, "Id Decimal");
        valorTokens.put(-63, "Id Octal");
        valorTokens.put(-64, "Id Hexadecimal");
        valorTokens.put(-65, "Id Real");
        valorTokens.put(-66, "Id Exponencial");
        valorTokens.put(-67, "Id Booleano");
        valorTokens.put(-68, "Palabra Reservada");
        valorTokens.put(-69, "true");
        valorTokens.put(-70, "false");
        valorTokens.put(-71, "null");
        valorTokens.put(-72, "#");
        valorTokens.put(-73, "reg");
        valorTokens.put(-74, "var");
        valorTokens.put(-75, "def");
        valorTokens.put(-77, "main");
        valorTokens.put(-78, "CLEAR");
        valorTokens.put(-79, "SQRT");
        valorTokens.put(-80, "POW");
        valorTokens.put(-81, "SQRTV");
        valorTokens.put(-82, "STRLEN");
        valorTokens.put(-83, "concat");
        valorTokens.put(-84, "copy");
        valorTokens.put(-85, "val");
        valorTokens.put(-86, "str");
        valorTokens.put(-87, "sin");
        valorTokens.put(-88, "cos");
        valorTokens.put(-89, "tan");
        valorTokens.put(-90, "chr");
        valorTokens.put(-91, "pred");
        valorTokens.put(-92, "succ");
        valorTokens.put(-93, "inc");
        valorTokens.put(-94, "dec");
        valorTokens.put(-95, "sqr");
        valorTokens.put(-96, "Console.read");
        valorTokens.put(-97, "Console.log");
        valorTokens.put(-98, "if");
        valorTokens.put(-99, "while");
        valorTokens.put(-100, "do");
        valorTokens.put(-101, "return");
        valorTokens.put(-102, "for");
        valorTokens.put(-103, "switch");
        valorTokens.put(-104, "else");
        valorTokens.put(-105, "elseif");
        valorTokens.put(-106, "break");
        valorTokens.put(-107, "default");
        valorTokens.put(-108, "case");
        valorTokens.put(-109, "registro");
        
        
        valorTokens.put(-110, "Temporal Binario");
        valorTokens.put(-111, "Temporal Decimal");
        valorTokens.put(-112, "Temporal Octal");
        valorTokens.put(-113, "Temporal Hexadecimal");
        valorTokens.put(-114, "Temporal Real");
        valorTokens.put(-115, "Temporal Exponencial");
        valorTokens.put(-116, "Temporal Cadena");
        valorTokens.put(-117, "Temporal Booleano");
        valorTokens.put(-118, "Temporal Variant");
        valorTokens.put(-999, "$");
        
        valorNoTerminales = new HashMap<>();
        
        
        //DEBUGGING
        valorNoTerminales.put(1, "PROGRAMA");
        valorNoTerminales.put(2, "LISTA DE PARAMETROS");
        valorNoTerminales.put(3, "EXP PAS");
        valorNoTerminales.put(4, "DECLARACIÓN CONSTANTES");
        valorNoTerminales.put(5, "OR");
        valorNoTerminales.put(6, "AND");
        valorNoTerminales.put(7, "FACTOR");
        valorNoTerminales.put(8, "CONST S/SIGNO");
        valorNoTerminales.put(9, "CONST NUMERICA");
        valorNoTerminales.put(10, "ELEVACION");
        valorNoTerminales.put(11, "TERMINO PASCAL");
        valorNoTerminales.put(12, "SIMPLE EXP PASCAL");
        valorNoTerminales.put(13, "STATU");
        valorNoTerminales.put(14, "ARR");
        valorNoTerminales.put(15, "FUNCION");
        valorNoTerminales.put(16, "ASIG");
        valorNoTerminales.put(17, "A");
        valorNoTerminales.put(18, "B");
        valorNoTerminales.put(19, "C");
        valorNoTerminales.put(20, "D");
        valorNoTerminales.put(21, "E");
        valorNoTerminales.put(22, "F");
        valorNoTerminales.put(23, "G");
        valorNoTerminales.put(24, "H");
        valorNoTerminales.put(25, "I");
        valorNoTerminales.put(26, "K");
        valorNoTerminales.put(27, "L");
        valorNoTerminales.put(28, "N");
        valorNoTerminales.put(29, "O");
        valorNoTerminales.put(30, "P");
        valorNoTerminales.put(31, "Q");
        valorNoTerminales.put(32, "R");
        valorNoTerminales.put(33, "U");
        valorNoTerminales.put(34, "V");
        valorNoTerminales.put(35, "W");
        valorNoTerminales.put(36, "Y");
        valorNoTerminales.put(37, "Z");
        valorNoTerminales.put(38, "A2");
        valorNoTerminales.put(39, "B2");
        valorNoTerminales.put(800, "@"); //CERRAR ZONA DECLARACIÓN
        valorNoTerminales.put(801, "@"); //ABRIR ZONA DECLARACIÓN
        valorNoTerminales.put(802, "@"); //ABRIR ÁMBITO
        valorNoTerminales.put(803, "@"); //CERRAR ÁMBITO
        
        
        valorNoTerminales.put(804, "@"); //FINAL DE DECLARACIÓN VAR
        
        valorNoTerminales.put(805, "@"); //SALIDA DE ARREGLO
        valorNoTerminales.put(806, "@"); //CONTADOR DE DIMENSIONES
        
        valorNoTerminales.put(807, "@"); //DECLARACIÓN DE CONSTANTES
        
        valorNoTerminales.put(808, "@"); //DECLARACIÓN DE FUNCIÓN
        
        valorNoTerminales.put(809, "@"); //AÑADIR PARÁMETRO DE FUNCIÓN
        
        valorNoTerminales.put(810, "@"); //FINAL DE FUNCIÓN
        
        valorNoTerminales.put(811, "@"); //VERIFICACIÓN DE VARIABLE
        
        valorNoTerminales.put(812, "@"); //INICIAR PREFIJO A POSTFIJO
        
        valorNoTerminales.put(813, "@"); //TERMINAR PREFIJO A POSTFIJO
        
        valorNoTerminales.put(814, "@"); //INSERTAR OPERANDO
        
        valorNoTerminales.put(815, "@"); //INSERTAR OPERADOR
        
        valorNoTerminales.put(816, "@"); //INSERTAR OPERADOR
        
        valorNoTerminales.put(817, "@"); //INSERTAR OPERADOR

        valorNoTerminales.put(818, "@"); //INSERTAR ID DE REGISTRO

        valorNoTerminales.put(819, "@"); //VERIFICAR TIPO REGISTRO DE UNA VARIABLE

        valorNoTerminales.put(820, "@"); //ABRIR ÍNDICE DE ARREGLO

        valorNoTerminales.put(821, "@"); //CERRAR ÍNDICE DE ARREGLO
        
        
        //AÑADIR A LA PILA
        producciones = new HashMap<>();
        
        producciones.put(1, Arrays.asList(17, -77, -49, -50, -45, 800, 13, 18, 801, -46));
        producciones.put(2, Arrays.asList());
        producciones.put(3, Arrays.asList(-73, 818, -60, 802, -45, 809, -60, 19, 810, -46, 803, 17));
        producciones.put(4, Arrays.asList());
        producciones.put(5, Arrays.asList(-7, 809, -60, 19));
        producciones.put(6, Arrays.asList(-74, 20, 804, -60, 22, 23, 813, -9, 17));
        producciones.put(7, Arrays.asList());
        producciones.put(8, Arrays.asList(-73, 819, -60));
        producciones.put(9, Arrays.asList());
        producciones.put(10, Arrays.asList(-7, 806, -55, 21));
        producciones.put(11, Arrays.asList());
        producciones.put(12, Arrays.asList(-47, 806, -55, 21, 805, -48));
        producciones.put(13, Arrays.asList());
        producciones.put(14, Arrays.asList(-7, 20, 804, -60, 22, 23));
        producciones.put(15, Arrays.asList(-75, 808, -60, 802, 2, 1, 803, 848, 813, -9, 17));
        producciones.put(16, Arrays.asList(807, -60, -33, 814, 4, 24, 813, -9, 17));
        producciones.put(17, Arrays.asList());
        producciones.put(18, Arrays.asList(-7, 807, -60, -33, 814, 4, 24));
        producciones.put(19, Arrays.asList());
        producciones.put(20, Arrays.asList(813, -9, 13, 18));
        producciones.put(21, Arrays.asList(-49, 809, -60, 19, 810, -50));
        producciones.put(22, Arrays.asList(12, 25));
        producciones.put(23, Arrays.asList());
        producciones.put(24, Arrays.asList(815, -20, 12, 816, 25));
        producciones.put(25, Arrays.asList(815, -23, 12, 816, 25));
        producciones.put(26, Arrays.asList(815, -22, 12, 816, 25));
        producciones.put(27, Arrays.asList(815, -25, 12, 816, 25));
        producciones.put(28, Arrays.asList(815, -24, 12, 816, 25));
        producciones.put(29, Arrays.asList(815, -21, 12, 816, 25));
        producciones.put(30, Arrays.asList(8));
        producciones.put(31, Arrays.asList(-11, 864, 8));
        producciones.put(32, Arrays.asList(-12, 865, 8));
        producciones.put(33, Arrays.asList(6, 26));
        producciones.put(34, Arrays.asList());
        producciones.put(35, Arrays.asList(815, -31, 6, 816, 26));
        producciones.put(36, Arrays.asList(815, -4, 6, 816, 26));
        producciones.put(37, Arrays.asList(3, 27));
        producciones.put(38, Arrays.asList());
        producciones.put(39, Arrays.asList(815, -30, 3, 816, 27));
        producciones.put(40, Arrays.asList(815, -5, 3, 816, 27));
        producciones.put(41, Arrays.asList(814, 4));
        producciones.put(42, Arrays.asList(811, -60, 28));
        producciones.put(43, Arrays.asList(-49, 849, 29, 850, -50));
        producciones.put(44, Arrays.asList(851, 5, 852, 41));
        producciones.put(45, Arrays.asList());
        producciones.put(46, Arrays.asList(-7, 5, 30));
        producciones.put(47, Arrays.asList());
        producciones.put(48, Arrays.asList(16, 5, 32, 813));
        producciones.put(49, Arrays.asList());
        producciones.put(50, Arrays.asList(14, 31));
        producciones.put(51, Arrays.asList());
        producciones.put(52, Arrays.asList(16, 5, 32, 813));
        producciones.put(53, Arrays.asList());
        producciones.put(54, Arrays.asList(-32, 5, -10, 5));
        producciones.put(55, Arrays.asList(829, -1, 811, -60, 830, 28));
        producciones.put(56, Arrays.asList(829, -2, 811, -60, 830, 28));
        producciones.put(57, Arrays.asList(-49, 5, -50));
        producciones.put(58, Arrays.asList(-29, -49, 831, 5, 833, -50));
        producciones.put(59, Arrays.asList(-3, -49, 832, 5, 833, -50));
        producciones.put(60, Arrays.asList(15));
        producciones.put(61, Arrays.asList(-58));
        producciones.put(62, Arrays.asList(-53));
        producciones.put(63, Arrays.asList(9));
        producciones.put(64, Arrays.asList(-69));
        producciones.put(65, Arrays.asList(-70));
        producciones.put(66, Arrays.asList(-59));
        producciones.put(67, Arrays.asList(-71));
        producciones.put(68, Arrays.asList(-54));
        producciones.put(69, Arrays.asList(-55));
        producciones.put(70, Arrays.asList(-56));
        producciones.put(71, Arrays.asList(-57));
        producciones.put(72, Arrays.asList(7, 33));
        producciones.put(73, Arrays.asList());
        producciones.put(74, Arrays.asList(815, -6, 7, 33, 816)); // ^ asocia a la derecha: a ^ b ^ c = a ^ (b ^ c)
        producciones.put(75, Arrays.asList(10, 34));
        producciones.put(76, Arrays.asList());
        producciones.put(77, Arrays.asList(815, -13, 10, 816, 34));
        producciones.put(78, Arrays.asList(815, -14, 10, 816, 34));
        producciones.put(79, Arrays.asList(815, -72, 10, 816, 34));
        producciones.put(80, Arrays.asList(815, -15, 10, 816, 34));
        producciones.put(81, Arrays.asList(11, 35));
        producciones.put(82, Arrays.asList());
        producciones.put(83, Arrays.asList(815, -12, 11, 816, 35));
        producciones.put(84, Arrays.asList(815, -11, 11, 816, 35));
        producciones.put(85, Arrays.asList(815, -17, 11, 816, 35));
        producciones.put(86, Arrays.asList(815, -18, 11, 816, 35));
        producciones.put(87, Arrays.asList(815, -19, 11, 816, 35));
        producciones.put(88, Arrays.asList());
        producciones.put(89, Arrays.asList(-96, -49, 5, 30, -50));
        producciones.put(90, Arrays.asList(-97, -49, 5, -50));
        producciones.put(91, Arrays.asList(-98, -49, 824, 5, 828, -50, 13, 857, 36));
        producciones.put(92, Arrays.asList());
        producciones.put(93, Arrays.asList(-105, -49, 825, 5, 828, -50, 13, 857, 36));
        producciones.put(94, Arrays.asList(-104, 13, 858));
        producciones.put(95, Arrays.asList(5));
        producciones.put(96, Arrays.asList(-45, 13, 18, -46));
        producciones.put(97, Arrays.asList(-99, -49, 826, 5, 828, -50, 13, 859));
        producciones.put(98, Arrays.asList(-100, 860, 13, -99, -49, 827, 5, 828, -50));
        producciones.put(99, Arrays.asList(-101, 846, 5, 847));
        producciones.put(100, Arrays.asList(-102, -49, 802, 839, 5, 30, 37, -50, 13, 861, 803));
        producciones.put(101, Arrays.asList(-10, 840, 5, 841));
        producciones.put(102, Arrays.asList(813, -9, 842, 13, 843, 813, -9, 844, 5, 813, 845, 30));
        producciones.put(103, Arrays.asList(-103, -49, 834, 5, 835, -50, -45, -108, 836, 5, 837, -10, 13, 38, 838, -46));
        producciones.put(104, Arrays.asList(813, -9, 13, 38));
        producciones.put(105, Arrays.asList(-106, 862, 39));
        producciones.put(106, Arrays.asList());
        producciones.put(107, Arrays.asList(-107, -10, 13, 18));
        producciones.put(108, Arrays.asList(-108, 836, 5, 837, -10, 13, 38));
        producciones.put(109, Arrays.asList(820, -47, 822, 5, 823, 40, -48, 821));
        producciones.put(110, Arrays.asList(853, -78, 856));
        producciones.put(111, Arrays.asList(853, -79, -49, 854, 5, 855, -50, 856));
        producciones.put(112, Arrays.asList(853, -80, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856));
        producciones.put(113, Arrays.asList(853, -81, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856));
        producciones.put(114, Arrays.asList(853, -82, -49, 854, 5, 855, -50, 856));
        producciones.put(115, Arrays.asList(853, -83, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856));
        producciones.put(116, Arrays.asList(853, -84, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856));
        producciones.put(117, Arrays.asList(853, -85, -49, 854, 5, 855, -7, 854, 5, 855, -7, 854, 5, 855, -50, 856));
        producciones.put(118, Arrays.asList(853, -86, -49, 854, 5, 855, -7, 854, 5, 855, -50, 856));
        producciones.put(119, Arrays.asList(853, -87, -49, 854, 5, 855, -50, 856));
        producciones.put(120, Arrays.asList(853, -88, -49, 854, 5, 855, -50, 856));
        producciones.put(121, Arrays.asList(853, -89, -49, 854, 5, 855, -50, 856));
        producciones.put(122, Arrays.asList(853, -90, -49, 854, 5, 855, -50, 856));
        producciones.put(123, Arrays.asList(853, -91, -49, 854, 5, 855, -50, 856));
        producciones.put(124, Arrays.asList(853, -92, -49, 854, 5, 855, -50, 856));
        producciones.put(125, Arrays.asList(853, -93, -49, 854, 5, 855, -50, 856));
        producciones.put(126, Arrays.asList(853, -94, -49, 854, 5, 855, -50, 856));
        producciones.put(127, Arrays.asList(853, -95, -49, 854, 5, 855, -50, 856));
        producciones.put(128, Arrays.asList(817, -33, 812));
        producciones.put(129, Arrays.asList(817, -34, 812));
        producciones.put(130, Arrays.asList(817, -35, 812));
        producciones.put(131, Arrays.asList(817, -37, 812));
        producciones.put(132, Arrays.asList(817, -36, 812));
        producciones.put(133, Arrays.asList(-7, 822, 5, 823, 40));
        producciones.put(134, Arrays.asList());
        producciones.put(135, Arrays.asList(-7, 851, 5, 852, 41));
        producciones.put(136, Arrays.asList());
        
        /*System.out.println("PRODUCCIONES");
        
        for(int j = 1; j <= 132; j++){
            List<Integer> prod = producciones.get(j);
            
            if(!prod.isEmpty()){
                System.out.print(j + " -> [");
            for(int valor: prod){
                if(valor < 0){
                    System.out.print(" " + valorTokens.get(valor) + " ");
                }else{
                    System.out.print(" " + valorNoTerminales.get(valor) + " ");
                }
            }
            System.out.println("]");
            }else{
                System.out.println(j + " -> ε");
            }
        }*/
        
        
        
        valorColumna = new HashMap<>();
        
        valorColumna.put(-73, 1);
        valorColumna.put(-74, 2);
        valorColumna.put(-75, 3);
        valorColumna.put(-60, 4);
        valorColumna.put(-61, 4);
        valorColumna.put(-62, 4);
        valorColumna.put(-63, 4);
        valorColumna.put(-64, 4);
        valorColumna.put(-65, 4);
        valorColumna.put(-66, 4);
        valorColumna.put(-67, 4);
        valorColumna.put(-109, 4);
        valorColumna.put(-77, 5);
        valorColumna.put(-49, 6);
        valorColumna.put(-50, 7);
        valorColumna.put(-11, 8);
        valorColumna.put(-12, 9);
        valorColumna.put(-58, 10);
        valorColumna.put(-53, 11);
        valorColumna.put(-69, 12);
        valorColumna.put(-70, 13);
        valorColumna.put(-59, 14);
        valorColumna.put(-71, 15);
        valorColumna.put(-54, 16);
        valorColumna.put(-55, 17);
        valorColumna.put(-56,18);
        valorColumna.put(-57,19);
        valorColumna.put(-1,20);
        valorColumna.put(-2,21);
        valorColumna.put(-29,22);
        valorColumna.put(-3,23);
        valorColumna.put(-78,24);
        valorColumna.put(-79,25);
        valorColumna.put(-80,26);
        valorColumna.put(-81,27);
        valorColumna.put(-82,28);
        valorColumna.put(-83,29);
        valorColumna.put(-84,30);
        valorColumna.put(-85,31);
        valorColumna.put(-86,32);
        valorColumna.put(-87,33);
        valorColumna.put(-88,34);
        valorColumna.put(-89,35);
        valorColumna.put(-90,36);
        valorColumna.put(-91,37);
        valorColumna.put(-92,38);
        valorColumna.put(-93,39);
        valorColumna.put(-94,40);
        valorColumna.put(-95,41);
        valorColumna.put(-96,42);
        valorColumna.put(-97,43);
        valorColumna.put(-98,44);
        valorColumna.put(-45,45);
        valorColumna.put(-46,46);
        valorColumna.put(-99,47);
        valorColumna.put(-100,48);
        valorColumna.put(-101,49);
        valorColumna.put(-102,50);
        valorColumna.put(-103,51);
        valorColumna.put(-104,52);
        valorColumna.put(-105,53);
        valorColumna.put(-106,54);
        valorColumna.put(-10,55);
        valorColumna.put(-9,56);
        valorColumna.put(-47,57);
        valorColumna.put(-48,58);
        valorColumna.put(-33,59);
        valorColumna.put(-34,60);
        valorColumna.put(-35,61);
        valorColumna.put(-37,62);
        valorColumna.put(-36,63);
        valorColumna.put(-7,64);
        valorColumna.put(-20,65);
        valorColumna.put(-23,66);
        valorColumna.put(-22,67);
        valorColumna.put(-25,68);
        valorColumna.put(-24,69);
        valorColumna.put(-21,70);
        valorColumna.put(-30,71);
        valorColumna.put(-5,72);
        valorColumna.put(-31,73);
        valorColumna.put(-4,74);
        valorColumna.put(-32,75);
        valorColumna.put(-6,76);
        valorColumna.put(-13,77);
        valorColumna.put(-14,78);
        valorColumna.put(-72,79);
        valorColumna.put(-15,80);
        valorColumna.put(-17,81);
        valorColumna.put(-18,82);
        valorColumna.put(-19,83);
        valorColumna.put(-107,84);
        valorColumna.put(-108,85);
        valorColumna.put(-999,86);
        
        pilaSintactica = new Stack<>();
        pilaAmbitos = new Stack<>();
        pilaPrefijo = new Stack<>();
        pilaOperandos = new Stack<>();
        compatibilidad = new Compatibilidad();
        pilaOperadores = new Stack<>();
        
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
        
        Row row3 = sheetAmbito.createRow(0);
        row3.createCell(0).setCellValue("Ámbito");
	row3.createCell(1).setCellValue("Bin");
	row3.createCell(2).setCellValue("Dec");
        row3.createCell(3).setCellValue("Oct");
        row3.createCell(4).setCellValue("Hex");
        row3.createCell(5).setCellValue("Real");
        row3.createCell(6).setCellValue("Exp");
        row3.createCell(7).setCellValue("Cadena");
        row3.createCell(8).setCellValue("Boolean");
        row3.createCell(9).setCellValue("Errores");
        row3.createCell(10).setCellValue("Total");
        
        
        
        
        
        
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
            rowSemantica.createCell(c).setCellValue(encabezadoSemantica[c]);
        }
        sheetSemantica.setColumnWidth(10, 40 * 256);
        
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
        
        //SHEETS DE CÓDIGO INTERMEDIO
        sheetContCI = wb.createSheet("Cont-CI");
        sheetCuadruplos = wb.createSheet("Cuadruplo");
        String[] encabezadoCuadruplos = {"Etiqueta", "Acción", "Val1", "Val2", "Result"};
        Row rowCuadruplos = sheetCuadruplos.createRow(0);
        for(int c = 0; c < encabezadoCuadruplos.length; c++){
            rowCuadruplos.createCell(c).setCellValue(encabezadoCuadruplos[c]);
        }
        
    }
    
    public LinkedList<Error> analizarSintaxis(LinkedList<Token> listaTokens) throws IOException{
        int contPROGRAMA = 0, contLISTADEPARAMETROS = 0, contEXP_PAS = 0, contDECLARACIONCONSTANTES = 0, contOR = 0, contAND = 0, contFACTOR = 0, contCONSTSINSIGNO = 0, contCONSTNUMERICA = 0,
                contELEVACION = 0, contTERMINOPASCAL = 0, contSIMPLEPASCAL = 0, contSTATU = 0, contARR = 0, contFUNCION = 0, contASIG = 0;
        
        
        
        
        listaTokens.add(new Token(-999, "$", 0));
        tokensPendientes = listaTokens;
        pilaSintactica.clear();
        pilaSintactica.push(-999);
        pilaSintactica.push(1);
        List<Integer> prod;
        
        //System.out.println(listaTokens);
        
        //areasWriter.write("Línea " + 1 + " ---> Área Declaración = TRUE");
        //areasWriter.newLine();

        
        
        while(!pilaSintactica.isEmpty()){
            int topePila = pilaSintactica.peek();
            //System.out.print("La pila es actualmente: [");
            for(int valor: pilaSintactica){
                if(valor < 0){
                    //System.out.print("  " + valorTokens.get(valor) + "  ");
                }else{
                    //System.out.print("  " + valorNoTerminales.get(valor) + "  ");
                }
            }
            //System.out.println("]");
            int estadoActual;
            
            
            Token tokenActual = listaTokens.get(0);
            int noTokenActual = tokenActual.getNumeroToken();
            
            //System.out.println("Lexema actual: " + tokenActual.getLexema());
            //System.out.println("Linea: " + tokenActual.getLinea());
            //System.out.println("El token Actual es: " + valorTokens.get(noTokenActual));
            
            if(topePila == 800){
                emitir("", "Metodo", nombreMetodo(), "", "");
                //System.out.println("Area de ejecución abierta en la línea " + tokenActual.getLinea());
                //areasWriter.write("Línea " + (tokenActual.getLinea()-1) + " ---> Área Declaración = FALSE");
                //areasWriter.newLine();
                //areasWriter.write("Línea " + (tokenActual.getLinea()-1) + " ---> Área Ejecución = TRUE");
                //areasWriter.newLine();
                pilaSintactica.pop();
            }else if(topePila == 801){
                emitir("", "FinMetodo", nombreMetodo(), "", "");
                //System.out.println("Area de ejecución cerrada en la línea " + tokenActual.getLinea());
                //areasWriter.write("Línea " + tokenActual.getLinea() + " ---> Área Ejecución = FALSE");
                //areasWriter.newLine();
                //areasWriter.write("Línea " + tokenActual.getLinea() + " ---> Área Declaración = TRUE");
                //areasWriter.newLine();
                pilaSintactica.pop();
            }else if(topePila == 802){
                
                pilaAmbitos.add(++contadorAmbitos);
                erroresAmbitos.put(contadorAmbitos, 0);

                //System.out.println("SE HA ABIERTO EL ÁMBITO " + contadorAmbitos);
                //System.out.println("PILA DE ÁMBITOS = " + pilaAmbitos);
                pilaSintactica.pop();
            }else if(topePila == 803){
                //System.out.println("SE HA CERRADO EL ÁMBITO " + contadorAmbitos);

                pilaAmbitos.pop();
                //System.out.println("PILA DE ÁMBITOS = " + pilaAmbitos);
                pilaSintactica.pop();
            }else if (topePila == 804){ //INSERTAR VARIABLE EN TABLA
                pilaSintactica.pop();
                String tipo = "?";
                switch(tokenActual.getNumeroToken()){
                    case -60: tipo = "Cadena"; break;
                    case -61: tipo = "Binario"; break;
                    case -62: tipo = "Entero"; break;
                    case -63: tipo = "Octal"; break;
                    case -64: tipo = "Hexadecimal"; break;
                    case -65: tipo = "Real"; break;
                    case -66: tipo = "Exponencial"; break;
                    case -67: tipo = "Booleano"; break;
                    default: break;
                }
                if(registroDeVar != null){
                    tipo = "Registro";
                }
                boolean insertada = false;
                ambitos = conexionDB.buscarPorId(tokenActual.getLexema());
                if(ambitos.isEmpty()){
                    if(conexionDB.insertarVariable(tokenActual.getLexema(), tipo, "Variable", pilaAmbitos.peek(), tokenActual.getLinea())){
                        //System.out.println("Se ha insertado correctamente la variable.");
                        ultimaVar = tokenActual.getLexema();
                        insertada = true;
                    }else{
                        //System.out.println("No se ha insertado nada.");
                    }
                }else{
                    boolean encontrado = false;
                    
                    for(Integer ambito: ambitos){
                        if(ambito == pilaAmbitos.peek()){
                            encontrado = true;
                            break;
                        }
                    }
                    if(encontrado){
                        erroresAmbitosCont++;
                        erroresAmbitos.put(pilaAmbitos.peek(), erroresAmbitos.get(pilaAmbitos.peek()) + 1);
                        listaErrores.add(new Error(542, tokenActual.getLinea(), tokenActual.getLexema(), TipoError.AMBITO));
                    }else{
                        if(conexionDB.insertarVariable(tokenActual.getLexema(), tipo, "Variable", pilaAmbitos.peek(), tokenActual.getLinea())){
                            //System.out.println("Se ha insertado correctamente la variable.");
                            ultimaVar = tokenActual.getLexema();
                            insertada = true;
                        }else{
                            //System.out.println("No se ha insertado nada.");
                        }
                    }
                }
                
                
                
                
                claveVarDeclarada = null;
                if(insertada){
                    claveVarDeclarada = pilaAmbitos.peek() + "|" + tokenActual.getLexema();
                    arreglosDeclarados.put(claveVarDeclarada, new int[0]);
                }

                if(registroDeVar != null){
                    if(insertada){
                        conexionDB.asignarRegistro(tokenActual.getLexema(), pilaAmbitos.peek(), registroDeVar);
                    }
                    registroDeVar = null;
                }

                //System.out.println("PEEK PILA SINTACTICA: " + pilaSintactica.peek());
                //System.out.println(tokenActual.getLexema());
            }
            else if (topePila == 805){
                enArreglo = false;
                numeroDimensiones = 0;
                tamañoArreglo = "";
                
                pilaSintactica.pop();
                
            }
            else if (topePila == 806){ //AUMENTAR NUMERO DE DIMENSIONES
                enArreglo = true;
                numeroDimensiones++;

                if(claveVarDeclarada != null){
                    int[] previas = arreglosDeclarados.get(claveVarDeclarada);
                    int[] nuevas = Arrays.copyOf(previas, previas.length + 1);
                    try{
                        nuevas[previas.length] = Integer.parseInt(tokenActual.getLexema());
                    }catch(NumberFormatException e){
                        nuevas[previas.length] = Integer.MAX_VALUE; // tamaño no numérico: no se puede decidir el rango
                    }
                    arreglosDeclarados.put(claveVarDeclarada, nuevas);
                }

                if(numeroDimensiones == 1){
                    tamañoArreglo = tokenActual.getLexema();
                    conexionDB.aumentarArreglo(ultimaVar, tamañoArreglo, numeroDimensiones);
                    
                }else{
                    tamañoArreglo += ", " + tokenActual.getLexema();
                    conexionDB.aumentarArreglo(ultimaVar, tamañoArreglo, numeroDimensiones);
                }
                pilaSintactica.pop();
                
            }else if (topePila == 807){ //INSERTAR CONSTANTE EN TABLA
                pilaSintactica.pop();
                String tipo = "?";
                switch(tokenActual.getNumeroToken()){
                    case -60: tipo = "Cadena"; break;
                    case -61: tipo = "Binario"; break;
                    case -62: tipo = "Entero"; break;
                    case -63: tipo = "Octal"; break;
                    case -64: tipo = "Hexadecimal"; break;
                    case -65: tipo = "Real"; break;
                    case -66: tipo = "Exponencial"; break;
                    case -67: tipo = "Booleano"; break;
                    default: break;
                }
                ambitos = conexionDB.buscarPorId(tokenActual.getLexema());
                if(ambitos.isEmpty()){
                    if(conexionDB.insertarVariable(tokenActual.getLexema(), tipo, "Constante", pilaAmbitos.peek(), tokenActual.getLinea())){
                        //System.out.println("Se ha insertado correctamente la constante.");
                        ultimaConst = tokenActual.getLexema();
                    }else{
                        //System.out.println("No se ha insertado nada.");
                    }
                }else{
                    boolean encontrado = false;
                    
                    for(Integer ambito: ambitos){
                        if(ambito == pilaAmbitos.peek()){
                            encontrado = true;
                            break;
                        }
                    }
                    if(encontrado){
                        erroresAmbitosCont++;
                        erroresAmbitos.put(pilaAmbitos.peek(), erroresAmbitos.get(pilaAmbitos.peek()) + 1);
                        listaErrores.add(new Error(542, tokenActual.getLinea(), tokenActual.getLexema(), TipoError.AMBITO));
                    }else{
                        if(conexionDB.insertarVariable(tokenActual.getLexema(), tipo, "Constante", pilaAmbitos.peek(), tokenActual.getLinea())){
                            //System.out.println("Se ha insertado correctamente la constante.");
                            ultimaConst = tokenActual.getLexema();
                        }else{
                            //System.out.println("No se ha insertado nada.");
                        }
                    }
                }
                
                
                //System.out.println("PEEK PILA SINTACTICA: " + pilaSintactica.peek());
                //System.out.println(tokenActual.getLexema());
            }else if (topePila == 808){ //INSERTAR ID FUNCIÓN
                pilaSintactica.pop();
                String tipo = "?";
                switch(tokenActual.getNumeroToken()){
                    case -60: tipo = "Cadena"; break;
                    case -61: tipo = "Binario"; break;
                    case -62: tipo = "Entero"; break;
                    case -63: tipo = "Octal"; break;
                    case -64: tipo = "Hexadecimal"; break;
                    case -65: tipo = "Real"; break;
                    case -66: tipo = "Exponencial"; break;
                    case -67: tipo = "Booleano"; break;
                    default: break;
                }
                // Sin prefijo (token -109) es procedimiento; con prefijo es función.
                boolean procedimiento = tokenActual.getNumeroToken() == -109;
                String claseFuncion = procedimiento ? "Procedimiento" : "Función";
                boolean insertada = false;
                ambitos = conexionDB.buscarPorId(tokenActual.getLexema());
                if(ambitos.isEmpty()){
                    if(conexionDB.insertarVariable(tokenActual.getLexema(), tipo, claseFuncion, pilaAmbitos.peek(), tokenActual.getLinea())){
                        //System.out.println("Se ha insertado correctamente la función.");
                        ultimaFunc = tokenActual.getLexema();
                        insertada = true;
                    }else{
                        //System.out.println("No se ha insertado nada.");
                    }
                }else{
                    boolean encontrado = false;
                    
                    for(Integer ambito: ambitos){
                        if(ambito == pilaAmbitos.peek()){
                            encontrado = true;
                            break;
                        }
                    }
                    if(encontrado){
                        listaErrores.add(new Error(542, tokenActual.getLinea(), tokenActual.getLexema(), TipoError.AMBITO));
                    }else{
                        if(conexionDB.insertarVariable(tokenActual.getLexema(), tipo, claseFuncion, pilaAmbitos.peek(), tokenActual.getLinea())){
                            //System.out.println("Se ha insertado correctamente la función.");
                            ultimaFunc = tokenActual.getLexema();
                            insertada = true;
                        }else{
                            //System.out.println("No se ha insertado nada.");
                        }
                    }
                }
                
                declararFuncion(tokenActual, procedimiento, insertada);
                
                //System.out.println("PEEK PILA SINTACTICA: " + pilaSintactica.peek());
                //System.out.println(tokenActual.getLexema());
            }else if (topePila == 809){ //INSERTAR PARÁMETRO DE FUNCIÓN
                pilaSintactica.pop();
                String tipo = "?";
                switch(tokenActual.getNumeroToken()){
                    case -60: tipo = "Cadena"; break;
                    case -61: tipo = "Binario"; break;
                    case -62: tipo = "Entero"; break;
                    case -63: tipo = "Octal"; break;
                    case -64: tipo = "Hexadecimal"; break;
                    case -65: tipo = "Real"; break;
                    case -66: tipo = "Exponencial"; break;
                    case -67: tipo = "Booleano"; break;
                    default: break;
                }
                if(funcionEnParametros != null){
                    funcionEnParametros.tiposParametros.add(Compatibilidad.tipoDeToken(tokenActual.getNumeroToken()));
                }
                if(conexionDB.insertarParametro(tokenActual.getLexema(), tipo, "Parametro", pilaAmbitos.peek(), ultimaFunc, ++numeroDeParametros, tokenActual.getLinea())){
                    //System.out.println("Se ha insertado correctamente el parámetro.");
                    ultimoPar = tokenActual.getLexema();
                }else{
                    //System.out.println("No se ha insertado nada.");
                }
                //System.out.println("PEEK PILA SINTACTICA: " + pilaSintactica.peek());
                //System.out.println(tokenActual.getLexema());
            }else if (topePila == 810){ //FINAL DE PARÁMETROS DE FUNCION
                numeroDeParametros = 0;
                funcionEnParametros = null;
                if(conexionDB.actualizarAmbitoFuncion(ultimaFunc, pilaAmbitos.peek().toString())){
                    //System.out.println("Se ha actualizado la función (se agregó ámbito que crea).");
                }else{
                    //System.out.println("No se ha podido actualizar la función.");
                }
                
                pilaSintactica.pop();
                
            }else if (topePila == 811){ //VERFICAR QUE EXISTE ID
                //System.out.println("TOKEN ACTUAL = " + tokenActual.getLexema());
                // En la inicialización del for (y el valor 1 del for de cadenas o arreglos) no se escribe
                // la 1100 y el id conserva el tipo de su prefijo.
                // Solo la variable de control (la que recibe el valor), no los ids del lado derecho.
                boolean inicializacion = enInicializacionFor() && !insertandoPrefijo;
                if(inicializacion && !simboloVisible(tokenActual.getLexema())){
                    declararVariableFor(tokenActual); // la variable de control del for se declara en su ámbito
                }
                boolean declarado = verificarSimbolo(tokenActual, !inicializacion) || inicializacion;
                ultimoIdVerificado = tokenActual;
                ultimoIdDeclarado = declarado;
                if(!declarado){
                    idsNoDeclarados.add(tokenActual);
                }
                // Un id no declarado (o fuera de ámbito) se trata como Variant para no encadenar errores de tipo.
                Token operando = declarado ? tokenActual
                        : new Token(Compatibilidad.tokenTemporal(Compatibilidad.VARIANT), tokenActual.getLexema(), tokenActual.getLinea());
                if(insertandoPrefijo){
                    pilaOperandos.push(operando);
                }else{
                    if(enIndice == 0){
                        tokenAsignado = operando;
                    }
                }
                
                pilaSintactica.pop();
                
            }else if(topePila == 812){ //ACTIVAR ZONA DE INFIJO A PREFIJO
                insertandoPrefijo = true;
                pilaOperandos.clear();
                pilaOperadores.clear();
                cuadruplos.clear();
                pilaSintactica.pop();
            }else if(topePila == 813){ //DESACTIVAR ZONA DE INFIJO A POSTFIJO
                insertandoPrefijo = false;

                if(!pilaOperandos.isEmpty()){
                    Token resultado = pilaOperandos.pop();
                    verificarAsignacion(resultado);
                    emitirAsignacion(resultado);
                }
                destinoCI = null;
                cuadruplos.clear();

                pilaOperandos.clear();
                pilaOperadores.clear();
                pilaSintactica.pop();
            }
            else if(topePila == 814){ //INSERTAR OPERANDO A PILA PREFIJO
                // Un signo (-2.5) no es operando: la constante se mete con su signo en 864/865.
                boolean signo = tokenActual.getNumeroToken() == -11 || tokenActual.getNumeroToken() == -12;
                if(insertandoPrefijo && !signo){
                    pilaOperandos.push(tokenActual);
                }
                
                
                pilaSintactica.pop();
            }else if(topePila == 815){ //INSERTAR OPERADOR A PILA PREFIJO
                if(insertandoPrefijo){
                    pilaOperadores.push(tokenActual);
                }
                
                
                pilaSintactica.pop();
            }else if(topePila == 816){
                if(insertandoPrefijo && pilaOperandos.size() >= 2 && !pilaOperadores.isEmpty()){
                    Token derecho = pilaOperandos.pop();
                    Token izquierdo = pilaOperandos.pop();
                    Token operador = pilaOperadores.pop();
                    pilaOperandos.push(generarTemporal(operador, izquierdo, derecho));
                }
                pilaSintactica.pop();
            }else if(topePila == 817){ //CAPTURAR TOKEN DE ASIGNACIÓN
                tokenIgual = tokenActual;
                pilaSintactica.pop();
            }else if(topePila == 820){ //ABRIR ÍNDICE DE ARREGLO
                enIndice++;
                Contexto arreglo = new Contexto();
                arreglo.tipo = Contexto.ARREGLO;
                arreglo.arreglo = ultimoIdVerificado;
                arreglo.declarado = ultimoIdDeclarado;
                arreglo.ladoIzquierdo = !insertandoPrefijo && enIndice == 1;
                pilaContextos.push(arreglo);
                pilaSintactica.pop();
            }else if(topePila == 821){ //CERRAR ÍNDICE DE ARREGLO
                enIndice--;
                if(!pilaContextos.isEmpty()){
                    Contexto arreglo = pilaContextos.pop();
                    verificarArreglo(arreglo);
                    emitirArreglo(arreglo);
                }
                pilaSintactica.pop();
            }else if(topePila == 822){ //INICIO DE LA EXPRESIÓN DE UNA DIMENSIÓN
                if(!pilaContextos.isEmpty()){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 823){ //FIN DE LA EXPRESIÓN DE UNA DIMENSIÓN
                if(!pilaContextos.isEmpty()){
                    cerrarExpresion(pilaContextos.peek());
                }
                pilaSintactica.pop();
            }else if(topePila >= 824 && topePila <= 827){ //ABRIR CONDICIÓN: if, elseif, while, do-while
                if(topePila == 826){ // while: la etiqueta de inicio va antes de la condición
                    int inicio = ++etiquetasWhile;
                    pilaWhileCI.push(new int[]{inicio, 0});
                    emitir("Whi-E" + inicio, "", "", "", "");
                }
                Contexto condicion = new Contexto();
                condicion.clave = 1010 + (topePila - 824);
                pilaContextos.push(condicion);
                abrirExpresion(condicion, tokenActual.getLinea());
                pilaSintactica.pop();
            }else if(topePila == 828){ //CERRAR CONDICIÓN
                if(!pilaContextos.isEmpty()){
                    Contexto condicion = pilaContextos.pop();
                    cerrarExpresion(condicion);
                    verificarCondicion(condicion);
                    emitirSaltoCondicion(condicion);
                }
                pilaSintactica.pop();
            }else if(topePila == 829){ //GUARDAR EL OPERADOR ++ O --
                unarioPendiente = tokenActual;
                pilaSintactica.pop();
            }else if(topePila == 830){ //VERIFICAR ++ O -- (REGLA 7)
                verificarIncrementoUnario();
                if(unarioPendiente != null && ultimoIdVerificado != null){
                    emitir("", unarioPendiente.getNumeroToken() == -1 ? "inc" : "dec", "1", "", ultimoIdVerificado.getLexema());
                }
                pilaSintactica.pop();
            }else if(topePila == 831 || topePila == 832){ //ABRIR ! O ~
                Contexto unario = new Contexto();
                unario.tipo = Contexto.UNARIO;
                unario.operador = topePila == 831 ? "!" : "~";
                pilaContextos.push(unario);
                abrirExpresion(unario, tokenActual.getLinea());
                pilaSintactica.pop();
            }else if(topePila == 833){ //CERRAR ! O ~ (REGLA 7)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.UNARIO){
                    Contexto unario = pilaContextos.pop();
                    cerrarExpresion(unario);
                    verificarUnario(unario);
                }
                pilaSintactica.pop();
            }else if(topePila == 834){ //ABRIR SWITCH Y SU EXPRESIÓN
                pilaSwitchCI.push(new Object[]{++etiquetasSwitch, 0, ""});
                Contexto cambio = new Contexto();
                cambio.tipo = Contexto.SWITCH;
                pilaContextos.push(cambio);
                abrirExpresion(cambio, tokenActual.getLinea());
                pilaSintactica.pop();
            }else if(topePila == 835 || topePila == 837){ //CERRAR LA EXPRESIÓN DEL SWITCH O DE UN CASE
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.SWITCH){
                    cerrarExpresion(pilaContextos.peek());
                    if(topePila == 835){
                        verificarExpresionSwitch(pilaContextos.peek());
                    }
                    emitirCaseSwitch(pilaContextos.peek(), topePila == 835);
                }
                pilaSintactica.pop();
            }else if(topePila == 836){ //ABRIR LA EXPRESIÓN DE UN CASE
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.SWITCH){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 838){ //CERRAR SWITCH (REGLA 6)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.SWITCH){
                    verificarSwitch(pilaContextos.pop());
                }
                if(!pilaSwitchCI.isEmpty()){
                    Object[] cambio = pilaSwitchCI.pop();
                    if((int) cambio[1] != 0){
                        emitir("Switch-E" + cambio[1], "", "", "", "");
                    }
                    emitir("Switch-E" + cambio[0], "", "", "", "");
                }
                pilaSintactica.pop();
            }else if(topePila == 839){ //ABRIR FOR
                Contexto ciclo = new Contexto();
                ciclo.tipo = Contexto.FOR;
                ciclo.fase = Contexto.FASE_INICIALIZACION;
                ciclo.linea = tokenActual.getLinea();
                pilaContextos.push(ciclo);
                pilaSintactica.pop();
            }else if(topePila == 840){ //FOR DE CADENAS O ARREGLOS: ABRIR EL VALOR 2
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FOR){
                    Contexto ciclo = pilaContextos.peek();
                    ciclo.valor1 = tokenAsignado;
                    abrirExpresion(ciclo, tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 841){ //FOR DE CADENAS O ARREGLOS: CERRAR EL VALOR 2 (REGLA 8)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FOR){
                    Contexto ciclo = pilaContextos.pop();
                    cerrarExpresion(ciclo);
                    verificarForEach(ciclo);
                    emitirEncabezadoForEach(ciclo);
                }
                pilaSintactica.pop();
            }else if(topePila == 842){ //FOR: ABRIR LA COMPARACIÓN
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FOR){
                    Contexto ciclo = pilaContextos.peek();
                    if(!ciclo.inicializacionVerificada){ //CLAVE 1080: la inicialización no fue una asignación
                        agregarResultado(ciclo.linea, 8, 1080, DESC_1080, false,
                                tokenAsignado != null ? tokenAsignado.getLexema() : "-", 565, "id");
                    }
                    ciclo.fase = Contexto.FASE_COMPARACION;
                    int condicionFor = ++etiquetasFor;
                    pilaForCI.push(new int[]{condicionFor, 0, 0, 0});
                    emitir("For-E" + condicionFor, "", "", "", "");
                    abrirExpresion(ciclo, tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 843){ //FOR: CERRAR LA COMPARACIÓN (CLAVE 1081)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FOR){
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
                pilaSintactica.pop();
            }else if(topePila == 844){ //FOR: ABRIR EL INCREMENTO (no aísla las pilas: puede ser una asignación)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FOR){
                    Contexto ciclo = pilaContextos.peek();
                    ciclo.fase = Contexto.FASE_INCREMENTO;
                    capturarExpresion(ciclo, tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 845){ //FOR: CERRAR EL INCREMENTO (CLAVE 1082)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FOR){
                    Contexto ciclo = pilaContextos.pop();
                    cerrarExpresion(ciclo);
                    verificarIncrementoFor(ciclo);
                    int[] etiquetas = pilaForCI.peek();
                    emitir("", "JMP", "", "", "For-E" + etiquetas[0]);
                    emitir("For-E" + etiquetas[2], "", "", "", "");
                }
                pilaSintactica.pop();
            }else if(topePila == 846){ //ABRIR LA EXPRESIÓN DEL RETURN
                Contexto retorno = new Contexto();
                retorno.tipo = Contexto.RETURN;
                pilaContextos.push(retorno);
                abrirExpresion(retorno, tokenActual.getLinea());
                pilaSintactica.pop();
            }else if(topePila == 847){ //CERRAR EL RETURN (REGLAS 13 Y 14)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.RETURN){
                    Contexto retorno = pilaContextos.pop();
                    cerrarExpresion(retorno);
                    verificarReturn(retorno);
                    if(!pilaFunciones.isEmpty() && !retorno.expresiones.isEmpty() && retorno.expresiones.get(0).resultado != null){
                        emitir("", "CALL", "return", "", "");
                        emitir("", "", retorno.expresiones.get(0).resultado.getLexema(), "", "TD" + pilaFunciones.peek().id.getLexema());
                    }
                }
                pilaSintactica.pop();
            }else if(topePila == 848){ //FIN DE LA FUNCIÓN O PROCEDIMIENTO (REGLAS 13 Y 14)
                if(!pilaFunciones.isEmpty()){
                    terminarFuncion(pilaFunciones.pop());
                }
                pilaSintactica.pop();
            }else if(topePila == 849){ //ABRIR LLAMADA A FUNCIÓN O PROCEDIMIENTO
                Contexto llamada = new Contexto();
                llamada.tipo = Contexto.LLAMADA;
                llamada.arreglo = ultimoIdVerificado;
                llamada.declarado = ultimoIdDeclarado;
                pilaContextos.push(llamada);
                pilaSintactica.pop();
            }else if(topePila == 850){ //CERRAR LLAMADA (REGLAS 15 Y 16)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.LLAMADA){
                    Contexto llamada = pilaContextos.pop();
                    verificarLlamada(llamada);
                    emitirLlamada(llamada);
                    marcarLlamadaVacia(llamada);
                }
                pilaSintactica.pop();
            }else if(topePila == 851){ //ABRIR UN ARGUMENTO
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.LLAMADA){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 853){ //ABRIR FUNCIÓN PREDEFINIDA (SEMÁNTICA 3); el token actual es su nombre
                Contexto funcion = new Contexto();
                funcion.tipo = Contexto.FUNCION_PREDEFINIDA;
                funcion.clave = tokenActual.getNumeroToken();
                funcion.operador = tokenActual.getLexema();
                funcion.linea = tokenActual.getLinea();
                pilaContextos.push(funcion);
                pilaSintactica.pop();
            }else if(topePila == 854){ //ABRIR UN PARÁMETRO DE LA FUNCIÓN PREDEFINIDA
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FUNCION_PREDEFINIDA){
                    abrirExpresion(pilaContextos.peek(), tokenActual.getLinea());
                }
                pilaSintactica.pop();
            }else if(topePila == 855){ //CERRAR UN PARÁMETRO DE LA FUNCIÓN PREDEFINIDA
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FUNCION_PREDEFINIDA){
                    cerrarExpresion(pilaContextos.peek());
                }
                pilaSintactica.pop();
            }else if(topePila == 856){ //CERRAR FUNCIÓN PREDEFINIDA (SEMÁNTICA 3)
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.FUNCION_PREDEFINIDA){
                    verificarFuncionPredefinida(pilaContextos.pop());
                }
                pilaSintactica.pop();
            }else if(topePila == 852){ //CERRAR UN ARGUMENTO
                if(!pilaContextos.isEmpty() && pilaContextos.peek().tipo == Contexto.LLAMADA){
                    cerrarExpresion(pilaContextos.peek());
                }
                pilaSintactica.pop();
            }else if(topePila == 857){ //CI: FIN DE LA RAMA DE UN IF O ELSEIF
                if(!pilaIfCI.isEmpty()){
                    int[] ramas = pilaIfCI.peek();
                    int siguiente = tokenActual.getNumeroToken();
                    if(siguiente == -105 || siguiente == -104){ // sigue un elseif o un else
                        if(ramas[1] == 0){
                            ramas[1] = ++etiquetasIf;
                        }
                        emitir("", "JMP", "", "", "if-E" + ramas[1]);
                        if(ramas[0] != ramas[1]){
                            emitir("if-E" + ramas[0], "", "", "", "");
                        }
                    }else{
                        if(ramas[0] != ramas[1]){
                            emitir("if-E" + ramas[0], "", "", "", "");
                        }
                        if(ramas[1] != 0){
                            emitir("if-E" + ramas[1], "", "", "", "");
                        }
                        pilaIfCI.pop();
                    }
                }
                pilaSintactica.pop();
            }else if(topePila == 858){ //CI: FIN DEL ELSE
                if(!pilaIfCI.isEmpty()){
                    emitir("if-E" + pilaIfCI.pop()[1], "", "", "", "");
                }
                pilaSintactica.pop();
            }else if(topePila == 859){ //CI: FIN DEL WHILE
                if(!pilaWhileCI.isEmpty()){
                    int[] ciclo = pilaWhileCI.pop();
                    emitir("", "JMP", "", "", "Whi-E" + ciclo[0]);
                    emitir("Whi-E" + ciclo[1], "", "", "", "");
                }
                pilaSintactica.pop();
            }else if(topePila == 860){ //CI: INICIO DEL DO-WHILE
                int inicio = ++etiquetasDo;
                pilaDoCI.push(inicio);
                emitir("do-E" + inicio, "", "", "", "");
                pilaSintactica.pop();
            }else if(topePila == 861){ //CI: FIN DEL FOR
                if(!pilaForCI.isEmpty()){
                    int[] etiquetas = pilaForCI.pop();
                    emitir("", "JMP", "", "", "For-E" + etiquetas[3]);
                    emitir("For-E" + etiquetas[1], "", "", "", "");
                }
                pilaSintactica.pop();
            }else if(topePila == 862){ //CI: BREAK DE UN CASE
                if(!pilaSwitchCI.isEmpty()){
                    Object[] cambio = pilaSwitchCI.peek();
                    emitir("", "JMP", "", "", "Switch-E" + cambio[0]);
                    if((int) cambio[1] != 0){
                        emitir("Switch-E" + cambio[1], "", "", "", "");
                        cambio[1] = 0;
                    }
                }
                pilaSintactica.pop();
            }else if(topePila == 864 || topePila == 865){ //CONSTANTE CON SIGNO (+5, -2.5)
                if(insertandoPrefijo){
                    String lexema = (topePila == 865 ? "-" : "") + tokenActual.getLexema();
                    pilaOperandos.push(new Token(tokenActual.getNumeroToken(), lexema, tokenActual.getLinea()));
                }
                pilaSintactica.pop();
            }else if(topePila == 818){ //INSERTAR ID DE REGISTRO
                pilaSintactica.pop();
                if(insertarSimbolo(tokenActual, "Registro", "Registro")){
                    ultimaFunc = tokenActual.getLexema();
                }
            }else if(topePila == 819){ //VERIFICAR QUE EL REGISTRO DE UNA VARIABLE EXISTE
                pilaSintactica.pop();
                verificarSimbolo(tokenActual);
                registroDeVar = tokenActual.getLexema();
            }
            else if(topePila > 0){ //ES NO TERMINAL
                
                estadoActual = verificarMatriz(topePila, valorColumna.get(noTokenActual));
                //System.out.println("El estado Actual es: " + estadoActual);
                
                if(estadoActual > 500){
                    listaErrores.add(new Error(estadoActual, tokenActual.getLinea(), tokenActual.getLexema(), TipoError.SINTÁXIS));
                    listaTokens.remove(0);
                }else if(estadoActual > 0 && estadoActual < 500 && !producciones.get(estadoActual).isEmpty()){
                    switch(pilaSintactica.pop()){
                        case 1: contPROGRAMA++; break;
                        case 2: contLISTADEPARAMETROS++; break;
                        case 3: contEXP_PAS++; break;
                        case 4: contDECLARACIONCONSTANTES++; break;
                        case 5: contOR++; break;
                        case 6: contAND++; break;
                        case 7: contFACTOR++; break;
                        case 8: contCONSTSINSIGNO++; break;
                        case 9: contCONSTNUMERICA++; break;
                        case 10: contELEVACION++; break;
                        case 11: contTERMINOPASCAL++; break;
                        case 12: contSIMPLEPASCAL++; break;
                        case 13: contSTATU++; break;
                        case 14: contARR++; break;
                        case 15: contFUNCION++; break;
                        case 16: contASIG++; break;
                        default: break;
                    }
                    
                    prod = producciones.get(estadoActual);
                    for(int i = prod.size()- 1; i >= 0; i--){
                        pilaSintactica.push(prod.get(i));
                    }
                }else if(producciones.get(estadoActual).isEmpty()){
                    switch(pilaSintactica.pop()){
                        case 1: contPROGRAMA++; break;
                        case 2: contLISTADEPARAMETROS++; break;
                        case 3: contEXP_PAS++; break;
                        case 4: contDECLARACIONCONSTANTES++; break;
                        case 5: contOR++; break;
                        case 6: contAND++; break;
                        case 7: contFACTOR++; break;
                        case 8: contCONSTSINSIGNO++; break;
                        case 9: contCONSTNUMERICA++; break;
                        case 10: contELEVACION++; break;
                        case 11: contTERMINOPASCAL++; break;
                        case 12: contSIMPLEPASCAL++; break;
                        case 13: contSTATU++; break;
                        case 14: contARR++; break;
                        case 15: contFUNCION++; break;
                        case 16: contASIG++; break;
                        default: break;
                    }
                }
            }else if(topePila < 0){ //ES TERMINAL
                if((noTokenActual <= -60 && noTokenActual >= -67) || noTokenActual == -109){
                    noTokenActual = -60;
                }
                if(topePila == noTokenActual){
                    if(topePila == -999){
                        System.out.println("Sintáxis Completada.");
                        JOptionPane.showMessageDialog(null, "Verificación de sintaxis completada.");
                        break;
                    }
                    registrarToken(tokenActual);
                    pilaSintactica.pop();
                    listaTokens.remove(0);
                }else{
                    //System.out.println("ERROR DE FUERZA BRUTA");
                    JOptionPane.showMessageDialog(null, "ERROR DE FUERZA BRUTA.\nEl programa se ha detenido.");
                    break;
                }
            }
            
            
            

            
        }
        
        List<Simbolo> simbolos = conexionDB.mostrarSimbolos();
        //System.out.println("Simbolos: " + simbolos);
        //System.out.println(listaErrores);
        
        int[][] arregloTabla = conexionDB.tablaAmbitos(contadorAmbitos + 1);
        
        totales = new LinkedList<>();
        for(int i = 0; i < contadorAmbitos + 1; i++){
            totales.add(0);
        }
        for(Simbolo simbolo: simbolos){
            totales.set(simbolo.getAmbito(), totales.get(simbolo.getAmbito()) + 1);
        }
        
         List<Integer> filaTotal = conexionDB.ObtenerTotalesSImbolos();
        
        for(int i = 0; i < contadorAmbitos + 1; i++){
            Row rowAmbito = sheetAmbito.createRow(i+1);
            for(int j = 0; j < 9; j++){
                //System.out.println("SE INSERTARA EL NUMERO " + arregloTabla[i][j] + " i = " + i + " j = " + j);
                rowAmbito.createCell(j).setCellValue(arregloTabla[i][j]);
            }
            rowAmbito.createCell(9).setCellValue(erroresAmbitos.get(i));
            rowAmbito.createCell(10).setCellValue(erroresAmbitos.get(i) + totales.get(i));
        }
        Row rowFinal = sheetAmbito.createRow(contadorAmbitos + 2);
        
        rowFinal.createCell(0).setCellValue("Totales");
        rowFinal.createCell(1).setCellValue(filaTotal.get(0));
        rowFinal.createCell(2).setCellValue(filaTotal.get(1));
        rowFinal.createCell(3).setCellValue(filaTotal.get(2));
        rowFinal.createCell(4).setCellValue(filaTotal.get(3));
        rowFinal.createCell(5).setCellValue(filaTotal.get(4));
        rowFinal.createCell(6).setCellValue(filaTotal.get(5));
        rowFinal.createCell(7).setCellValue(filaTotal.get(6));
        rowFinal.createCell(8).setCellValue(filaTotal.get(7));
        rowFinal.createCell(9).setCellValue(erroresAmbitosCont);
        rowFinal.createCell(10).setCellValue(conexionDB.contarSimbolos());
        
        
        //System.out.println("AMBITOS TOTALES = " + contadorAmbitos);
        
        
        
        int erroresSintaxis = 0, erroresAmbito = 0, erroresSemantica1 = 0, erroresSemantica2 = 0, erroresSemantica3 = 0;
        for(Error error: listaErrores){
            switch(error.getTipoError()){
                case "Sintáxis": erroresSintaxis++; break;
                case "Ámbitos": erroresAmbito++; break;
                case "Semántica 1": erroresSemantica1++; break;
                case "Semántica 2": erroresSemantica2++; break;
                case "Semántica 3": erroresSemantica3++; break;
                default: break;
            }
        }
        JOptionPane.showMessageDialog(null, "Hay un total de " + erroresSintaxis + " error(es) de sintáxis.\n"
                + "Hay un total de " + erroresAmbito + " error(es) de ámbito.\n"
                + "Hay un total de " + erroresSemantica1 + " error(es) de semántica 1.\n"
                + "Hay un total de " + erroresSemantica2 + " error(es) de semántica 2 (reglas).\n"
                + "Hay un total de " + erroresSemantica3 + " error(es) de semántica 3 (funciones).");
        
        System.out.println("Pila de prefijo: " + pilaPrefijo);
        
        List<Simbolo> simbolosFinales = conexionDB.mostrarFinal();
        
        int contador = 0;
        for(Simbolo simbolo: simbolosFinales){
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
        


        
        llenarSemantica();
        llenarSemantica2();
        llenarSemantica3();
        llenarCodigoIntermedio();

        Row row2 = sheetSintaxis.createRow(1);
        row2.createCell(0).setCellValue(listaErrores.size());
	row2.createCell(1).setCellValue(contPROGRAMA);
	row2.createCell(2).setCellValue(contLISTADEPARAMETROS);
        row2.createCell(3).setCellValue(contEXP_PAS);
        row2.createCell(4).setCellValue(contCONSTSINSIGNO);
        row2.createCell(5).setCellValue(contCONSTNUMERICA);
        row2.createCell(6).setCellValue(contOR);
        row2.createCell(7).setCellValue(contAND);
        row2.createCell(8).setCellValue(contDECLARACIONCONSTANTES);
        row2.createCell(9).setCellValue(contFACTOR);
        row2.createCell(10).setCellValue(contELEVACION);
        row2.createCell(11).setCellValue(contTERMINOPASCAL);
        row2.createCell(12).setCellValue(contSIMPLEPASCAL);
        row2.createCell(13).setCellValue(contSTATU);
        row2.createCell(14).setCellValue(contFUNCION);
        row2.createCell(15).setCellValue(contASIG);
        row2.createCell(16).setCellValue(contARR);
        
        
        return listaErrores;
        
    }
    
    public void prueba(){
        System.out.println("2 y 2" + "regresa: " + verificarMatriz(2, 2));
    }
    
    public int verificarMatriz(int fila, int columna){
        return Integer.parseInt(matriz[fila - 1][columna - 1]);
    }

    /** Revisa que el id esté declarado en un ámbito visible; si no, agrega el error 540 o 541 y regresa false. */
    private boolean verificarSimbolo(Token token) {
        return verificarSimbolo(token, true);
    }

    /** Igual, pero con registrar en false no escribe la fila 1100 (los errores 540/541 sí se agregan). */
    private boolean verificarSimbolo(Token token, boolean registrar) {
        ambitos = conexionDB.verificarSimbolo(token.getLexema());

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
        ambitos = conexionDB.buscarPorId(token.getLexema());
        if(ambitos.contains(pilaAmbitos.peek())){
            erroresAmbitosCont++;
            erroresAmbitos.put(pilaAmbitos.peek(), erroresAmbitos.get(pilaAmbitos.peek()) + 1);
            listaErrores.add(new Error(542, token.getLinea(), token.getLexema(), TipoError.AMBITO));
            return false;
        }
        return conexionDB.insertarVariable(token.getLexema(), tipo, clase, pilaAmbitos.peek(), token.getLinea());
    }

    /**
     * Llena la hoja "Semántica 1": una fila por línea con sus temporales, asignaciones y
     * errores de Semántica 1, y la fila de totales pegada a la última línea.
     */
    private void llenarSemantica() {
        Map<Integer, Integer> erroresPorLinea = new TreeMap<>();
        for(Error error: listaErrores){
            if(error.getTipoError().equals("Semántica 1")){
                erroresPorLinea.merge(error.getLinea(), 1, Integer::sum);
            }
        }

        TreeSet<Integer> lineas = new TreeSet<>(temporalesPorLinea.keySet());
        lineas.addAll(asignacionesPorLinea.keySet());
        lineas.addAll(erroresPorLinea.keySet());

        int[] totalTemporales = new int[9];
        int totalAsignaciones = 0, totalErrores = 0;
        int fila = 0;

        for(int linea: lineas){
            Row row = sheetSemantica.createRow(++fila);
            row.createCell(0).setCellValue(linea);

            int[] temporales = temporalesPorLinea.getOrDefault(linea, new int[9]);
            for(int i = 0; i < 9; i++){
                row.createCell(i + 1).setCellValue(temporales[i]);
                totalTemporales[i] += temporales[i];
            }

            List<String> asignaciones = asignacionesPorLinea.getOrDefault(linea, new LinkedList<>());
            row.createCell(10).setCellValue(String.join("; ", asignaciones));
            totalAsignaciones += asignaciones.size();

            int errores = erroresPorLinea.getOrDefault(linea, 0);
            row.createCell(11).setCellValue(errores);
            totalErrores += errores;
        }

        Row rowTotales = sheetSemantica.createRow(++fila);
        rowTotales.createCell(0).setCellValue("Totales");
        for(int i = 0; i < 9; i++){
            rowTotales.createCell(i + 1).setCellValue(totalTemporales[i]);
        }
        rowTotales.createCell(10).setCellValue(totalAsignaciones);
        rowTotales.createCell(11).setCellValue(totalErrores);
    }

    /**
     * Revisa que el resultado de la expresión quepa en la variable asignada (error 555).
     * En asignaciones compuestas se evalúa como x = x op expresión.
     */
    private void verificarAsignacion(Token resultado) {
        int tipoVariable = Compatibilidad.tipoDeToken(tokenAsignado.getNumeroToken());
        int tipoValor = Compatibilidad.tipoDeToken(resultado.getNumeroToken());
        int tipoResultado = tipoValor;
        asignacionesPorLinea.computeIfAbsent(tokenAsignado.getLinea(), k -> new LinkedList<>())
                .add(tokenAsignado.getLexema() + " -> " + Compatibilidad.nombreTipo(tipoValor));
        // La asignación cuenta como un temporal Variant en la hoja "Semántica 1".
        temporalesPorLinea.computeIfAbsent(tokenAsignado.getLinea(), k -> new int[9])[Compatibilidad.VARIANT]++;

        // Clave 1080: en la inicialización de un for solo se revisa que id y expresión sean enteros.
        if(enInicializacionFor()){
            boolean entera = esEnteroOVariant(tipoVariable) && esEnteroOVariant(tipoResultado);
            agregarResultado(tokenAsignado.getLinea(), 8, 1080, DESC_1080, entera, tokenAsignado.getLexema(), 565, "id");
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
                listaErrores.add(new Error(valor, tokenAsignado.getLinea(), tokenIgual.getLexema(), TipoError.SEMANTICA2));
                tipoValor = Compatibilidad.VARIANT;
                aceptada = false;
            }else{
                tipoValor = Compatibilidad.tipoDeResultado(valor);
            }
        }

        // Una salida void (CLEAR, copy, val) no se puede asignar.
        boolean vacio = resultado.getLexema().equals("TVoid");
        if(vacio || !Compatibilidad.cabe(tipoVariable, tipoValor)){
            listaErrores.add(new Error(555, tokenAsignado.getLinea(), tokenAsignado.getLexema(), TipoError.SEMANTICA2));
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
        List<Simbolo> simbolos = conexionDB.mostrarSimbolos();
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

            // Solo se puede decidir el rango si el índice es una constante; con ids (x+A) se acepta.
            Long valor = EvaluadorConstante.evaluar(indice.tokens);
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
            temporalesPorLinea.computeIfAbsent(linea, k -> new int[9])[tipoSalida]++;
        }
        List<String> argumentos = new ArrayList<>();
        for(Expresion parametro: funcion.expresiones){
            argumentos.add(parametro.resultado == null ? "" : parametro.resultado.getLexema());
        }
        emitir("", "CALL", nombre.toLowerCase(), "", "");
        emitirArgumentos(argumentos, vacia ? "void" : temporal.getLexema());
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

    /** Si hubo errores léxicos no se genera código intermedio. */
    public void setHayErroresPrevios(boolean hayErroresPrevios) {
        this.hayErroresPrevios = hayErroresPrevios;
    }

    /**
     * Agrega un cuádruplo y lo cuenta en la hoja Cont-CI del ámbito actual. En cuanto existe cualquier
     * error (léxico, sintáctico, de ámbito o semántico) se deja de generar, así la hoja queda cortada ahí.
     */
    private void emitir(String etiqueta, String accion, String valor1, String valor2, String resultado) {
        if(hayErroresPrevios || !listaErrores.isEmpty()){
            return;
        }
        codigoIntermedio.add(new String[]{etiqueta, accion, valor1, valor2, resultado});
        int[] cuenta = contadoresCI.computeIfAbsent(pilaAmbitos.peek(), k -> new int[24]);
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
        else if(accion.equals("Metodo")){
            cuenta[23]++;
            if(!valor1.equals("Main")){
                cuenta[22]++;
                // Una función (no un procedimiento) tiene su temporal de retorno TDnombre, de su tipo.
                Funcion funcion = pilaFunciones.isEmpty() ? null : pilaFunciones.peek();
                if(funcion != null && !funcion.procedimiento && funcion.tipo < 8){
                    cuenta[funcion.tipo]++;
                }
            }
        }
    }

    /** Nuevo temporal del tipo dado (TDec1, Texp2...), contado en Cont-CI si se está generando código. */
    private Token nuevoTemporal(int tipo, int linea) {
        String nombre = Compatibilidad.prefijoTemporal(tipo) + (++contadoresTemporales[tipo]);
        if(!hayErroresPrevios && listaErrores.isEmpty() && tipo < 8){
            contadoresCI.computeIfAbsent(pilaAmbitos.peek(), k -> new int[24])[tipo]++;
        }
        return new Token(Compatibilidad.tokenTemporal(tipo), nombre, linea);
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
        }else if(insertandoPrefijo && !pilaOperandos.isEmpty() && pilaOperandos.peek().getLexema().equals(nombre)){
            pilaOperandos.pop();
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
            pilaOperandos.pop();
            pilaOperandos.push(new Token(Compatibilidad.tokenTemporal(funcion.tipo), "TD" + nombre, llamada.arreglo.getLinea()));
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
                int falsa;
                if(hayMasRamas()){
                    falsa = ++etiquetasIf;
                }else{
                    if(ramas[1] == 0){
                        ramas[1] = ++etiquetasIf;
                    }
                    falsa = ramas[1]; // último elseif sin else: si es falso va directo al fin
                }
                ramas[0] = falsa;
                emitir("", "JF", operando, "", "if-E" + falsa);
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

    /** Revisa, sin consumir tokens, si después del cuerpo del elseif actual viene otro elseif o un else. */
    private boolean hayMasRamas() {
        List<Token> tokens = tokensPendientes; // el primero es el ")" de la condición
        int i = 1;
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
        emitir("", "inc", "1", "", indice.getLexema());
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
        for(Integer ambito: conexionDB.verificarSimbolo(lexema)){
            if(pilaAmbitos.contains(ambito)){
                return true;
            }
        }
        return false;
    }

    /** Declara en el ámbito del for una variable de control que no estaba declarada. */
    private void declararVariableFor(Token id) {
        String tipo = "?";
        switch(id.getNumeroToken()){
            case -60: tipo = "Cadena"; break;
            case -61: tipo = "Binario"; break;
            case -62: tipo = "Entero"; break;
            case -63: tipo = "Octal"; break;
            case -64: tipo = "Hexadecimal"; break;
            case -65: tipo = "Real"; break;
            case -66: tipo = "Exponencial"; break;
            case -67: tipo = "Booleano"; break;
            default: break;
        }
        if(conexionDB.insertarVariable(id.getLexema(), tipo, "Variable", pilaAmbitos.peek(), id.getLinea())){
            arreglosDeclarados.put(pilaAmbitos.peek() + "|" + id.getLexema(), new int[0]);
        }
    }

    /** Llena las hojas Cuadruplo (el código intermedio generado) y Cont-CI (contadores por ámbito). */
    private void llenarCodigoIntermedio() {
        int fila = 0;
        for(String[] cuadruplo: codigoIntermedio){
            Row row = sheetCuadruplos.createRow(++fila);
            for(int c = 0; c < cuadruplo.length; c++){
                row.createCell(c).setCellValue(cuadruplo[c]);
            }
        }

        String[] columnas = {"Ambitos", "TBin", "TDec", "TOct", "THex", "TReal", "Texp", "TCadena", "TBoolean",
            "Arr", "call", "=", "Op-Rel", "Ope-Log", "Oper-Arit", "op-turno", "JF", "JMP",
            "if-E", "For-E", "do-E", "Whi-E", "Switch-E", "DEF", "main"};
        Row grupos = sheetContCI.createRow(0);
        grupos.createCell(0).setCellValue("");
        grupos.createCell(1).setCellValue("Temporales");
        grupos.createCell(9).setCellValue("Acciones");
        grupos.createCell(18).setCellValue("Etiquetas");
        Row encabezado = sheetContCI.createRow(1);
        for(int c = 0; c < columnas.length; c++){
            encabezado.createCell(c).setCellValue(columnas[c]);
        }
        int[] totales = new int[24];
        fila = 1;
        for(int ambito = 0; ambito <= contadorAmbitos; ambito++){
            int[] cuenta = contadoresCI.getOrDefault(ambito, new int[24]);
            Row row = sheetContCI.createRow(++fila);
            row.createCell(0).setCellValue(ambito);
            for(int c = 0; c < 24; c++){
                row.createCell(c + 1).setCellValue(cuenta[c]);
                totales[c] += cuenta[c];
            }
        }
        Row rowTotales = sheetContCI.createRow(++fila);
        rowTotales.createCell(0).setCellValue("Totales");
        for(int c = 0; c < 24; c++){
            rowTotales.createCell(c + 1).setCellValue(totales[c]);
        }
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
        temporalesPorLinea.computeIfAbsent(operador.getLinea(), k -> new int[9])[tipo]++;
        emitir("", operador.getLexema(), izquierdo.getLexema(), derecho.getLexema(), temporal.getLexema());
        return temporal;
    }
}
