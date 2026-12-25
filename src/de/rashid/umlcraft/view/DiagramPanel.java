package de.rashid.umlcraft.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.model.UmlRelation;

public class DiagramPanel extends JPanel {

    private static final int GRID_SIZE = 20;
    private static final int MIN_BOX_WIDTH = 160;
    private static final int LINE_HEIGHT = 18;
    private static final int PADDING = 8;

    private Diagram diagram;
    private String selectedClassId;
    private String selectedRelationId;
    private String pendingSourceClassId; // Startklasse beim 2-Klick-Verbinden

    public DiagramPanel(Diagram diagram) {
        this.diagram = diagram;
        setBackground(Color.WHITE);
    }

    public void setDiagram(Diagram diagram) {
        this.diagram = diagram;
        this.selectedClassId = null;
        this.selectedRelationId = null;
        this.pendingSourceClassId = null;
        repaint();
    }

    public void setSelectedClassId(String selectedClassId) {
        this.selectedClassId = selectedClassId;
        repaint();
    }

    public void setSelectedRelationId(String selectedRelationId) {
        this.selectedRelationId = selectedRelationId;
        repaint();
    }

    public void setPendingSourceClassId(String pendingSourceClassId) {
        this.pendingSourceClassId = pendingSourceClassId;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g2);

