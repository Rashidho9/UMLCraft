package de.rashid.umlcraft.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class UmlClass {

    private final String id;
    private String name;
    private int x;
    private int y;
    private final List<String> attributes;
    private final List<String> methods;

    // Konstruktor 1: Erzeugt automatisch eine eindeutige ID (UUID)
    public UmlClass(String name, int x, int y) {
        this(UUID.randomUUID().toString(), name, x, y);
    }

    // Konstruktor 2: Nimmt eine feste ID (wichtig beim Laden aus JSON)
    public UmlClass(String id, String name, int x, int y) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID darf nicht leer sein.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Klassenname darf nicht leer sein.");
        }
        this.id = id;
        this.name = name.trim();
        this.x = x;
        this.y = y;
        this.attributes = new ArrayList<>();
        this.methods = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Klassenname darf nicht leer sein.");
        }
        this.name = name.trim();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Gibt eine geschützte Sicht auf die Liste zurück (Kapselung / encapsulation)
    public List<String> getAttributes() {
        return Collections.unmodifiableList(attributes);
    }

    public void addAttribute(String attribute) {
        if (attribute == null || attribute.isBlank()) {
            throw new IllegalArgumentException("Attribut darf nicht leer sein.");
        }
        attributes.add(attribute.trim());
    }

    public void removeAttribute(String attribute) {
        attributes.remove(attribute);
    }

    public List<String> getMethods() {
        return Collections.unmodifiableList(methods);
    }

    public void addMethod(String method) {
        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException("Methode darf nicht leer sein.");
        }
        methods.add(method.trim());
    }

    public void removeMethod(String method) {
        methods.remove(method);
    }
}