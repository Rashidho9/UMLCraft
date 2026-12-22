package de.rashid.umlcraft.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import de.rashid.umlcraft.model.UmlClass;

public class ClassEditDialog extends JDialog {

    private final UmlClass umlClass;
    private final JTextField nameField;
    private final JTextArea attributesArea;
    private final JTextArea methodsArea;
    private boolean confirmed = false;

    public ClassEditDialog(Window owner, UmlClass umlClass) {
        // Modal: blockiert das Hauptfenster, bis OK oder Abbrechen geklickt wird
        super(owner, "Klasse bearbeiten", ModalityType.APPLICATION_MODAL);
        this.umlClass = umlClass;

        nameField = new JTextField(umlClass.getName(), 25);
        attributesArea = new JTextArea(String.join("\n", umlClass.getAttributes()), 6, 25);
        methodsArea = new JTextArea(String.join("\n", umlClass.getMethods()), 6, 25);

        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        JPanel namePanel = new JPanel(new BorderLayout(6, 0));
        namePanel.add(new JLabel("Klassenname:"), BorderLayout.WEST);
        namePanel.add(nameField, BorderLayout.CENTER);
        form.add(namePanel, BorderLayout.NORTH);

        JPanel listsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        listsPanel.add(wrapArea("Attribute (1 pro Zeile):", attributesArea));
        listsPanel.add(wrapArea("Methoden (1 pro Zeile):", methodsArea));
        form.add(listsPanel, BorderLayout.CENTER);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = new JButton("Abbrechen");
        cancelBtn.addActionListener(e -> dispose());

        JButton okBtn = new JButton("OK");
        okBtn.addActionListener(e -> saveChanges());

        buttons.add(cancelBtn);
        buttons.add(okBtn);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel wrapArea(String title, JTextArea area) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.add(new JLabel(title), BorderLayout.NORTH);
        p.add(new JScrollPane(area), BorderLayout.CENTER);
        return p;
    }

    private void saveChanges() {
        String newName = nameField.getText();
        if (newName == null || newName.isBlank()) {
            JOptionPane.showMessageDialog(this, "Klassenname darf nicht leer sein.");
            return;
        }
        umlClass.setName(newName);

        // Erst Kopie holen, weil getAttributes() schreibgeschützt ist
        for (String old : new ArrayList<>(umlClass.getAttributes())) {
            umlClass.removeAttribute(old);
        }
        for (String line : attributesArea.getText().split("\\R")) {
            if (!line.isBlank()) {
                umlClass.addAttribute(line);
            }
        }

        for (String old : new ArrayList<>(umlClass.getMethods())) {
            umlClass.removeMethod(old);
        }
        for (String line : methodsArea.getText().split("\\R")) {
            if (!line.isBlank()) {
                umlClass.addMethod(line);
            }
        }

        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}