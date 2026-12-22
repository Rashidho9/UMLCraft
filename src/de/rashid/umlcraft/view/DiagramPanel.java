package de.rashid.umlcraft.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.UmlClass;

public class DiagramPanel extends JPanel {

    private static final int GRID_SIZE = 20;
    private static final int MIN_BOX_WIDTH = 160;
    private static final int LINE_HEIGHT = 18;
    private static final int PADDING = 8;

    private Diagram diagram;
    private String selectedClassId;

    public DiagramPanel(Diagram diagram) {
        this.diagram = diagram;
        setBackground(Color.WHITE);
    }

    public void setDiagram(Diagram diagram) {
        this.diagram = diagram;
        this.selectedClassId = null;
        repaint(); // Zeichenfläche neu zeichnen
    }

    public void setSelectedClassId(String selectedClassId) {
        this.selectedClassId = selectedClassId;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Löscht den alten Frame sauber
        Graphics2D g2 = (Graphics2D) g;
        // Kantenglättung (anti-aliasing) für saubere Schrift und Linien
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2);

        if (diagram == null) {
            return;
        }
        for (UmlClass umlClass : diagram.getClasses()) {
            boolean selected = umlClass.getId().equals(selectedClassId);
            drawClassBox(g2, umlClass, selected);
        }
    }

    private void drawGrid(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 242));
        for (int x = 0; x < getWidth(); x += GRID_SIZE) {
            g2.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += GRID_SIZE) {
            g2.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawClassBox(Graphics2D g2, UmlClass c, boolean selected) {
        Rectangle bounds = getClassBounds(c, g2);
        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;

        int headerH = LINE_HEIGHT + PADDING;
        int attrCount = Math.max(1, c.getAttributes().size());
        int attrH = attrCount * LINE_HEIGHT + PADDING;

        // Hintergrund & Kopfbereich
        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, w, h);
        g2.setColor(new Color(235, 243, 250)); // Hellblau wie in der Doku
        g2.fillRect(x, y, w, headerH);

        // Rahmen (dicker und dunkelblau, wenn ausgewählt)
        g2.setColor(selected ? new Color(31, 78, 121) : new Color(80, 95, 110));
        g2.setStroke(new BasicStroke(selected ? 2.5f : 1.2f));
        g2.drawRect(x, y, w, h);

        // Trennlinien zwischen Name, Attributen und Methoden
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(x, y + headerH, x + w, y + headerH);
        g2.drawLine(x, y + headerH + attrH, x + w, y + headerH + attrH);

        // Klassenname (fett, mittig)
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fmBold = g2.getFontMetrics();
        int nameX = x + (w - fmBold.stringWidth(c.getName())) / 2;
        g2.drawString(c.getName(), nameX, y + LINE_HEIGHT);

        // Attribute und Methoden
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int textY = y + headerH + LINE_HEIGHT - 2;
        for (String attr : c.getAttributes()) {
            g2.drawString(attr, x + PADDING, textY);
            textY += LINE_HEIGHT;
        }

        textY = y + headerH + attrH + LINE_HEIGHT - 2;
        for (String method : c.getMethods()) {
            g2.drawString(method, x + PADDING, textY);
            textY += LINE_HEIGHT;
        }
    }

    // Berechnet Position und Größe einer Klassenbox (später auch für Mausklicks nützlich!)
    public Rectangle getClassBounds(UmlClass c, Graphics g) {
        FontMetrics fmBold = g.getFontMetrics(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fmPlain = g.getFontMetrics(new Font("SansSerif", Font.PLAIN, 12));

        int width = Math.max(MIN_BOX_WIDTH, fmBold.stringWidth(c.getName()) + PADDING * 4);
        for (String attr : c.getAttributes()) {
            width = Math.max(width, fmPlain.stringWidth(attr) + PADDING * 2);
        }
        for (String method : c.getMethods()) {
            width = Math.max(width, fmPlain.stringWidth(method) + PADDING * 2);
        }

        int headerH = LINE_HEIGHT + PADDING;
        int attrH = Math.max(1, c.getAttributes().size()) * LINE_HEIGHT + PADDING;
        int methodH = Math.max(1, c.getMethods().size()) * LINE_HEIGHT + PADDING;
        int height = headerH + attrH + methodH;

        return new Rectangle(c.getX(), c.getY(), width, height);
    }

    // Sucht von oben nach unten (zuletzt gezeichnete Box liegt ganz vorn)
    public UmlClass findClassAt(int mouseX, int mouseY) {
        Graphics g = getGraphics();
        if (diagram == null || g == null) {
            return null;
        }
        for (int i = diagram.getClasses().size() - 1; i >= 0; i--) {
            UmlClass c = diagram.getClasses().get(i);
            if (getClassBounds(c, g).contains(mouseX, mouseY)) {
                return c;
            }
        }
        return null;
    }
}