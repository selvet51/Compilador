package com.mycompany.compilador;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.Collections;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;

/**
 * Números de línea del editor. Pinta solo las líneas visibles y calcula la posición de cada una a partir del
 * propio editor, así siempre quedan alineados (sin límite de líneas y con cualquier fuente). Las líneas con
 * error se pintan en rojo; la línea del cursor, en negrita.
 */
public class NumerosDeLinea extends JComponent {

    private static final Color FONDO = new Color(37, 38, 42);
    private static final Color TEXTO = new Color(110, 115, 122);
    private static final Color FONDO_ERROR = new Color(105, 42, 44);
    private static final Color TEXTO_ERROR = new Color(255, 140, 140);
    private static final Color TEXTO_CURSOR = new Color(210, 210, 210);
    private static final int MARGEN = 6;

    private final JTextArea editor;
    /** Línea (desde 1) → descripción de sus errores, para pintarlas y para el tooltip. */
    private Map<Integer, String> errores = Collections.emptyMap();
    private int digitos = 0;

    public NumerosDeLinea(JTextArea editor) {
        this.editor = editor;
        setFont(editor.getFont());
        setOpaque(true);
        setToolTipText(""); // activa los tooltips (el texto lo da getToolTipText(MouseEvent))
        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actualizar(); }
            public void removeUpdate(DocumentEvent e) { actualizar(); }
            public void changedUpdate(DocumentEvent e) { actualizar(); }
        });
        editor.addCaretListener(e -> repaint());
        editor.addPropertyChangeListener("font", e -> {
            setFont(editor.getFont());
            digitos = 0;
            actualizar();
        });
        actualizar();
    }

    /** Marca las líneas con error (vacío para quitar las marcas). */
    public void setErrores(Map<Integer, String> errores) {
        this.errores = errores;
        repaint();
    }

    /** Recalcula el ancho cuando cambia la cantidad de dígitos de la última línea, y repinta. */
    private void actualizar() {
        int lineas = editor.getDocument().getDefaultRootElement().getElementCount();
        int nuevos = Math.max(2, String.valueOf(lineas).length());
        if (nuevos != digitos) {
            digitos = nuevos;
            revalidate();
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int ancho = MARGEN * 2 + fm.charWidth('0') * digitos;
        return new Dimension(ancho, editor.getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Rectangle area = g.getClipBounds();
        g2.setColor(FONDO);
        g2.fillRect(area.x, area.y, area.width, area.height);

        Element raiz = editor.getDocument().getDefaultRootElement();
        int primera = raiz.getElementIndex(editor.viewToModel2D(new java.awt.Point(0, area.y)));
        int ultima = raiz.getElementIndex(editor.viewToModel2D(new java.awt.Point(0, area.y + area.height)));
        int lineaCursor = raiz.getElementIndex(editor.getCaretPosition());
        Font normal = getFont();
        Font negrita = normal.deriveFont(Font.BOLD);
        FontMetrics fm = g2.getFontMetrics(normal);

        for (int i = primera; i <= ultima; i++) {
            Rectangle2D r;
            try {
                r = editor.modelToView2D(raiz.getElement(i).getStartOffset());
            } catch (BadLocationException ex) {
                continue;
            }
            if (r == null) {
                continue;
            }
            int y = (int) r.getY();
            int alto = (int) r.getHeight();
            boolean conError = errores.containsKey(i + 1);
            if (conError) {
                g2.setColor(FONDO_ERROR);
                g2.fillRect(0, y, getWidth(), alto);
            }
            String numero = String.valueOf(i + 1);
            g2.setFont(i == lineaCursor ? negrita : normal);
            g2.setColor(conError ? TEXTO_ERROR : (i == lineaCursor ? TEXTO_CURSOR : TEXTO));
            int x = getWidth() - MARGEN - g2.getFontMetrics().stringWidth(numero);
            g2.drawString(numero, x, y + fm.getAscent());
        }
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int offset = editor.viewToModel2D(new java.awt.Point(0, e.getY()));
        int linea = editor.getDocument().getDefaultRootElement().getElementIndex(offset) + 1;
        return errores.get(linea);
    }
}
