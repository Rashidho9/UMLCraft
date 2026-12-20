package de.rashid.umlcraft.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DiagramTest {

    @Test
    void klasseHinzufuegenUndFinden() {
        Diagram diagram = new Diagram("Shop");
        UmlClass kunde = new UmlClass("Kunde", 10, 20);

        diagram.addClass(kunde);

        assertEquals(1, diagram.getClasses().size());
        assertEquals(kunde, diagram.findClassById(kunde.getId()));
    }

    @Test
    void beziehungMitUnbekannterKlasseWirftFehler() {
        Diagram diagram = new Diagram();
        UmlRelation kaputt = new UmlRelation("gibt-es-nicht", "auch-nicht", RelationType.ASSOCIATION);

        assertThrows(IllegalArgumentException.class, () -> {
            diagram.addRelation(kaputt);
        });
    }

    @Test
    void klasseLoeschenEntferntNurZugehoerigeBeziehungen() {
        Diagram diagram = new Diagram();
        UmlClass a = new UmlClass("A", 0, 0);
        UmlClass b = new UmlClass("B", 100, 0);
        UmlClass c = new UmlClass("C", 200, 0);
        diagram.addClass(a);
        diagram.addClass(b);
        diagram.addClass(c);

        UmlRelation ab = new UmlRelation(a.getId(), b.getId(), RelationType.ASSOCIATION);
        UmlRelation bc = new UmlRelation(b.getId(), c.getId(), RelationType.INHERITANCE);
        diagram.addRelation(ab);
        diagram.addRelation(bc);

        // Lösche A -> A-B muss verschwinden, B-C muss bleiben!
        diagram.removeClass(a.getId());

        assertEquals(2, diagram.getClasses().size());
        assertEquals(1, diagram.getRelations().size());
        assertEquals(bc.getId(), diagram.getRelations().get(0).getId());
    }

    @Test
    void clearLeertKlassenUndBeziehungen() {
        Diagram diagram = new Diagram();
        UmlClass a = new UmlClass("A", 0, 0);
        UmlClass b = new UmlClass("B", 100, 0);
        diagram.addClass(a);
        diagram.addClass(b);
        diagram.addRelation(new UmlRelation(a.getId(), b.getId(), RelationType.ASSOCIATION));

        diagram.clear();

        assertTrue(diagram.getClasses().isEmpty());
        assertTrue(diagram.getRelations().isEmpty());
    }
}