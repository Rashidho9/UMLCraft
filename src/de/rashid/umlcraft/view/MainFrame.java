package de.rashid.umlcraft.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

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
        super("UMLCraft v1.0 – Beispiel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Datenmodell + Zeichenfläche (CENTER) anlegen
        Diagram diagram = createSampleDiagram();
        DiagramPanel diagramPanel = new DiagramPanel(diagram);
        add(diagramPanel, BorderLayout.CENTER);

        // 2. Statusleiste (SOUTH) anlegen
        statusLabel = new JLabel("Modus: Auswahl  |  0 Klassen, 0 Beziehungen");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(statusLabel, BorderLayout.SOUTH);

        // 3. Controller erst starten, wenn Panel und StatusLabel existieren
        controller = new EditorController(diagram, diagramPanel, statusLabel::setText);

        // 4. NORTH & WEST hinzufügen
        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);
        add(createToolPalette(), BorderLayout.WEST);
    }

    private Diagram createSampleDiagram() {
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

        UmlRelation sampleRel = new UmlRelation(
                kunde.getId(), bestellung.getId(), RelationType.ASSOCIATION);
        sampleRel.setSourceMultiplicity("1");
        sampleRel.setTargetMultiplicity("0..*");
        sampleRel.setLabel("tätigt");
        diagram.addRelation(sampleRel);
        return diagram;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menü: Datei
        JMenu fileMenu = new JMenu("Datei");

        JMenuItem newItem = new JMenuItem("Neu");
        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        newItem.addActionListener(e -> controller.newDiagram());
        fileMenu.add(newItem);

        JMenuItem openItem = new JMenuItem("Öffnen...");
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        openItem.addActionListener(e -> controller.openDiagram());
        fileMenu.add(openItem);

        JMenuItem saveItem = new JMenuItem("Speichern...");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> controller.saveDiagram());
        fileMenu.add(saveItem);
        
        JMenuItem exportPngItem = new JMenuItem("Als PNG exportieren...");
        exportPngItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK));
        exportPngItem.addActionListener(e -> controller.exportAsPng());
        fileMenu.add(exportPngItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Beenden");
        exitItem.addActionListener(e -> dispose());
        fileMenu.add(exitItem);

        // Menü: Bearbeiten
        JMenu editMenu = new JMenu("Bearbeiten");

        JMenuItem editItem = new JMenuItem("Auswahl bearbeiten");
        editItem.addActionListener(e -> controller.editSelectedClass());
        editMenu.add(editItem);

        JMenuItem deleteItem = new JMenuItem("Auswahl löschen");
        deleteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        deleteItem.addActionListener(e -> controller.deleteSelectedClass());
        editMenu.add(deleteItem);

        // Menü: Hilfe
        JMenu helpMenu = new JMenu("Hilfe");
        JMenuItem aboutItem = new JMenuItem("Über UMLCraft");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "UMLCraft v1.0 (MVP)\n"
                        + "Java 21 · Swing · MVC · JUnit 5 · JSON\n"
                        + "Entwickelt von Rashid Hosseini (IAL FIAE)",
                "Über UMLCraft",
                JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton newBtn = new JButton("Neu");
        newBtn.addActionListener(e -> controller.newDiagram());
        toolBar.add(newBtn);

        JButton openBtn = new JButton("Öffnen");
        openBtn.addActionListener(e -> controller.openDiagram());
        toolBar.add(openBtn);

        JButton saveBtn = new JButton("Speichern");
        saveBtn.addActionListener(e -> controller.saveDiagram());
        toolBar.add(saveBtn);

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