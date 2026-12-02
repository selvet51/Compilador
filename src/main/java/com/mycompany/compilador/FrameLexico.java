package com.mycompany.compilador;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.ExecutionException;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.KeyStroke;
import javax.swing.JTextField;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;
import javax.swing.undo.UndoManager;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.TransferHandler;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class FrameLexico extends JFrame implements ActionListener {

    private static final Font FUENTE_TABLA = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    // Colores del tema oscuro.
    private static final Color FILA_PAR = new Color(43, 45, 48);
    private static final Color FILA_IMPAR = new Color(50, 53, 57);
    private static final Color FONDO_EDITOR = new Color(30, 31, 34);
    private static final Color TEXTO_EDITOR = new Color(222, 222, 222);
    private static final Color TEXTO_TENUE = new Color(140, 144, 150);
    private static final String[] TIPOS_ERROR = {"Léxico", "Sintáxis", "Ámbitos", "Semántica 1", "Semántica 2", "Semántica 3"};
    private static final Border MARGEN_CELDA = BorderFactory.createEmptyBorder(0, 6, 0, 6);
    /** Color de fondo de las filas de errores por tipo: {par, impar}. */
    private static final Map<String, Color[]> COLORES_ERROR = new HashMap<>();

    static {
        colorError("Léxico", new Color(84, 44, 46));
        colorError("Sintáxis", new Color(84, 62, 34));
        colorError("Ámbitos", new Color(36, 56, 86));
        colorError("Semántica 1", new Color(64, 44, 84));
        colorError("Semántica 2", new Color(36, 70, 48));
        colorError("Semántica 3", new Color(80, 72, 32));
    }

    /** Las filas impares un poco más claras para que se distingan entre sí. */
    private static void colorError(String tipo, Color base) {
        Color impar = new Color(Math.min(base.getRed() + 10, 255), Math.min(base.getGreen() + 10, 255), Math.min(base.getBlue() + 10, 255));
        COLORES_ERROR.put(tipo, new Color[]{base, impar});
    }

    JPanel panelPrincipal;

    JButton botonArchivo, botonCompilar, botonGuardar, botonAbrir;

    // Último Excel generado o guardado: es el que abre el botón "Abrir Excel".
    File ultimoExcel = null;

    JTextArea textArea;

    DefaultTableModel modeloTokens, modeloErrores;
    JTable tablaTokens, tablaErrores;
    TitledBorder bordeTokens, bordeErrores;

    JScrollPane scrollCodigo;

    File file = null;

    // Título de la ventana sin el nombre del archivo cargado.
    String tituloBase;

    NumerosDeLinea numeros;
    final UndoManager deshacer = new UndoManager();
    // Barra de búsqueda (Ctrl+F)
    JPanel barraBuscar;
    JTextField campoBuscar;
    JLabel avisoBuscar;
    // Barra de estado
    JLabel estadoArchivo, estadoCursor, estadoCompilacion;
    // Resaltado de las líneas con error
    final List<Object> marcasError = new ArrayList<>();
    private static final Color FONDO_LINEA_ERROR = new Color(255, 70, 70, 50);
    /** Color de acento de cada tipo de error en el resumen (mismo orden que TIPOS_ERROR). */
    private static final Color[] ACENTO_ERROR = {new Color(239, 83, 80), new Color(255, 167, 38), new Color(66, 165, 245),
        new Color(186, 104, 200), new Color(102, 187, 106), new Color(255, 213, 79)};
    private static final String[] NOMBRE_SECCION = {"Léxico", "Sintaxis", "Ámbito", "Semántica 1",
        "Semántica 2 (reglas)", "Semántica 3 (funciones)"};

    Lexico analizador;

    public FrameLexico(String title) {

        this.setTitle(title);
        tituloBase = title;
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setResizable(true);
        this.setSize(1300, 750);

        analizador = new Lexico();
        precalentar();

        panelPrincipal = new JPanel(new BorderLayout());

        JPanel panelCodigo = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("Editor de Código");
        JPanel norteCodigo = new JPanel(new BorderLayout());
        norteCodigo.add(titulo, BorderLayout.NORTH);
        norteCodigo.add(crearBarraBuscar(), BorderLayout.SOUTH);
        panelCodigo.add(norteCodigo, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setEditable(true);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        textArea.setBackground(FONDO_EDITOR);
        textArea.setForeground(TEXTO_EDITOR);
        textArea.setCaretColor(Color.WHITE);
        textArea.setMargin(new java.awt.Insets(2, 6, 2, 6));
        textArea.setTabSize(4);
        textArea.getDocument().addUndoableEditListener(e -> deshacer.addEdit(e.getEdit()));
        textArea.addCaretListener(e -> actualizarCursor());

        scrollCodigo = new JScrollPane(
                textArea,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS
        );

        numeros = new NumerosDeLinea(textArea);
        scrollCodigo.setRowHeaderView(numeros);

        panelCodigo.add(scrollCodigo, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();

        botonArchivo = new JButton("Escoger Archivo");
        botonArchivo.addActionListener(this);

        botonCompilar = new JButton("Compilar");
        botonCompilar.addActionListener(this);

        botonGuardar = new JButton("Guardar Excel");
        botonGuardar.addActionListener(this);
        botonGuardar.setEnabled(false); // hasta que se compile por primera vez

        panelBotones.add(botonArchivo);
        panelBotones.add(botonCompilar);
        botonAbrir = new JButton("Abrir Excel");
        botonAbrir.addActionListener(this);
        botonAbrir.setEnabled(false); // hasta que se compile por primera vez

        panelBotones.add(botonGuardar);
        panelBotones.add(botonAbrir);

        panelCodigo.add(panelBotones, BorderLayout.SOUTH);

        // TOKENS
        modeloTokens = crearModelo("Token", "Lexema", "Línea");
        tablaTokens = crearTabla(modeloTokens);
        tablaTokens.getColumnModel().getColumn(0).setPreferredWidth(70);
        tablaTokens.getColumnModel().getColumn(1).setPreferredWidth(220);
        tablaTokens.getColumnModel().getColumn(2).setPreferredWidth(60);
        bordeTokens = BorderFactory.createTitledBorder("Tokens (0)");
        JScrollPane scrollTokens = new JScrollPane(tablaTokens);
        scrollTokens.setBorder(bordeTokens);

        // ERRORES
        modeloErrores = crearModelo("Error", "Descripción", "Lexema", "Línea", "Tipo");
        tablaErrores = crearTabla(modeloErrores);
        tablaErrores.setDefaultRenderer(Object.class, new RendererErrores());
        tablaErrores.getColumnModel().getColumn(0).setPreferredWidth(55);
        tablaErrores.getColumnModel().getColumn(1).setPreferredWidth(330);
        tablaErrores.getColumnModel().getColumn(2).setPreferredWidth(110);
        tablaErrores.getColumnModel().getColumn(3).setPreferredWidth(50);
        tablaErrores.getColumnModel().getColumn(4).setPreferredWidth(85);
        bordeErrores = BorderFactory.createTitledBorder("Errores (0)");
        JScrollPane scrollErrores = new JScrollPane(tablaErrores);
        scrollErrores.setBorder(bordeErrores);

        JSplitPane panelResultados = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTokens, scrollErrores);
        panelResultados.setResizeWeight(0.5);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                panelCodigo,
                panelResultados
        );

        splitPane.setDividerLocation(600);

        panelPrincipal.add(splitPane, BorderLayout.CENTER);
        panelPrincipal.add(crearBarraEstado(), BorderLayout.SOUTH);

        irALineaConDobleClic(tablaTokens, 2);
        irALineaConDobleClic(tablaErrores, 3);
        instalarAtajos();

        // Arrastrar un archivo a la ventana lo carga en el editor (como el botón "Escoger Archivo").
        for (JComponent componente : new JComponent[]{textArea, panelPrincipal, tablaTokens, tablaErrores,
                scrollTokens, scrollErrores, scrollCodigo}) {
            componente.setTransferHandler(new ArrastrarArchivo(componente.getTransferHandler()));
        }

        this.add(panelPrincipal);

        this.setVisible(true);
        panelResultados.setDividerLocation(0.5);
    }

    /** Modelo de tabla con esas columnas, sin celdas editables. */
    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    /** Tabla de resultados: fuente legible, encabezado en negrita y filas alternadas. */
    private static JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(FUENTE_TABLA);
        tabla.setRowHeight(22);
        tabla.getTableHeader().setFont(FUENTE_TABLA.deriveFont(Font.BOLD));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(Object.class, new RendererFilas());
        return tabla;
    }

    /** Pinta las filas alternadas y muestra el texto completo de la celda como tooltip. */
    private static class RendererFilas extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            if (!seleccionada) {
                setBackground(colorFila(tabla, fila));
            }
            setToolTipText(valor == null ? null : valor.toString());
            setBorder(MARGEN_CELDA);
            return this;
        }

        protected Color colorFila(JTable tabla, int fila) {
            return fila % 2 == 0 ? FILA_PAR : FILA_IMPAR;
        }
    }

    /** En la tabla de errores cada fila lleva un color suave según su tipo. */
    private static class RendererErrores extends RendererFilas {
        @Override
        protected Color colorFila(JTable tabla, int fila) {
            Object tipo = tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), 4);
            Color[] colores = tipo == null ? null : COLORES_ERROR.get(tipo.toString());
            if (colores == null) {
                return super.colorFila(tabla, fila);
            }
            return colores[fila % 2];
        }
    }

    /** Abre la ventana nativa del sistema (en Windows, la del Explorador) para cargar un archivo de código. */
    private void escogerArchivo() {
        FileDialog dialogo = new FileDialog(this, "Escoger archivo", FileDialog.LOAD);
        dialogo.setVisible(true);
        if (dialogo.getFile() == null) {
            return; // cancelado
        }
        cargarArchivo(new File(dialogo.getDirectory(), dialogo.getFile()));
    }

    /** Pone el contenido del archivo en el editor (desde el botón o al arrastrarlo a la ventana). */
    private void cargarArchivo(File archivo) {
        // Se arma todo el texto y se pone de una vez (append por línea redibuja el editor cada vez).
        StringBuilder contenido = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String line;
            while ((line = br.readLine()) != null) {
                contenido.append(line).append('\n');
            }
            file = archivo;
            limpiarMarcasError();
            textArea.setText(contenido.toString());
            textArea.setCaretPosition(0);
            deshacer.discardAllEdits(); // no se puede "deshacer" la carga del archivo
            setTitle(tituloBase + " - " + archivo.getName());
            estadoArchivo.setText(archivo.getName());
            estadoCompilacion.setText(" ");
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo:\n" + ex.getMessage(),
                    "Escoger archivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Formato que usan los gestores de archivos de Linux al arrastrar (una URI file:// por línea). */
    private static final DataFlavor LISTA_URI = crearSabor("text/uri-list;class=java.lang.String");

    private static DataFlavor crearSabor(String tipo) {
        try {
            return new DataFlavor(tipo);
        } catch (ClassNotFoundException ex) {
            return null;
        }
    }

    /**
     * Acepta archivos arrastrados (desde el Explorador de Windows o un gestor de archivos) y carga el primero
     * en el editor. Todo lo demás (pegar, copiar o arrastrar texto) lo hace el TransferHandler que el
     * componente ya tenía.
     */
    private class ArrastrarArchivo extends TransferHandler {
        private final TransferHandler original;

        ArrastrarArchivo(TransferHandler original) {
            this.original = original;
        }

        private boolean sonArchivos(TransferSupport soporte) {
            return soporte.isDataFlavorSupported(DataFlavor.javaFileListFlavor)
                    || (LISTA_URI != null && soporte.isDataFlavorSupported(LISTA_URI));
        }

        @Override
        public boolean canImport(TransferSupport soporte) {
            if (sonArchivos(soporte)) {
                if (soporte.isDrop() && (soporte.getSourceDropActions() & COPY) == COPY) {
                    soporte.setDropAction(COPY);
                }
                return true;
            }
            return original != null && original.canImport(soporte);
        }

        @Override
        public boolean importData(TransferSupport soporte) {
            if (!sonArchivos(soporte)) {
                return original != null && original.importData(soporte);
            }
            try {
                List<File> archivos = archivos(soporte.getTransferable());
                if (archivos.isEmpty()) {
                    return false;
                }
                cargarArchivo(archivos.get(0));
                return true;
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        }

        @SuppressWarnings("unchecked")
        private List<File> archivos(Transferable datos) throws Exception {
            if (datos.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                return (List<File>) datos.getTransferData(DataFlavor.javaFileListFlavor);
            }
            List<File> archivos = new ArrayList<>();
            for (String linea : ((String) datos.getTransferData(LISTA_URI)).split("\\r?\\n")) {
                linea = linea.trim();
                if (!linea.isEmpty() && !linea.startsWith("#")) {
                    archivos.add(new File(new URI(linea)));
                }
            }
            return archivos;
        }

        // Copiar, cortar y arrastrar texto hacia afuera: igual que antes.
        @Override
        public int getSourceActions(JComponent c) {
            return original != null ? original.getSourceActions(c) : NONE;
        }

        @Override
        public void exportAsDrag(JComponent c, java.awt.event.InputEvent e, int accion) {
            if (original != null) {
                original.exportAsDrag(c, e, accion);
            }
        }

        @Override
        public void exportToClipboard(JComponent c, Clipboard portapapeles, int accion) {
            if (original != null) {
                original.exportToClipboard(c, portapapeles, accion);
            }
        }

        @Override
        public Icon getVisualRepresentation(Transferable t) {
            return original != null ? original.getVisualRepresentation(t) : null;
        }
    }

    /**
     * Abre la ventana nativa de "Guardar como" y copia ahí el Excel que se generó en la carpeta del
     * proyecto. Si se cancela, el Excel sigue solo en la carpeta del proyecto.
     */
    private void guardarExcel() {
        File generado = new File(Lexico.NOMBRE_EXCEL);
        if (!generado.exists()) {
            JOptionPane.showMessageDialog(this, "Primero compila el código para generar el Excel.",
                    "Guardar Excel", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FileDialog dialogo = new FileDialog(this, "Guardar Excel", FileDialog.SAVE);
        dialogo.setFile(Lexico.NOMBRE_EXCEL);
        dialogo.setVisible(true);
        if (dialogo.getFile() == null) {
            return; // cancelado
        }

        String nombre = dialogo.getFile();
        if (!nombre.toLowerCase().endsWith(".xlsx")) {
            nombre += ".xlsx";
        }
        guardarExcelEn(new File(dialogo.getDirectory(), nombre));
    }

    /** Copia el Excel generado a destino y avisa el resultado. */
    void guardarExcelEn(File destino) {
        try {
            File generado = new File(Lexico.NOMBRE_EXCEL).getAbsoluteFile();
            if (!generado.equals(destino.getAbsoluteFile())) {
                try (InputStream entrada = new FileInputStream(generado);
                        OutputStream salida = new FileOutputStream(destino)) {
                    entrada.transferTo(salida);
                }
            }
            ultimoExcel = destino.getAbsoluteFile();
            JOptionPane.showMessageDialog(this, "Excel guardado en:\n" + destino.getAbsolutePath(),
                    "Guardar Excel", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo guardar el Excel:\n" + ex.getMessage(),
                    "Guardar Excel", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Abre el último Excel (el guardado con "Guardar como" o, si no, el de la carpeta del proyecto) con el programa del sistema. */
    private void abrirExcel() {
        if (ultimoExcel == null || !ultimoExcel.exists()) {
            JOptionPane.showMessageDialog(this, "Primero compila el código para generar el Excel.",
                    "Abrir Excel", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                throw new IOException("El sistema no permite abrir archivos desde Java.");
            }
            Desktop.getDesktop().open(ultimoExcel);
        } catch (IOException | RuntimeException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo abrir el Excel:\n" + ex.getMessage()
                    + "\n\nEstá en: " + ultimoExcel.getAbsolutePath(), "Abrir Excel", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Carga en segundo plano las tablas del compilador y las clases de Apache POI, para que la
     * primera compilación no tenga que esperar a que se lean (es lo que más tarda la primera vez).
     */
    private static void precalentar() {
        Thread hilo = new Thread(() -> {
            try {
                Lexico.precalentar();
            } catch (Throwable ignorado) {
                // Solo es para ganar tiempo; si falla, se cargará al compilar.
            }
        }, "precalentar");
        hilo.setDaemon(true);
        hilo.setPriority(Thread.MIN_PRIORITY);
        hilo.start();
    }

    /**
     * Compila el código del editor en segundo plano (la ventana no se congela) y al terminar llena
     * las tablas, muestra el resumen de errores por sección y ofrece guardar el Excel.
     */
    private void compilar() {
        String texto = textArea.getText();
        botonCompilar.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        estadoCompilacion.setText("Compilando...");
        long inicio = System.nanoTime();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                analizador.consultar(texto);
                return null;
            }

            @Override
            protected void done() {
                botonCompilar.setEnabled(true);
                setCursor(Cursor.getDefaultCursor());

                Throwable fallo = null;
                try {
                    get();
                } catch (ExecutionException ex) {
                    fallo = ex.getCause();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return;
                }
                // Un IOException aquí es al escribir el Excel: el análisis sí terminó y se muestra.
                if (fallo != null && !(fallo instanceof IOException)) {
                    estadoCompilacion.setText("No se pudo compilar");
                    fallo.printStackTrace();
                    JOptionPane.showMessageDialog(FrameLexico.this, "No se pudo compilar:\n" + fallo.getMessage(),
                            "Compilar", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int[] porTipo = mostrarResultados();
                marcarLineasConError();
                int total = analizador.getListaErrores().size();
                estadoCompilacion.setText(String.format("Compilado en %.1f s: %s", (System.nanoTime() - inicio) / 1e9,
                        total == 0 ? "sin errores" : total + (total == 1 ? " error" : " errores")));
                mostrarResumen(porTipo);

                if (fallo != null) {
                    JOptionPane.showMessageDialog(FrameLexico.this, "No se pudo escribir el Excel (¿está abierto en otro programa?):\n"
                            + fallo.getMessage(), "Compilar", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ultimoExcel = new File(Lexico.NOMBRE_EXCEL).getAbsoluteFile();
                botonGuardar.setEnabled(true);
                botonAbrir.setEnabled(true);
                guardarExcel();
            }
        }.execute();
    }

    /** Llena las tablas de tokens y errores y sus títulos; regresa cuántos errores hay de cada tipo. */
    private int[] mostrarResultados() {
        List<Token> tokens = analizador.getListaTokens();
        List<Error> errores = analizador.getListaErrores();

        Vector<Vector<Object>> filasTokens = new Vector<>(tokens.size());
        for (Token token : tokens) {
            filasTokens.add(fila(token.getNumeroToken(), token.getLexema(), token.getLinea()));
        }
        llenar(modeloTokens, filasTokens);

        int[] porTipo = new int[TIPOS_ERROR.length];
        Vector<Vector<Object>> filasErrores = new Vector<>(errores.size());
        for (Error error : errores) {
            filasErrores.add(fila(error.getNumeroError(), error.getDescripcion(), error.getLexema(),
                    error.getLinea(), error.getTipoError()));
            for (int i = 0; i < TIPOS_ERROR.length; i++) {
                if (TIPOS_ERROR[i].equals(error.getTipoError())) {
                    porTipo[i]++;
                }
            }
        }
        llenar(modeloErrores, filasErrores);

        bordeTokens.setTitle("Tokens (" + tokens.size() + ")");
        StringBuilder titulo = new StringBuilder("Errores (" + errores.size() + "):");
        for (int i = 0; i < TIPOS_ERROR.length; i++) {
            titulo.append(i == 0 ? "  " : "  ·  ").append(TIPOS_ERROR[i]).append(" ").append(porTipo[i]);
        }
        bordeErrores.setTitle(titulo.toString());
        repaint();
        return porTipo;
    }

    /**
     * El único mensaje de la compilación: un diálogo con el total grande y, debajo, los errores de cada
     * sección con su color. Enter o Esc lo cierran.
     */
    private void mostrarResumen(int[] porTipo) {
        int total = 0;
        for (int n : porTipo) {
            total += n;
        }
        JDialog dialogo = new JDialog(this, "Compilación terminada", true);
        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        // Encabezado: ícono + total
        Color acento = total == 0 ? new Color(102, 187, 106) : new Color(239, 83, 80);
        JLabel titulo = new JLabel(total == 0 ? "Sin errores" : total + (total == 1 ? " error encontrado" : " errores encontrados"));
        titulo.setIcon(new IconoResultado(total == 0, acento));
        titulo.setIconTextGap(12);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        titulo.setForeground(acento);
        JPanel encabezado = new JPanel(new BorderLayout(0, 4));
        encabezado.add(titulo, BorderLayout.NORTH);
        String detalle = analizador.isSintaxisDetenida()
                ? "El análisis sintáctico se detuvo antes de llegar al final del programa."
                : (file != null ? file.getName() + " · " : "") + analizador.getListaTokens().size() + " tokens analizados";
        JLabel subtitulo = new JLabel(detalle);
        subtitulo.setFont(subtitulo.getFont().deriveFont(13f));
        subtitulo.setForeground(analizador.isSintaxisDetenida() ? new Color(255, 167, 38) : TEXTO_TENUE);
        encabezado.add(subtitulo, BorderLayout.SOUTH);
        contenido.add(encabezado, BorderLayout.NORTH);

        // Una fila por sección: punto de color, nombre y cantidad
        JPanel filas = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        filas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(70, 73, 78)),
                BorderFactory.createEmptyBorder(10, 2, 10, 2)));
        Font fuenteFila = titulo.getFont().deriveFont(Font.PLAIN, 15f);
        for (int i = 0; i < TIPOS_ERROR.length; i++) {
            JPanel fila = new JPanel(new BorderLayout(10, 0));
            JLabel nombre = new JLabel(NOMBRE_SECCION[i]);
            nombre.setIcon(new PuntoColor(porTipo[i] > 0 ? ACENTO_ERROR[i] : new Color(80, 83, 88)));
            nombre.setIconTextGap(10);
            nombre.setFont(fuenteFila);
            JLabel cantidad = new JLabel(String.valueOf(porTipo[i]));
            cantidad.setFont(fuenteFila.deriveFont(Font.BOLD));
            cantidad.setForeground(porTipo[i] > 0 ? ACENTO_ERROR[i] : TEXTO_TENUE);
            if (porTipo[i] == 0) {
                nombre.setForeground(TEXTO_TENUE);
            }
            fila.add(nombre, BorderLayout.WEST);
            fila.add(cantidad, BorderLayout.EAST);
            filas.add(fila);
        }
        contenido.add(filas, BorderLayout.CENTER);

        JButton aceptar = new JButton("Aceptar");
        aceptar.setFont(aceptar.getFont().deriveFont(14f));
        aceptar.addActionListener(e -> dialogo.dispose());
        JPanel botones = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        botones.add(aceptar);
        contenido.add(botones, BorderLayout.SOUTH);

        dialogo.getRootPane().setDefaultButton(aceptar);
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.setContentPane(contenido);
        dialogo.pack();
        dialogo.setMinimumSize(new java.awt.Dimension(400, dialogo.getHeight()));
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    /** Círculo con una palomita (sin errores) o un signo de admiración (con errores). */
    private static class IconoResultado implements Icon {
        private final boolean exito;
        private final Color color;

        IconoResultado(boolean exito, Color color) {
            this.exito = exito;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, 30, 30);
            g2.setColor(new Color(30, 31, 34));
            g2.setStroke(new java.awt.BasicStroke(3.2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            if (exito) {
                g2.drawPolyline(new int[]{x + 8, x + 13, x + 22}, new int[]{y + 15, y + 21, y + 10}, 3);
            } else {
                g2.drawLine(x + 15, y + 8, x + 15, y + 17);
                g2.fillOval(x + 13, y + 21, 4, 4);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 30;
        }

        @Override
        public int getIconHeight() {
            return 30;
        }
    }

    /** Punto de color para cada sección del resumen. */
    private static class PuntoColor implements Icon {
        private final Color color;

        PuntoColor(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 1, 10, 10);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 10;
        }

        @Override
        public int getIconHeight() {
            return 12;
        }
    }

    private static Vector<Object> fila(Object... valores) {
        Vector<Object> fila = new Vector<>(valores.length);
        for (Object valor : valores) {
            fila.add(valor);
        }
        return fila;
    }

    /** Reemplaza todas las filas del modelo con un solo aviso a la tabla (addRow avisa por cada fila). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void llenar(DefaultTableModel modelo, Vector<Vector<Object>> filas) {
        modelo.setRowCount(0);
        if (filas.isEmpty()) {
            return;
        }
        ((Vector) modelo.getDataVector()).addAll(filas);
        modelo.fireTableRowsInserted(0, filas.size() - 1);
    }

    // ===================== Usabilidad del editor =====================

    /** Barra de búsqueda (Ctrl+F): oculta hasta que se pide. */
    private JPanel crearBarraBuscar() {
        barraBuscar = new JPanel();
        barraBuscar.setLayout(new BoxLayout(barraBuscar, BoxLayout.X_AXIS));
        barraBuscar.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        campoBuscar = new JTextField(18);
        JButton anterior = new JButton("Anterior");
        JButton siguiente = new JButton("Siguiente");
        JButton cerrar = new JButton("x");
        avisoBuscar = new JLabel(" ");
        avisoBuscar.setForeground(new Color(255, 120, 120));
        anterior.addActionListener(e -> buscar(false));
        siguiente.addActionListener(e -> buscar(true));
        cerrar.addActionListener(e -> cerrarBuscar());
        cerrar.setToolTipText("Cerrar (Esc)");
        campoBuscar.addActionListener(e -> buscar((e.getModifiers() & ActionEvent.SHIFT_MASK) == 0));
        campoBuscar.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        campoBuscar.getActionMap().put("cerrar", accion(this::cerrarBuscar));
        barraBuscar.add(new JLabel("Buscar: "));
        barraBuscar.add(campoBuscar);
        barraBuscar.add(Box.createHorizontalStrut(4));
        barraBuscar.add(anterior);
        barraBuscar.add(siguiente);
        barraBuscar.add(Box.createHorizontalStrut(6));
        barraBuscar.add(avisoBuscar);
        barraBuscar.add(Box.createHorizontalGlue());
        barraBuscar.add(cerrar);
        barraBuscar.setVisible(false);
        return barraBuscar;
    }

    private void abrirBuscar() {
        barraBuscar.setVisible(true);
        String seleccion = textArea.getSelectedText();
        if (seleccion != null && !seleccion.contains("\n")) {
            campoBuscar.setText(seleccion);
        }
        campoBuscar.selectAll();
        campoBuscar.requestFocusInWindow();
        revalidate();
    }

    private void cerrarBuscar() {
        barraBuscar.setVisible(false);
        avisoBuscar.setText(" ");
        textArea.requestFocusInWindow();
        revalidate();
    }

    /** Busca el texto (sin distinguir mayúsculas) hacia adelante o hacia atrás, dando la vuelta al llegar al extremo. */
    private void buscar(boolean adelante) {
        String buscado = campoBuscar.getText().toLowerCase();
        if (buscado.isEmpty()) {
            return;
        }
        String texto = textArea.getText().toLowerCase();
        int pos;
        if (adelante) {
            pos = texto.indexOf(buscado, textArea.getSelectionEnd());
            if (pos < 0) {
                pos = texto.indexOf(buscado);
            }
        } else {
            pos = texto.lastIndexOf(buscado, textArea.getSelectionStart() - 1);
            if (pos < 0) {
                pos = texto.lastIndexOf(buscado);
            }
        }
        if (pos < 0) {
            avisoBuscar.setText("No se encontró");
            return;
        }
        avisoBuscar.setText(" ");
        seleccionarYMostrar(pos, pos + buscado.length());
    }

    /** Selecciona ese rango del editor, lo hace visible y mantiene la selección pintada aunque el foco esté en otro lado. */
    private void seleccionarYMostrar(int desde, int hasta) {
        textArea.select(desde, hasta);
        textArea.getCaret().setSelectionVisible(true);
        try {
            Rectangle2D r = textArea.modelToView2D(desde);
            if (r != null) {
                Rectangle visible = r.getBounds();
                visible.height *= 3; // un poco de contexto debajo
                textArea.scrollRectToVisible(visible);
            }
        } catch (BadLocationException ignorado) {
            // posición inválida: no se mueve la vista
        }
    }

    /** Lleva el cursor a esa línea (desde 1) y la selecciona completa. */
    private void irALinea(int linea) {
        Element raiz = textArea.getDocument().getDefaultRootElement();
        if (linea < 1 || linea > raiz.getElementCount()) {
            return;
        }
        Element elemento = raiz.getElement(linea - 1);
        int fin = Math.min(elemento.getEndOffset() - 1, textArea.getDocument().getLength());
        textArea.requestFocusInWindow();
        seleccionarYMostrar(elemento.getStartOffset(), fin);
    }

    /** Doble clic en una fila de la tabla: el editor salta a la línea de esa fila. */
    private void irALineaConDobleClic(JTable tabla, int columnaLinea) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) {
                    return;
                }
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila < 0) {
                    return;
                }
                Object valor = tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), columnaLinea);
                if (valor instanceof Number) {
                    irALinea(((Number) valor).intValue());
                }
            }
        });
    }

    /** Pinta las líneas con error en el editor y en los números de línea; el tooltip del número las describe. */
    private void marcarLineasConError() {
        limpiarMarcasError();
        Map<Integer, StringBuilder> porLinea = new TreeMap<>();
        for (Error error : analizador.getListaErrores()) {
            porLinea.computeIfAbsent(error.getLinea(), k -> new StringBuilder())
                    .append(porLinea.get(error.getLinea()).length() == 0 ? "" : "<br>")
                    .append(error.getNumeroError()).append(" (").append(error.getTipoError()).append("): ")
                    .append(html(error.getDescripcion())).append(" [").append(html(error.getLexema())).append(']');
        }
        Element raiz = textArea.getDocument().getDefaultRootElement();
        Map<Integer, String> tooltips = new TreeMap<>();
        Highlighter.HighlightPainter pintor = new PintorLinea();
        for (Map.Entry<Integer, StringBuilder> entrada : porLinea.entrySet()) {
            int linea = entrada.getKey();
            if (linea < 1 || linea > raiz.getElementCount()) {
                continue;
            }
            tooltips.put(linea, "<html>" + entrada.getValue() + "</html>");
            int inicio = raiz.getElement(linea - 1).getStartOffset();
            try {
                marcasError.add(textArea.getHighlighter().addHighlight(inicio, inicio, pintor));
            } catch (BadLocationException ignorado) {
                // la línea ya no existe
            }
        }
        numeros.setErrores(tooltips);
    }

    private void limpiarMarcasError() {
        for (Object marca : marcasError) {
            textArea.getHighlighter().removeHighlight(marca);
        }
        marcasError.clear();
        if (numeros != null) {
            numeros.setErrores(java.util.Collections.emptyMap());
        }
    }

    private static String html(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", " ");
    }

    /** Fondo rojo claro de todo el ancho para la línea donde está la marca (translúcido: deja ver la selección). */
    private static class PintorLinea implements Highlighter.HighlightPainter {
        @Override
        public void paint(Graphics g, int p0, int p1, Shape limites, JTextComponent c) {
            try {
                Rectangle2D r = c.modelToView2D(p0);
                if (r != null) {
                    g.setColor(FONDO_LINEA_ERROR);
                    g.fillRect(0, (int) r.getY(), c.getWidth(), (int) r.getHeight());
                }
            } catch (BadLocationException ignorado) {
                // la línea ya no existe
            }
        }
    }

    /** Barra de estado: archivo, posición del cursor y resultado de la última compilación. */
    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout(20, 0));
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(70, 73, 78)),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        estadoArchivo = new JLabel("Sin archivo");
        estadoCursor = new JLabel("Lín 1, Col 1");
        estadoCompilacion = new JLabel(" ");
        barra.add(estadoArchivo, BorderLayout.WEST);
        barra.add(estadoCursor, BorderLayout.CENTER);
        barra.add(estadoCompilacion, BorderLayout.EAST);
        return barra;
    }

    private void actualizarCursor() {
        if (estadoCursor == null) {
            return;
        }
        int pos = textArea.getCaretPosition();
        Element raiz = textArea.getDocument().getDefaultRootElement();
        int linea = raiz.getElementIndex(pos);
        int columna = pos - raiz.getElement(linea).getStartOffset();
        estadoCursor.setText("Lín " + (linea + 1) + ", Col " + (columna + 1));
    }

    /** Deshacer/Rehacer en el editor y Ctrl+F en toda la ventana. */
    private void instalarAtajos() {
        int ctrl = java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        textArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ctrl), "deshacer");
        textArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ctrl), "rehacer");
        textArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ctrl | java.awt.event.InputEvent.SHIFT_DOWN_MASK), "rehacer");
        textArea.getActionMap().put("deshacer", accion(() -> {
            if (deshacer.canUndo()) {
                deshacer.undo();
            }
        }));
        textArea.getActionMap().put("rehacer", accion(() -> {
            if (deshacer.canRedo()) {
                deshacer.redo();
            }
        }));
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F, ctrl), "buscar");
        getRootPane().getActionMap().put("buscar", accion(this::abrirBuscar));
    }

    private static AbstractAction accion(Runnable r) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == botonArchivo) {
            escogerArchivo();
        }

        if (e.getSource() == botonCompilar) {
            compilar();
        }

        if (e.getSource() == botonAbrir) {
            abrirExcel();
        }

        if (e.getSource() == botonGuardar) {
            guardarExcel();
        }
    }
}
