package de.rashid.umlcraft.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Diagram {

    private String title;
    private final List<UmlClass> classes;
    private final List<UmlRelation> relations;

    public Diagram() {
        this("Unbenannt");
    }

    public Diagram(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Diagrammtitel darf nicht leer sein.");
        }
        this.title = title.trim();
        this.classes = new ArrayList<>();
        this.relations = new ArrayList<>();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Diagrammtitel darf nicht leer sein.");
        }
        this.title = title.trim();
    }

    public List<UmlClass> getClasses() {
        return Collections.unmodifiableList(classes);
    }

    public List<UmlRelation> getRelations() {
        return Collections.unmodifiableList(relations);
    }

    public void addClass(UmlClass umlClass) {
        if (umlClass == null) {
            throw new IllegalArgumentException("Klasse darf nicht null sein.");
        }
        if (findClassById(umlClass.getId()) != null) {
            throw new IllegalArgumentException("Klasse mit dieser ID existiert bereits.");
        }
        classes.add(umlClass);
    }

    public UmlClass findClassById(String classId) {
        for (UmlClass c : classes) {
            if (c.getId().equals(classId)) {
                return c;
            }
        }
        return null;
    }

    // Löscht die Klasse UND alle zugehörigen Beziehungen (Kaskadenlöschen / cascade delete)
    public void removeClass(String classId) {
        classes.removeIf(c -> c.getId().equals(classId));
        relations.removeIf(r -> r.getSourceClassId().equals(classId)
                             || r.getTargetClassId().equals(classId));
    }

    public void addRelation(UmlRelation relation) {
        if (relation == null) {
            throw new IllegalArgumentException("Beziehung darf nicht null sein.");
        }
        if (findClassById(relation.getSourceClassId()) == null
                || findClassById(relation.getTargetClassId()) == null) {
            throw new IllegalArgumentException("Start- oder Zielklasse existiert nicht im Diagramm.");
        }
        relations.add(relation);
    }

    public void removeRelation(String relationId) {
        relations.removeIf(r -> r.getId().equals(relationId));
    }

    public void clear() {
        classes.clear();
        relations.clear();
    }
}