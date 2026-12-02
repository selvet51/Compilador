# Riesgos fuera de la lógica semántica

Situaciones que **ninguna prueba anterior cubría** y que pueden hacer fallar el compilador si vienen en el examen del profesor, del mismo estilo que el `\` dentro de las cadenas. Los casos 01 a 13, 19, 20 y 23 a 38 ya están corregidos (igual que Meza). En los casos 14 a 18, 21 y 22, a Meza le sale lo mismo que a nosotros, así que se dejaron así. Los demás todavía no se corrigen, porque primero hay que ver si los compañeros también los tienen.

Cada caso tiene su propio `.txt`. Cada archivo es un programa chico y correcto, salvo el caso que se prueba, y en el encabezado dice qué debería salir. Si un compilador truena o da algo raro con un archivo, la causa es ese caso.

> **Importante para los casos 14 a 17 y el 19:** se prueba cómo se **lee el archivo**, así que hay que **cargarlo** (con *Escoger archivo* o arrastrándolo a la ventana), no copiar y pegar el texto. Tampoco hay que abrirlos y volver a guardarlos con un editor, porque el editor puede cambiar justo lo que se prueba (la codificación, el BOM, los `\r\n` o el salto de línea final).

## Resumen (para llenar)

"Truena" = sale "No se pudo compilar", una excepción, o no se genera el Excel.

| # | Archivo | Mi compilador hoy | Meza | Francisco |
|---|---|---|---|---|
| 01 | `01_palabra_reservada_let.txt` | Corregido: 540 (ámbito) + 532 (sintaxis) | 545 (ámbito) + 530 (sintaxis) | |
| 02 | `02_operador_punto.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 03 | `03_operador_potencia.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 04 | `04_operador_diferente_menormayor.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 05 | `05_operador_igual_estricto.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 06 | `06_operador_diferente_estricto.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 07 | `07_asignacion_modulo.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 08 | `08_asignacion_and.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 09 | `09_asignacion_xor.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 10 | `10_asignacion_corrimiento_izq.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 11 | `11_asignacion_corrimiento_der.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 12 | `12_asignacion_corrimiento_der_sin_signo.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 13 | `13_operador_flecha.txt` | Corregido: 532 (sintaxis) y se detiene | `SYNTAX` (sintaxis) y se detiene | |
| 14 | `14_archivo_utf8_con_BOM.txt` | 1 error falso (500, línea 1) | Igual | |
| 15 | `15_archivo_ANSI_windows1252.txt` | Depende de la versión de Java (ver caso 15) | Igual | |
| 16 | `16_archivo_UTF8_sin_BOM.txt` | Depende de la versión de Java (ver caso 15) | Igual | |
| 17 | `17_saltos_de_linea_windows_CRLF.txt` | Bien (0 errores) | Igual | |
| 18 | `18_comentario_sin_cerrar_largo.txt` | **Truena** | Igual | |
| 19 | `19_cadena_con_barra_al_final_del_archivo.txt` | Corregido: 517 (sintaxis, línea 0) y después 501 (léxico, línea 16) | 544 (sintaxis, línea 0) y después 501 (léxico, línea 15) | |
| 20 | `20_caracter_raro_dentro_de_identificador.txt` | Corregido: solo 500 (léxico, `€`) y código intermedio completo | 500 (léxico, `€`) y código intermedio completo | |
| 21 | `21_falta_llave_final.txt` | Error en la línea 0 | Igual | |
| 22 | `22_comentario_sin_cerrar_al_final.txt` | 514 en la línea 16 (no existe) | Igual | |
| 23 | `23_mayusculas_y_acentos_en_ids.txt` | Corregido: distingue mayúsculas y acentos; solo 540 para `#DCONT` (línea 17) | 545 para `#DCONT` (línea 17) | |
| 24 | `24_identificador_de_mas_de_50_caracteres.txt` | Corregido: 0 errores (sin límite de largo) |  | |
| 25 | `25_if_condicion_incompleta.txt` | Corregido: 517, 517 (línea 15) y 543 `;` (línea 16) | 512, 512 (línea 15) y SYNTAX `;` (línea 16) | |
| 26 | `26_if_condicion_vacia.txt` | Corregido: 517, 517, 556 (línea 15) y 543 (línea 16) |  | |
| 27 | `27_while_condicion_incompleta.txt` | Corregido: 517, 517, 556 (línea 15) y 543 (línea 16) | 513, 513, 1012 (línea 15) y SYNTAX (línea 16) | |
| 28 | `28_while_condicion_vacia.txt` | Corregido: 517, 517, 556 (línea 15) y 543 (línea 16) |  | |
| 29 | `29_console_log_vacio.txt` | Corregido: 517, 517 (línea 15) y 543 (línea 16) |  | |
| 30 | `30_console_read_vacio.txt` | Corregido: 517, 517 (línea 15) y 543 (línea 16) | 512, 512 (línea 15) y SYNTAX (línea 16) | |
| 31 | `31_console_log_incompleto.txt` | Corregido: 517, 517 (línea 15) y 543 (línea 16) |  | |
| 32 | `32_case_sin_valor.txt` | Corregido: 517 (línea 16) y 543 `;` (línea 17) | 512 (línea 16) y SYNTAX `;` (línea 17) | |
| 33 | `33_return_vacio_en_funcion.txt` | Corregido: varios 517 y 543 (línea 21) |  | |
| 34 | `34_return_incompleto.txt` | Corregido: varios 517 y 543 (línea 20) |  | |
| 35 | `35_parametro_faltante_en_def.txt` | Corregido: 543 (línea 12) |  | |
| 36 | `36_concat_con_un_parametro.txt` | Corregido: 543 (línea 16) |  | |
| 37 | `37_negacion_sin_parentesis.txt` | Corregido: 543 (línea 16) |  | |
| 38 | `38_condicion_incompleta_despues_de_asignacion.txt` | Corregido: 517, 517 (línea 16) y 543 (línea 17), sin 555 |  | |
| 39 | `39_menos_unario_en_variable.txt` | 4 errores 519 (es de la gramática) | | |

