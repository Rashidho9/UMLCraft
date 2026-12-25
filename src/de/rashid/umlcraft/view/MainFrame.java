package de.rashid.umlcraft.view;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.JToolBar;

import de.rashid.umlcraft.controller.EditorController;
import de.rashid.umlcraft.controller.EditorMode;
import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.model.UmlRelation;

public class MainFrame extends JFrame {

    private final JLabel statusLabel;
    private final EditorController controller;

    public MainFrame() {
        super("UMLCraft v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Datenmodell + Zeichenfläche (CENTER) anlegen
        Diagram diagram = new Diagram("Shop");
        UmlClass kunde = new UmlClass("Kunde", 80, 80);
        kunde.addAttribute("- id: int");
        kunde.addAttribute("- name: String");
        kunde.addMethod("+ getName(): String");
        diagram.addClass(kunde);

        UmlClass bestellung = new UmlClass("Bestellung", 340, 120);
        bestellung.addAttribute("- nummer: String");
        bestellung.addMethod("+ berechnen(): double");
        diagram.addClass(bestellung);
        
        UmlRelation sampleRel = new UmlRelation(kunde.getId(), bestellung.getId(), RelationType.ASSOCIATION);
        sampleRel.setSourceMultiplicity("1");
        sampleRel.setTargetMultiplicity("0..*");
        sampleRel.setLabel("tätigt");
        diagram.addRelation(sampleRel);

        DiagramPanel diagramPanel = new DiagramPanel(diagram);
        add(diagramPanel, BorderLayout.CENTER);

        // 2. Statusleiste (SOUTH) anlegen
        statusLabel = new JLabel("Modus: Auswahl  |  0 Klassen, 0 Beziehungen");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(statusLabel, BorderLayout.SOUTH);

        // 3. Controller erst starten, wenn Panel und StatusLabel existieren!
        controller = new EditorController(diagram, diagramPanel, statusLabel::setText);

        // 4. NORTH & WEST hinzufügen (jetzt ist controller garantiert nicht null)
        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);
        add(createToolPalette(), BorderLayout.WEST);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(new JMenu("Datei"));
        menuBar.add(new JMenu("Bearbeiten"));
        menuBar.add(new JMenu("Hilfe"));
        return menuBar;
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.add(new JButton("Neu"));
        toolBar.add(new JButton("Öffnen"));
        toolBar.add(new JButton("Speichern"));
        toolBar.addSeparator();
        
        JButton editBtn = new JButton("Bearbeiten");
        editBtn.addActionListener(e -> controller.editSelectedClass());
        toolBar.add(editBtn);

        JButton deleteBtn = new JButton("Löschen");
        deleteBtn.addActionListener(e -> controller.deleteSelectedClass());
        toolBar.add(deleteBtn);
        
        return toolBar;
    }

    private JPanel createToolPalette() {
        JPanel palette = new JPanel();
        palette.setLayout(new BoxLayout(palette, BoxLayout.Y_AXIS));
        palette.setPreferredSize(new Dimension(170, 0));
        palette.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        palette.add(new JLabel("Werkzeuge"));
        palette.add(Box.createVerticalStrut(8));

        JButton selectBtn = new JButton("Auswahl");
        selectBtn.addActionListener(e -> controller.setMode(EditorMode.SELECT));
        palette.add(selectBtn);

        palette.add(Box.createVerticalStrut(12));
        palette.add(new JLabel("Elemente"));
        palette.add(Box.createVerticalStrut(4));

        JButton classBtn = new JButton("Klasse");
        classBtn.addActionListener(e -> controller.setMode(EditorMode.ADD_CLASS));
        palette.add(classBtn);

        palette.add(Box.createVerticalStrut(12));
        palette.add(new JLabel("Verbindungen"));
        palette.add(Box.createVerticalStrut(4));

        JButton assocBtn = new JButton("Assoziation");
        assocBtn.addActionListener(e -> controller.setMode(EditorMode.ADD_ASSOCIATION));
        palette.add(assocBtn);

        palette.add(Box.createVerticalStrut(4));

        JButton inheritBtn = new JButton("Vererbung");
        inheritBtn.addActionListener(e -> controller.setMode(EditorMode.ADD_INHERITANCE));
        palette.add(inheritBtn);

        return palette;
    }
}