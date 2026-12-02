package com.mycompany.compilador;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Copia la tabla de símbolos a MySQL.
 *
 * Antes cada consulta abría una conexión nueva durante el análisis, y eso era lo más lento del
 * compilador. Ahora el análisis usa TablaSimbolos (en memoria) y al final se guarda todo aquí con
 * una sola conexión, en una transacción y en segundo plano, para no hacer esperar a la ventana.
 *
 * @author goops
 */
public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/A23130417?connectTimeout=3000&rewriteBatchedStatements=true";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "root";

    private static final String INSERTAR = "INSERT INTO simbolos(id, tipo, clase, ambito, tamaño_arreglo, "
            + "dimension_arreglo, numero_parametros, pertenece_funcion, linea) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    /**
     * Amplía las columnas de texto si la tabla se creó con un script viejo (VARCHAR(50) y VARCHAR(20)): sin esto,
     * un id de más de 50 caracteres haría fallar todo el guardado. Es idempotente; se intenta una vez por ejecución.
     */
    private static final String AMPLIAR = "ALTER TABLE simbolos MODIFY id VARCHAR(255) NOT NULL, "
            + "MODIFY tamaño_arreglo VARCHAR(255), MODIFY pertenece_funcion VARCHAR(255)";
    private static boolean columnasAmpliadas;

    /** Un solo hilo: los guardados se hacen en orden. El hilo termina solo cuando no hay trabajo. */
    private static final ExecutorService GUARDADO = new ThreadPoolExecutor(0, 1, 1, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(), tarea -> {
                Thread hilo = new Thread(tarea, "guardar-simbolos");
                hilo.setDaemon(false);
                return hilo;
            });

    /** Guarda una copia de los símbolos en segundo plano (borra los anteriores, como borrarTodo). */
    public static void guardarEnSegundoPlano(List<Simbolo> simbolos) {
        List<Simbolo> copia = new ArrayList<>(simbolos);
        GUARDADO.execute(() -> guardar(copia));
    }

    /** Reemplaza el contenido de la tabla simbolos por estos símbolos, en una sola transacción. */
    public static void guardar(List<Simbolo> simbolos) {
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA)) {
            if (!columnasAmpliadas) {
                columnasAmpliadas = true;
                try (Statement ampliar = conn.createStatement()) {
                    ampliar.execute(AMPLIAR);
                } catch (SQLException e) {
                    System.err.println("No se pudieron ampliar las columnas de la tabla simbolos: " + e.getMessage());
                }
            }
            conn.setAutoCommit(false);
            try (CallableStatement borrar = conn.prepareCall("{CALL borrarTodo()}");
                    PreparedStatement insertar = conn.prepareStatement(INSERTAR)) {
                borrar.execute();
                for (Simbolo s : simbolos) {
                    insertar.setString(1, s.getId());
                    insertar.setString(2, s.getTipo());
                    insertar.setString(3, s.getClase());
                    insertar.setInt(4, s.getAmbito());
                    insertar.setString(5, s.getTamaño_arreglo());
                    setEntero(insertar, 6, s.getDimensionArregloBD());
                    setEntero(insertar, 7, s.getNumeroParametrosBD());
                    insertar.setString(8, s.getPertenece_funcion());
                    insertar.setInt(9, s.getLinea());
                    insertar.addBatch();
                }
                insertar.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("No se pudo guardar la tabla de símbolos en MySQL: " + e.getMessage());
        }
    }

    private static void setEntero(PreparedStatement sentencia, int indice, Integer valor) throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, Types.INTEGER);
        } else {
            sentencia.setInt(indice, valor);
        }
    }
}