---

## Casos 01 a 13: tokens que el léxico forma pero la gramática no tiene

**Qué pasa:** el analizador léxico reconoce estos lexemas y les da un número de token, pero la matriz sintáctica no tiene una columna para ese token:

| Token | Lexema |
|---|---|
| -68 | palabras reservadas sin token propio: `let`, `const`, `class`, `forEach`, `length`, `push`, `in`, `of`, `trim`, `split`, `map`, … |
| -8 | `.` |
| -16 | `**` |
| -26 | `<>` |
| -27 | `===` |
| -28 | `!==` |
| -38 | `%=` |
| -39 | `&=` |
| -40 | `^=` |
| -41 | `<<=` |
| -42 | `>>=` |
| -43 | `>>>=` |
| -44 | `=>` |

Cuando uno de ellos llegaba al sintáctico mientras en la pila había un no terminal, `Sintaxis.columnaDe` lanzaba `IllegalStateException`: *"No se pudo compilar: El token "let" (línea 18) no tiene columna en la matriz sintáctica."*. No se llenaban las tablas ni se generaba el Excel.

**Lo que hace Meza** (según sus Excel de las pruebas 1 y 2; Carlos confirmó que de la 2 a la 13 da lo mismo):
- **Prueba 1 (`let`):** no trata `let` como palabra reservada sino como un identificador sin prefijo (en Contadores lo cuenta como Registro). Da `545 Variable no declarada: 'let'` (ámbito) y `530 Se esperaba un operador… después del identificador` con lexema `#Dz` (sintaxis), y sigue analizando. En Semántica 1 queda `let -> 3`.
- **Pruebas 2 a 13 (operadores):** da un solo error, `SYNTAX`: *"No se esperaba '.' después de 'B1'"*, con el operador como lexema, y **detiene el análisis**: no analiza nada más, y el Cuadruplo se corta en ese punto.

