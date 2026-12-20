package de.rashid.umlcraft.model;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class UmlRelationTest {
	
	@Test
	void konstruktorSetztWerteUndStandardTexte() {
		UmlRelation rel = new UmlRelation("c1", "c2", RelationType.ASSOCIATION);
        
		assertNotNull(rel.getId());
		assertEquals("c1", rel.getSourceClassId());
        assertEquals("c2", rel.getTargetClassId());
        assertEquals(RelationType.ASSOCIATION, rel.getType());
        assertEquals("", rel.getSourceMultiplicity());
        assertEquals("", rel.getTargetMultiplicity());
        assertEquals("", rel.getLabel());
        
	}
	
	@Test
    void typNullWirftFehler() {
        assertThrows(IllegalArgumentException.class, () -> {
            new UmlRelation("c1", "c2", null);
        });
    }
	
	@Test
    void beziehungBearbeitenAendertTypUndTexte() {
        UmlRelation rel = new UmlRelation("c1", "c2", RelationType.ASSOCIATION);
        rel.setType(RelationType.INHERITANCE);
        rel.setSourceMultiplicity("1");
        rel.setTargetMultiplicity("0..*");
        rel.setLabel(null); // safeText wandelt null sicher in "" um
        assertEquals(RelationType.INHERITANCE, rel.getType());
        assertEquals("1", rel.getSourceMultiplicity());
        assertEquals("0..*", rel.getTargetMultiplicity());
        assertEquals("", rel.getLabel());
    }
	
}
