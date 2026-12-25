package de.rashid.umlcraft.controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.model.UmlRelation;
import de.rashid.umlcraft.view.ClassEditDialog;
import de.rashid.umlcraft.view.DiagramPanel;
import de.rashid.umlcraft.view.RelationEditDialog;

public class EditorController {

    private final Diagram diagram;
    private final DiagramPanel diagramPanel;
    private final Consumer<String> statusUpdater;

    private EditorMode mode = EditorMode.SELECT;
    private String selectedClassId;
    private String selectedRelationId;
    private String pendingSourceClassId; // Merkt sich Klick 1 (Startklasse)

    private UmlClass draggingClass;
    private int dragOffsetX;
    private int dragOffsetY;

    public EditorController(Diagram diagram, DiagramPanel diagramPanel,
                            Consumer<String> statusUpdater) {
        this.diagram = diagram;
        this.diagramPanel = diagramPanel;
        this.statusUpdater = statusUpdater;

        // Genau EIN MouseAdapter für Klicks, Doppelklick und Drag & Drop
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleCanvasClick(e.getX(), e.getY());
                if (mode == EditorMode.SELECT && e.getClickCount() == 2
                        && (selectedClassId != null || selectedRelationId != null)) {
                    draggingClass = null;
                    editSelectedClass();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingClass == null) {
                    return;
                }
                int newX = Math.max(0, e.getX() - dragOffsetX);
                int newY = Math.max(0, e.getY() - dragOffsetY);
                draggingClass.setPosition(newX, newY);
                diagramPanel.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggingClass = null;
            }
        };
        this.diagramPanel.addMouseListener(mouseHandler);
        this.diagramPanel.addMouseMotionListener(mouseHandler);

        updateStatus();
    }

    public void setMode(EditorMode mode) {
        this.mode = mode;
        this.pendingSourceClassId = null;
        diagramPanel.setPendingSourceClassId(null);
        updateStatus();
    }

    private void handleCanvasClick(int x, int y) {
        if (mode == EditorMode.ADD_CLASS) {
            createClassAt(x, y);
        } else if (mode == EditorMode.ADD_ASSOCIATION) {
            handleRelationClick(x, y, RelationType.ASSOCIATION);
        } else if (mode == EditorMode.ADD_INHERITANCE) {
            handleRelationClick(x, y, RelationType.INHERITANCE);
        } else if (mode == EditorMode.SELECT) {
            selectElementAt(x, y);
        }
    }

    private void createClassAt(int x, int y) {
        String name = JOptionPane.showInputDialog(diagramPanel, "Klassenname:");
        if (name == null || name.isBlank()) {
            return;
        }
        UmlClass newClass = new UmlClass(name, x, y);
        diagram.addClass(newClass);
        selectedClassId = newClass.getId();
        diagramPanel.setSelectedClassId(selectedClassId);
        setMode(EditorMode.SELECT);
    }

    private void handleRelationClick(int x, int y, RelationType type) {
        UmlClass hit = diagramPanel.findClassAt(x, y);

        if (hit == null) {
            pendingSourceClassId = null;
            diagramPanel.setPendingSourceClassId(null);
            statusUpdater.accept("Ungültig: Bitte eine Klasse anklicken.");
            return;
        }

        if (pendingSourceClassId == null) {
            pendingSourceClassId = hit.getId();
            diagramPanel.setPendingSourceClassId(pendingSourceClassId);
            statusUpdater.accept("Startklasse „" + hit.getName() + "“ gewählt – jetzt Zielklasse anklicken.");
            return;
        }

        if (pendingSourceClassId.equals(hit.getId())) {
            pendingSourceClassId = null;
            diagramPanel.setPendingSourceClassId(null);
            statusUpdater.accept("Ungültig: Start- und Zielklasse müssen verschieden sein.");
            return;
        }

        UmlRelation relation = new UmlRelation(pendingSourceClassId, hit.getId(), type);
        diagram.addRelation(relation);
        selectedClassId = null;
        selectedRelationId = relation.getId();
        diagramPanel.setSelectedClassId(null);
        diagramPanel.setSelectedRelationId(selectedRelationId);
        setMode(EditorMode.SELECT);
    }

    private void selectElementAt(int x, int y) {
        UmlClass hitClass = diagramPanel.findClassAt(x, y);
        if (hitClass != null) {
            selectedClassId = hitClass.getId();
            selectedRelationId = null;
            draggingClass = hitClass;
            dragOffsetX = x - hitClass.getX();
            dragOffsetY = y - hitClass.getY();
        } else {
            UmlRelation hitRel = diagramPanel.findRelationAt(x, y);
            selectedClassId = null;
            selectedRelationId = (hitRel == null) ? null : hitRel.getId();
            draggingClass = null;
        }
        diagramPanel.setSelectedClassId(selectedClassId);
        diagramPanel.setSelectedRelationId(selectedRelationId);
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
        if (selectedClassId != null) {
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
            return;
        }
        if (selectedRelationId != null) {
            UmlRelation rel = findRelationById(selectedRelationId);
            if (rel == null) {
                return;
            }
            RelationEditDialog dialog = new RelationEditDialog(
                    SwingUtilities.getWindowAncestor(diagramPanel), rel);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                diagramPanel.repaint();
                updateStatus();
            }
            return;
        }
        statusUpdater.accept("Bitte zuerst eine Klasse oder Beziehung auswählen.");
    }

    public void deleteSelectedClass() {
        if (selectedClassId != null) {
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
                diagram.removeClass(selectedClassId);
                selectedClassId = null;
                diagramPanel.setSelectedClassId(null);
                updateStatus();
            }
            return;
        }
        if (selectedRelationId != null) {
            int choice = JOptionPane.showConfirmDialog(
                    diagramPanel,
                    "Ausgewählte Beziehung wirklich löschen?",
                    "Beziehung löschen",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                diagram.removeRelation(selectedRelationId);
                selectedRelationId = null;
                diagramPanel.setSelectedRelationId(null);
                updateStatus();
            }
            return;
        }
        statusUpdater.accept("Bitte zuerst eine Klasse oder Beziehung auswählen.");
    }

    private UmlRelation findRelationById(String relationId) {
        for (UmlRelation r : diagram.getRelations()) {
            if (r.getId().equals(relationId)) {
                return r;
            }
        }
        return null;
    }
}