**Corregido, siguiendo la misma lógica, con nuestro catálogo de errores:**
- **Léxico** (`Lexico.analizarLexico`): solo son palabras reservadas las que tienen token propio en el lenguaje. `let`, `const`, `class`, `length`, `push`, etc. ahora son identificadores sin prefijo (token -109), como cualquier otra palabra. Con la prueba 1 da 540 (ámbito, `let`) y 532 (sintaxis, `#Dz`) en la línea 18. Semántica 1, Ámbito y Cuadruplo quedan iguales que los de Meza.
- **Sintáctico** (`Sintaxis.analizarSintaxis`): si el token no tiene columna en la matriz, se reporta el error de sintaxis de la fila del no terminal que está en la pila y se detiene el análisis. Es el equivalente de "No se esperaba X después de (no terminal)"; cada fila de la matriz tiene un solo código de error. En las pruebas 2 a 13 sale 532, porque el operador llega después de un identificador. Semántica 1, Ámbito y Cuadruplo quedan iguales que los de Meza.

**Notas:**
- `**=` y `|=` no son un solo token: se leen como `**` + `=` y `|` + `=`.
- `**=` se comporta igual que `**`. `|=` da un error de sintaxis normal en el `=` (517) y el análisis sigue.

---

## Caso 14: archivo UTF-8 con BOM

**Qué pasa:** el Bloc de notas de Windows puede guardar "UTF-8 con BOM", es decir, 3 bytes invisibles (`EF BB BF`) al inicio del archivo. `FrameLexico.cargarArchivo` no los quita, y el léxico ve el carácter `\uFEFF` antes del primer comentario.

**Cómo se ve hoy:**
- Con Java 18 o más: 1 error léxico 500 en la línea 1, con lexema invisible.
- Con Java 17 o menos en Windows: 3 errores en la línea 1 (`ï`, `»`, `¿/`), más los del caso 16.

**Qué debería pasar:** 0 errores.

**Arreglo propuesto:** al cargar el archivo, quitar el BOM si está.

---

## Casos 15 y 16: codificación del archivo (ANSI contra UTF-8)

**Qué pasa:** `FrameLexico.cargarArchivo` lee con `new FileReader(archivo)`, que usa la codificación **por defecto del sistema**, y esta depende de la versión de Java:
- **Java 17 o menos en Windows:** windows-1252 (ANSI). Un `.txt` guardado en UTF-8 (lo normal hoy, y como están todas nuestras pruebas) convierte `¡` en `Â¡`.
- **Java 18 o más:** UTF-8. Un `.txt` guardado en ANSI convierte `¡` en `�`.

En cualquiera de los dos casos salen errores léxicos 500 falsos en cada línea con `¡`, `¿`, `ñ` o acentos fuera de cadenas y comentarios, y después errores de ámbito y de sintaxis derivados.

**Cómo se ve hoy:**

| Archivo | Java 18 o más (UTF-8) | Java 17 en Windows (ANSI) |
|---|---|---|
| 15 (guardado en ANSI) | 5 errores 500 (líneas 12, 17, 18, 20) | 0 errores |
| 16 (guardado en UTF-8) | 0 errores | 5 errores 500 (líneas 12, 17, 18, 20) |

Para saber cuál te aplica: en NetBeans, *Propiedades del proyecto → Build → Compile → Java Platform*. El `pom.xml` compila para Java 17, pero lo que importa es el JDK con el que se **ejecuta**.

**Qué debería pasar:** 0 errores con los dos archivos.

**Arreglo propuesto:** leer los bytes, intentar UTF-8 estricto y, si no es UTF-8 válido, leer como windows-1252.

---

## Caso 17: saltos de línea de Windows (CRLF)

**Qué pasa:** el archivo termina cada línea en `\r\n`. En mi compilador **está bien**, porque `readLine` quita el `\r` al cargar. Se incluye para ver a los compañeros: si un compilador lee el archivo de otra forma, puede ver un carácter no reconocido al final de cada línea.

**Riesgo menor que queda:** si un `\r` llega por otro camino (por ejemplo, al pegar texto de ciertos programas), `Lexico.analizarLexico` no lo reconoce y da un 500 "invisible". **Arreglo propuesto:** ignorar `\r` en el léxico.

---

## Caso 18: comentario sin cerrar en un programa largo

