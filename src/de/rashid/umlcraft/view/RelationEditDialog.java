package de.rashid.umlcraft.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlRelation;

public class RelationEditDialog extends JDialog {

    private final UmlRelation relation;
    private final JComboBox<RelationType> typeBox;
    private final JTextField labelField;
    private final JTextField sourceMultField;
    private final JTextField targetMultField;
    private boolean confirmed = false;

    public RelationEditDialog(Window owner, UmlRelation relation) {
        super(owner, "Beziehung bearbeiten", ModalityType.APPLICATION_MODAL);
        this.relation = relation;

        typeBox = new JComboBox<>(RelationType.values());
        typeBox.setSelectedItem(relation.getType());

        labelField = new JTextField(relation.getLabel(), 20);
        sourceMultField = new JTextField(relation.getSourceMultiplicity(), 10);
        targetMultField = new JTextField(relation.getTargetMultiplicity(), 10);

        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        form.add(new JLabel("Typ:"));
        form.add(typeBox);
        form.add(new JLabel("Beschriftung:"));
        form.add(labelField);
        form.add(new JLabel("Start-Multiplizität (z. B. 1):"));
        form.add(sourceMultField);
        form.add(new JLabel("Ziel-Multiplizität (z. B. 0..*):"));
        form.add(targetMultField);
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

    private void saveChanges() {
        relation.setType((RelationType) typeBox.getSelectedItem());
        relation.setLabel(labelField.getText());
        relation.setSourceMultiplicity(sourceMultField.getText());
        relation.setTargetMultiplicity(targetMultField.getText());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}