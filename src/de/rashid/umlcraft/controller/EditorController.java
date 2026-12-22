package de.rashid.umlcraft.controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.view.DiagramPanel;
import de.rashid.umlcraft.view.ClassEditDialog;


public class EditorController {

    private final Diagram diagram;
    private final DiagramPanel diagramPanel;
    private final Consumer<String> statusUpdater;

    private EditorMode mode = EditorMode.SELECT;
    private String selectedClassId;
    
    private UmlClass draggingClass;
    private int dragOffsetX;
    private int dragOffsetY;

    public EditorController(Diagram diagram, DiagramPanel diagramPanel,
                            Consumer<String> statusUpdater) {
        this.diagram = diagram;
        this.diagramPanel = diagramPanel;
        this.statusUpdater = statusUpdater;

        // Mausklicks auf der Zeichenfläche an den Controller weiterleiten
        this.diagramPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleCanvasClick(e.getX(), e.getY());
                if (mode == EditorMode.SELECT && e.getClickCount() == 2 && selectedClassId != null) {
                    draggingClass = null;
                    editSelectedClass();
                }
            }
        });
        
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleCanvasClick(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingClass == null) {
                    return;
                }
                // Verhindert, dass die Box über den linken/oberen Rand rutscht
                int newX = Math.max(0, e.getX() - dragOffsetX);
                int newY = Math.max(0, e.getY() - dragOffsetY);
                draggingClass.setPosition(newX, newY);
                diagramPanel.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggingClass = null; // Box loslassen
            }
        };
        this.diagramPanel.addMouseListener(mouseHandler);
        this.diagramPanel.addMouseMotionListener(mouseHandler);

        updateStatus();
    }

    public void setMode(EditorMode mode) {
        this.mode = mode;
        updateStatus();
    }

    private void handleCanvasClick(int x, int y) {
        if (mode == EditorMode.ADD_CLASS) {
            createClassAt(x, y);
        } else if (mode == EditorMode.SELECT) {
            selectClassAt(x, y);
        }
        // Assoziation & Vererbung bauen wir in Sprint 3 (Vorgang I) ein
    }

    private void createClassAt(int x, int y) {
        String name = JOptionPane.showInputDialog(diagramPanel, "Klassenname:");
        if (name == null || name.isBlank()) {
            return; // Abgebrochen oder leer -> nichts anlegen
        }
        UmlClass newClass = new UmlClass(name, x, y);
        diagram.addClass(newClass);
        selectedClassId = newClass.getId();
        diagramPanel.setSelectedClassId(selectedClassId);
        // Nach dem Erstellen automatisch zurück in den Auswahl-Modus
        setMode(EditorMode.SELECT);
    }

    private void selectClassAt(int x, int y) {
        UmlClass hit = diagramPanel.findClassAt(x, y);
        selectedClassId = (hit == null) ? null : hit.getId();
        if (hit != null) {
            draggingClass = hit;
            dragOffsetX = x - hit.getX(); // Abstand Maus -> linke Kante der Box
            dragOffsetY = y - hit.getY(); // Abstand Maus -> obere Kante der Box
        }
        diagramPanel.setSelectedClassId(selectedClassId);
        updateStatus();
    }

    public void updateStatus() {
        String text = String.format("Modus: %s  |  %d Klassen, %d Beziehungen",
                mode.getLabel(),
                diagram.getClasses().size(),
                diagram.getRelations().size());
        statusUpdater.accept(text);
    }
    
    public void editSelectedClass() {
        if (selectedClassId == null) {
            statusUpdater.accept("Bitte zuerst eine Klasse auswählen.");
            return;
        }
        UmlClass selected = diagram.findClassById(selectedClassId);
        if (selected == null) {
            return;
        }
        ClassEditDialog dialog = new ClassEditDialog(
                SwingUtilities.getWindowAncestor(diagramPanel), selected);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            diagramPanel.repaint();
            updateStatus();
        }
    }

    public void deleteSelectedClass() {
        if (selectedClassId == null) {
            statusUpdater.accept("Bitte zuerst eine Klasse auswählen.");
            return;
        }
        UmlClass selected = diagram.findClassById(selectedClassId);
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                diagramPanel,
                "Klasse „" + selected.getName() + "“ wirklich löschen?",
                "Klasse löschen",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            diagram.removeClass(selectedClassId); // nutzt dein Kaskadenlöschen!
            selectedClassId = null;
            diagramPanel.setSelectedClassId(null);
            updateStatus();
        }
    }
}