**Qué pasa:** el error 514 (comentario sin cerrar) lleva como lexema **todo** el comentario, es decir, todo el resto del archivo. Una celda de Excel no puede pasar de 32,767 caracteres, y Apache POI lanza `IllegalArgumentException` al escribirla, en `Lexico.consultar`, hoja *Errores*.

**Cómo se ve hoy:** *"No se pudo compilar: The maximum length of cell contents (text) is 32767 characters"*. No se muestran las tablas ni se genera el Excel. Con unas 500 líneas después del `/*` ya pasa.

**Qué debería pasar:** error 514 más el error de sintaxis por el programa incompleto, y el Excel generado.

**Arreglo propuesto:** recortar a 32,767 caracteres el texto de cualquier celda antes de escribirla (Tokens, Errores y las hojas de `Sintaxis`). Otra opción es que el lexema del 514 sea solo la primera línea del comentario.

**Mismo problema, caso menos probable:** una constante de cadena de más de 32,767 caracteres, por ejemplo una cadena muy larga partida en muchas líneas con `\`. Truena igual, en la hoja *Tokens*.

---

## Caso 19: cadena que termina en `\` al final del archivo

**Qué pasa:** el léxico agrega un `\n` al final de cada línea. Si la **última** línea del archivo termina en `\` dentro de una cadena, ese `\n` queda escapado: la cadena sigue abierta cuando se acaba el texto, y `Lexico.analizarLexico` no revisa ese caso.

**Cómo se ve hoy:** la cadena desaparece sin ningún error léxico. Solo sale el error de sintaxis 517 en la línea 0, porque el programa se acaba.

**Qué debería pasar:** error léxico 501 (cadena sin cerrar) en la última línea, más el de sintaxis.

**Arreglo propuesto:** al terminar el texto, si el estado sigue dentro de una cadena (55 o 57), reportar 501.

**Corregido (como Meza):** el 501 sale con el lexema de la cadena (`"esta cadena no se cierra \`) y se lista **después** del error de sintaxis, en el mismo orden que Meza. Cuenta en la columna Errores de Contadores. Meza lo pone en la línea 15; nosotros en la **16**, que es la línea real de la cadena. El código intermedio coincide con el de Meza (Metodo, `=#Dx 1`).

**Nota:** el archivo **no** tiene salto de línea al final, a propósito. Si lo abres y lo guardas con un editor que lo agregue, el caso cambia: con el salto de línea, el `\` lo escapa y el resultado es el mismo.

---

## Caso 20: carácter no reconocido dentro de un identificador

**Qué pasa:** en `#Dx€ = 5;` el `€` da error 500 (bien), pero `Lexico.analizarLexico` lo agrega al lexema que se estaba formando. El token queda como `#Dx€`, que no está declarado, y sale además un error de ámbito 540 que no debería.

**Cómo se ve hoy:** 500 (léxico, `#Dx€`) y 540 (ámbito, `#Dx€`).

**Qué debería pasar:** solo el 500, y el token `#Dx` en la hoja de tokens.

**Arreglo propuesto:** no agregar al lexema el carácter que provocó el 500.

**Corregido (como Meza):** el error 500 lleva solo el carácter (`€`), y el carácter no entra al lexema, así que el token queda `#Dx` y no sale el 540. Además, siguiendo a Meza, **un error léxico ya no corta el código intermedio**: el Cuadruplo sale completo hasta `FinMetodo` y Semántica 1 incluye `#Dx -> 5`. Si el error léxico rompe la sintaxis (por ejemplo `5 \ 2`), el corte lo hace el error de sintaxis.

---

## Casos 21 y 22: qué línea se reporta en errores al final del archivo

**No es un error de lógica**, pero se ve raro en el Excel y conviene ver qué hacen los compañeros antes de decidir.

**Caso 21 (falta la `}` final):** el error se detecta en el token de fin de archivo `$`, que tiene línea 0. Sale `521 | línea 0`. Lo lógico sería la última línea, la 12.

**Caso 22 (`/*` sin cerrar al final):** el 514 sale en la línea 16, que no existe (el archivo tiene 15). Lo lógico sería la línea donde se abre el comentario (la 14) o la última (la 15).

