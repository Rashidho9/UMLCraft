package de.rashid.umlcraft.model;

import java.util.UUID;

public class UmlRelation {

    private final String id;
    private final String sourceClassId;
    private final String targetClassId;
    private RelationType type;
    private String sourceMultiplicity;
    private String targetMultiplicity;
    private String label;

    // Konstruktor 1: Neue Beziehung ohne Beschriftung
    public UmlRelation(String sourceClassId, String targetClassId, RelationType type) {
        this(UUID.randomUUID().toString(), sourceClassId, targetClassId, type, "", "", "");
    }

    // Konstruktor 2: Vollständig (z. B. beim Laden aus JSON)
    public UmlRelation(String id, String sourceClassId, String targetClassId,
                       RelationType type, String sourceMultiplicity,
                       String targetMultiplicity, String label) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID darf nicht leer sein.");
        }
        if (sourceClassId == null || sourceClassId.isBlank()) {
            throw new IllegalArgumentException("Start-Klassen-ID darf nicht leer sein.");
        }
        if (targetClassId == null || targetClassId.isBlank()) {
            throw new IllegalArgumentException("Ziel-Klassen-ID darf nicht leer sein.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Beziehungstyp darf nicht null sein.");
        }
        this.id = id;
        this.sourceClassId = sourceClassId;
        this.targetClassId = targetClassId;
        this.type = type;
        this.sourceMultiplicity = safeText(sourceMultiplicity);
        this.targetMultiplicity = safeText(targetMultiplicity);
        this.label = safeText(label);
    }

    // Wandelt null in "" um, damit es später keine NullPointerException gibt
    private String safeText(String text) {
        return text == null ? "" : text.trim();
    }

    public String getId() {
        return id;
    }

    public String getSourceClassId() {
        return sourceClassId;
    }

    public String getTargetClassId() {
        return targetClassId;
    }

    public RelationType getType() {
        return type;
    }

    public void setType(RelationType type) {
        if (type == null) {
            throw new IllegalArgumentException("Beziehungstyp darf nicht null sein.");
        }
        this.type = type;
    }

    public String getSourceMultiplicity() {
        return sourceMultiplicity;
    }

    public void setSourceMultiplicity(String sourceMultiplicity) {
        this.sourceMultiplicity = safeText(sourceMultiplicity);
    }

    public String getTargetMultiplicity() {
        return targetMultiplicity;
    }

    public void setTargetMultiplicity(String targetMultiplicity) {
        this.targetMultiplicity = safeText(targetMultiplicity);
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = safeText(label);
    }
}