        if (diagram == null) {
            return;
        }
        // Erst Klassenboxen zeichnen
        for (UmlClass umlClass : diagram.getClasses()) {
            boolean selected = umlClass.getId().equals(selectedClassId);
            boolean pending = umlClass.getId().equals(pendingSourceClassId);
            drawClassBox(g2, umlClass, selected, pending);
        }
        // Danach Beziehungen bis an den Rand der Boxen zeichnen
        for (UmlRelation rel : diagram.getRelations()) {
            boolean selected = rel.getId().equals(selectedRelationId);
            drawRelation(g2, rel, selected);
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

    private void drawClassBox(Graphics2D g2, UmlClass c, boolean selected, boolean pending) {
        Rectangle bounds = getClassBounds(c, g2);
        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;

        int headerH = LINE_HEIGHT + PADDING;
        int attrCount = Math.max(1, c.getAttributes().size());
        int attrH = attrCount * LINE_HEIGHT + PADDING;

        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, w, h);
        g2.setColor(pending ? new Color(255, 243, 205) : new Color(235, 243, 250));
        g2.fillRect(x, y, w, headerH);

        if (pending) {
            g2.setColor(new Color(217, 119, 6)); // Orange für gewählte Startklasse
            g2.setStroke(new BasicStroke(2.5f));
        } else {
            g2.setColor(selected ? new Color(31, 78, 121) : new Color(80, 95, 110));
            g2.setStroke(new BasicStroke(selected ? 2.5f : 1.2f));
        }
        g2.drawRect(x, y, w, h);

        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(x, y + headerH, x + w, y + headerH);
        g2.drawLine(x, y + headerH + attrH, x + w, y + headerH + attrH);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fmBold = g2.getFontMetrics();
        int nameX = x + (w - fmBold.stringWidth(c.getName())) / 2;
        g2.drawString(c.getName(), nameX, y + LINE_HEIGHT);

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

    private void drawRelation(Graphics2D g2, UmlRelation rel, boolean selected) {
        UmlClass source = diagram.findClassById(rel.getSourceClassId());
        UmlClass target = diagram.findClassById(rel.getTargetClassId());
        if (source == null || target == null) {
            return;
        }

        Rectangle srcBox = getClassBounds(source, g2);
        Rectangle tgtBox = getClassBounds(target, g2);
        Point p1 = getBorderPoint(srcBox, tgtBox.getCenterX(), tgtBox.getCenterY());
        Point p2 = getBorderPoint(tgtBox, srcBox.getCenterX(), srcBox.getCenterY());

        g2.setColor(selected ? new Color(31, 78, 121) : new Color(55, 65, 81));
        g2.setStroke(new BasicStroke(selected ? 2.8f : 1.6f));
        g2.drawLine(p1.x, p1.y, p2.x, p2.y);

        // Bei Vererbung: leeres weißes UML-Dreieck an der Zielklasse
        if (rel.getType() == RelationType.INHERITANCE) {
            drawInheritanceTriangle(g2, p1, p2, selected);
        }

        // Beschriftung & Multiplizitäten
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(Color.BLACK);
        if (!rel.getLabel().isEmpty()) {
            int midX = (p1.x + p2.x) / 2;
            int midY = (p1.y + p2.y) / 2 - 6;
            g2.drawString(rel.getLabel(), midX, midY);
        }
        if (!rel.getSourceMultiplicity().isEmpty()) {
            int sx = (int) (p1.x + (p2.x - p1.x) * 0.15);
            int sy = (int) (p1.y + (p2.y - p1.y) * 0.15) - 6;
            g2.drawString(rel.getSourceMultiplicity(), sx, sy);
        }
        if (!rel.getTargetMultiplicity().isEmpty()) {
            int tx = (int) (p1.x + (p2.x - p1.x) * 0.85);
            int ty = (int) (p1.y + (p2.y - p1.y) * 0.85) - 6;
            g2.drawString(rel.getTargetMultiplicity(), tx, ty);
        }
    }

    private void drawInheritanceTriangle(Graphics2D g2, Point from, Point tip, boolean selected) {
        double angle = Math.atan2(tip.y - from.y, tip.x - from.x);
        int size = 14;
        int x1 = (int) (tip.x - size * Math.cos(angle - Math.PI / 6));
        int y1 = (int) (tip.y - size * Math.sin(angle - Math.PI / 6));
        int x2 = (int) (tip.x - size * Math.cos(angle + Math.PI / 6));
        int y2 = (int) (tip.y - size * Math.sin(angle + Math.PI / 6));

        Polygon triangle = new Polygon(
                new int[] { tip.x, x1, x2 },
                new int[] { tip.y, y1, y2 },
                3);
        g2.setColor(Color.WHITE);
        g2.fillPolygon(triangle);
        g2.setColor(selected ? new Color(31, 78, 121) : new Color(55, 65, 81));
        g2.setStroke(new BasicStroke(selected ? 2.2f : 1.6f));
        g2.drawPolygon(triangle);
    }

    // Berechnet den Schnittpunkt der Linie auf dem Rand der Klassenbox
    private Point getBorderPoint(Rectangle box, double toX, double toY) {
        double cx = box.getCenterX();
        double cy = box.getCenterY();
        double dx = toX - cx;
        double dy = toY - cy;
        if (dx == 0 && dy == 0) {
            return new Point((int) cx, (int) cy);
        }
        double scaleX = (dx != 0) ? (box.width / 2.0) / Math.abs(dx) : Double.MAX_VALUE;
        double scaleY = (dy != 0) ? (box.height / 2.0) / Math.abs(dy) : Double.MAX_VALUE;
        double scale = Math.min(scaleX, scaleY);
        return new Point((int) (cx + dx * scale), (int) (cy + dy * scale));
    }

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

    // Findet eine Beziehung, wenn der Mausklick max. 8 Pixel von der Linie entfernt ist
    public UmlRelation findRelationAt(int mouseX, int mouseY) {
        Graphics g = getGraphics();
        if (diagram == null || g == null) {
            return null;
        }
        for (int i = diagram.getRelations().size() - 1; i >= 0; i--) {
            UmlRelation rel = diagram.getRelations().get(i);
            UmlClass source = diagram.findClassById(rel.getSourceClassId());
            UmlClass target = diagram.findClassById(rel.getTargetClassId());
            if (source == null || target == null) {
                continue;
            }
            Rectangle srcBox = getClassBounds(source, g);
            Rectangle tgtBox = getClassBounds(target, g);
            Point p1 = getBorderPoint(srcBox, tgtBox.getCenterX(), tgtBox.getCenterY());
            Point p2 = getBorderPoint(tgtBox, srcBox.getCenterX(), srcBox.getCenterY());
            if (Line2D.ptSegDist(p1.x, p1.y, p2.x, p2.y, mouseX, mouseY) <= 8.0) {
                return rel;
            }
        }
        return null;
    }
    
    /** Zeichnet das Diagramm sauber (ohne Raster und ohne Auswahlrahmen) in ein Bild. */
    public BufferedImage renderDiagramImage() {
        int width = Math.max(getWidth(), 800);
        int height = Math.max(getHeight(), 600);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Weißer Hintergrund (ohne Raster)
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        if (diagram != null) {
            for (UmlClass umlClass : diagram.getClasses()) {
                drawClassBox(g2, umlClass, false, false);
            }
            for (UmlRelation rel : diagram.getRelations()) {
                drawRelation(g2, rel, false);
            }
        }
        g2.dispose();
        return image;
    }
}