También el caso 19 da su error de sintaxis en la línea 0.

**Arreglo propuesto:** igualar lo que hagan los compañeros. Si no hay referencia, usar la línea del último token para `$`, y la línea donde se abrió el comentario para el 514.

---

## Caso 23: identificadores que solo difieren en mayúsculas o acentos

**Qué pasa:** la tabla de símbolos en MySQL compara los ids con la collation por defecto (`utf8mb4_0900_ai_ci`), que **no distingue mayúsculas ni acentos**. Para ella, `#Dcont`, `#DCont` y `#DCONT` son el mismo id, y `#Dnino` es igual a `#Dniño`. `TablaSimbolos` imita eso a propósito, para dar lo mismo que la base de datos.

**Cómo se ve hoy:** 542 (ya declarada) para `#DCont` y para `#Dniño` en la línea 13. `#DCONT = 2;` (línea 17) no da error.

**Qué debería pasar:** depende de lo que espere el profesor. Si los compañeros usan la misma base de datos con la collation por defecto, les saldrá igual. Si el profesor espera que se distingan, como en Java o C, esos 542 sobran y `#DCONT` debería ser "no declarada" (540).

**Arreglo propuesto, si hace falta:** en `TablaSimbolos.clave`, comparar el id tal cual, sin pasarlo a minúsculas ni quitar acentos. En la base de datos sería poner la columna `id` con una collation binaria (`utf8mb4_bin`).

**Corregido (como Meza):** Meza sí distingue mayúsculas y acentos. Ahora `TablaSimbolos.clave` compara el id tal cual: hay 4 ids en la tabla de símbolos, no sale ningún 542 y solo sale 540 para `#DCONT` en la línea 17. El código intermedio coincide con el de Meza (Metodo, `=#Dcont 1`). En MySQL la columna `id` no tiene índice único, así que guardar `#Dcont` y `#DCont` no da problema.

---

## Caso 24: identificador de más de 50 caracteres

**Qué pasa:** la columna `id` de la tabla de símbolos es `VARCHAR(50)`. En MySQL (modo estricto), insertar un id más largo hace fallar el procedimiento, y `TablaSimbolos` lo imita: `insertarVariable` regresa `false` y el id no se guarda, **sin ningún error**.

**Cómo se ve hoy:** la declaración del id de 51 caracteres (línea 13) se pierde en silencio, y al usarlo (línea 17) sale 540 "no declarada", que confunde.

**Qué debería pasar:** ningún error, o un error claro en la declaración.

**Arreglo propuesto:** ampliar la columna, por ejemplo a `VARCHAR(255)`, en el SQL y en `TablaSimbolos.MAX_ID`, o reportar un error en la declaración.

**Corregido:** `TablaSimbolos` ya no tiene límite de largo, y en `resources/23130417.sql` las columnas `id`, `tamaño_arreglo` y `pertenece_funcion` (y los parámetros de los procedimientos) son `VARCHAR(255)`. Si la base de datos ya existía con las columnas viejas, `ConexionDB` las amplía sola con un `ALTER TABLE` la primera vez que guarda. El caso da 0 errores, y la hoja de un arreglo de 7 dimensiones queda completa.

**Nota:** `pertenece_funcion` también es `VARCHAR(50)`, y `tamaño_arreglo` es `VARCHAR(20)`. Con un arreglo de muchas dimensiones, como `#DM[10,10,10,10,10,10,10]`, la hoja *Tabla de Símbolos* se queda con lo último que cupo: Tarr = `10, 10, 10, 10, 10` y DimArr = 5, en vez de 7. La semántica no se afecta (la revisión de índices usa otra estructura), pero la hoja queda mal.

---

## Casos 25 a 34 y 38: expresión incompleta o vacía (truena con `NullPointerException`)

> **Es el más peligroso de todos**, porque es justo el tipo de error de sintaxis que un profesor pone en un examen.

**Qué pasa:** cuando una expresión que no es una asignación queda incompleta o vacía, el sintáctico reporta el error y sigue, pero las acciones semánticas que cierran la expresión se ejecutan de todos modos. Esas acciones llaman a `Sintaxis.verificarAsignacion`, que usa `tokenAsignado`, la variable de la **última asignación**:
- **Si todavía no hubo ninguna asignación** en el programa, `tokenAsignado` es `null` y truena con `NullPointerException`.
- **Si ya hubo una**, no truena, pero vuelve a revisar esa asignación anterior con la expresión rota y reporta en ella un **555 falso** (caso 38).

Las expresiones afectadas son:

| Caso | Expresión | Ejemplo |
|---|---|---|
| 25 | condición de `if` incompleta | `if (#Dx > ) { ... }` |
| 26 | condición de `if` vacía | `if () { ... }` |
| 27 | condición de `while` incompleta | `while (#Dx + ) { ... }` |
| 28 | condición de `while` vacía | `while () { ... }` |
| 29 | `Console.log` vacío | `Console.log();` |
| 30 | `Console.read` vacío | `Console.read();` |
| 31 | argumento de `Console.log` incompleto | `Console.log(#Dx * );` |
| 32 | `case` sin valor | `case :` |
| 33 | `return` sin valor, en función o en procedimiento | `return ;` |
| 34 | `return` incompleto | `return #Dp * ;` |

En el 33 y el 34 la asignación nunca se ha hecho aún, porque las `def` van antes del `main`, así que **siempre truenan**.

**Cómo se ve hoy:**
- **Casos 25 a 34:** *"No se pudo compilar: Cannot invoke "Token.getNumeroToken()" because "this.tokenAsignado" is null"*. No se llenan las tablas ni se genera el Excel. En los casos 25 a 32 el caso va como primera instrucción de `main`, para que truene.
- **Caso 38:** el mismo `if (#Dx > )` del caso 25, pero después de `@c = "hola";`. Da 517, 517 y un **555 falso** en la línea de `@c = "hola";`.

**Qué debería pasar:** solo los errores de sintaxis de la línea marcada.

**Arreglo propuesto:** que `verificarAsignacion`, y en general el cierre de una expresión, solo se ejecute si la expresión que se cierra es de verdad una asignación. Por ejemplo, limpiar `tokenAsignado = null` al terminar cada asignación y no hacer nada si está en `null`. También se puede proteger cada acción semántica con un `try/catch`, para que un fallo en una acción no tire toda la compilación.

**Corregido (como Meza, con sus Excel de los casos 25, 27, 30 y 32):** la recuperación de errores salta el `)` y el `{` (517, igual que los 512/513 de Meza) y toma la instrucción de la línea siguiente como parte de la expresión. Por ejemplo, `if (#Dx > ) { #Dy = 3;` queda como `if (#Dx > #Dy = 3`. Ahora:
- **Asignación dentro de una expresión:** `#Dy = 3` se procesa como asignación a `#Dy` (cuádruplo `= #Dy 3`), y `#Dy` vuelve a la expresión de afuera como operando (`> #Dx #Dy TBoolean1`, `JF TBoolean1 if-E1`). Dentro de una condición o un case, igual que en Meza, no tiene fila en Semántica 1 ni regla 1020. Dentro de los argumentos de Console sí la tiene.
- **Error 543:** al llegar el `;` donde se esperaba `)` sale *"Se esperaba ')' pero se encontró ';'."* (el SYNTAX de Meza) y el análisis se detiene.
- **Corte del código intermedio:** como en Meza, los errores de sintaxis de los que el análisis se recupera (517, 533...) ya no lo cortan; lo cortan los de ámbito y semántica. En el 27, el 556 (el 1012 de Meza) lo corta antes del JF, igual que en Meza.
- **Hojas iguales a Meza** en los casos 25, 27, 30 y 32: Errores (con nuestro catálogo), Ámbito, Semántica 1, Semántica 2-Total, Cuadruplo y Cont-CI.

**Notas:**
- `do { } while ();` y `#Dx = ;` **no** truenan.
- La búsqueda automática encontró estos casos al quitar un número de un `return`, y al quitar el argumento de un `Console.log` de una de las pruebas de los compañeros.

---

## Casos 35 a 37: error de sintaxis que no se reporta (0 errores)

**Qué pasa:** cuando en la pila sintáctica hay un **terminal** y llega un token distinto, `Sintaxis.analizarSintaxis` hace el "error de fuerza bruta": marca el análisis como detenido y sale del ciclo, **sin agregar ningún error a la lista**.

**Cómo se ve hoy:** el resumen dice **0 errores**, solo con el aviso naranja "El análisis sintáctico se detuvo antes de llegar al final del programa". En el Excel, la hoja *Errores* queda vacía, y todo lo que está después de ese punto no se analiza. **Un programa con errores se ve como si estuviera bien.**

| Caso | Ejemplo |
|---|---|
| 35 | un parámetro faltante en la `def`: `def Proc( , ¡Lb)` |
| 36 | una predefinida con parámetros de menos: `concat(@c)` (también `STRLEN(@c, )`) |
| 37 | negación sin paréntesis: `¡f = !¡f;` |

En el 37, la gramática solo acepta el `!` con paréntesis, `!(¡f)`. Pasa lo mismo con `if (!¡f)`, con `¡g && !¡f`, con `~#Dx` y con `¡f = !;`.

**Qué debería pasar:** al menos un error de sintaxis en esa línea.

**Arreglo propuesto:** en el error de fuerza bruta, agregar un error de sintaxis antes de detenerse, con el token actual y su línea. Falta decidir qué número de error usar: el de la fila del terminal esperado, o uno genérico del catálogo, según lo que hagan los compañeros.

**Corregido (como Meza):** el error de fuerza bruta ahora agrega el error **543** (nuevo en el catálogo, tipo Sintáxis), con el token encontrado como lexema y la descripción *"Se esperaba 'X' pero se encontró 'Y'."*, igual que el SYNTAX de Meza.

---

## Caso 39: signo menos pegado a una variable

**Qué pasa:** en la gramática, el signo (`+` o `-`) solo puede ir antes de una **constante**, como `-5` (producciones 31 y 32 de `Sintaxis.PRODUCCIONES`). `#Dy = -#Dx;` y `#Dy = -(#Dx);` dan errores de sintaxis 519, en esa línea y en la siguiente.

**No es un error del programa sino de la gramática** (la matriz). Si los compañeros usan la misma gramática, les saldrá igual. Se incluye para confirmarlo: si a ellos no les da error, el profesor espera que sea válido.

---

## Otros detalles menores (sin archivo de prueba)

- **El lexema del error 501 incluye el salto de línea** con que termina la cadena: en el Excel, la celda se ve en dos renglones.
- **`resources/` se lee relativo a la carpeta desde donde se ejecuta.** Si se ejecuta el `.jar` desde otra carpeta, las matrices quedan vacías y falla con un mensaje poco claro. Desde NetBeans no pasa.
- **El botón "Abrir Excel" abre el Excel anterior** si la escritura del Excel nuevo falló, por ejemplo porque el anterior estaba abierto en Excel.

## Cómo se buscaron
1. Revisión del código fuera de la lógica semántica: léxico, recuperación del sintáctico, lectura de archivos, escritura del Excel e interfaz.
2. Búsqueda automática (*fuzzing*): se corrió el compilador unas 17,500 veces sobre variantes de todas las pruebas, propias y de los compañeros, para ver si alguna hacía tronar el compilador. Las variantes fueron:
   - el programa cortado en cada línea: 0 fallas;
   - quitando un token a la vez;
   - insertando operadores y palabras reservadas.
   
   Las fallas que salieron son las de los casos 01 a 13 y 25 a 34. Después, cada falla se probó a mano en todas las construcciones parecidas: condiciones, `Console`, `case`, `return`, predefinidas y operadores unarios.
3. Casos límite que **no** dieron problemas:
   - archivo vacío, solo espacios o solo comentarios;
   - constantes enormes;
   - una línea de 120,000 caracteres;
   - 300 `if` anidados y 2,000 paréntesis anidados;
   - una función con 500 parámetros;
   - 20,000 errores en un programa;
   - un emoji en un id: da dos 500 (uno por cada mitad del emoji) y un 540, igual que el caso 20.
