package de.rashid.umlcraft.model;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class UmlClassTest {
	
	@Test
	void konstruktorSetztWerteUndErzeugtId() {
		UmlClass klasse = new UmlClass(" Kunde ", 10, 20);
		
		assertNotNull(klasse.getId());
		assertFalse(klasse.getId().isBlank());
		assertEquals("Kunde", klasse.getName());		// trim() entfernt Leerzeichen
		assertEquals(10, klasse.getX());
		assertEquals(20, klasse.getY());
	}
	
	@Test
	void leererNameWirftFehler() {
        // assertThrows prüft, ob wirklich die erwartete Exception geworfen wird
        assertThrows(IllegalArgumentException.class, () -> {
            new UmlClass("   ", 10, 20);
        });
    }
	
	@Test
    void attributeUndMethodenHinzufuegenUndEntfernen() {
        UmlClass klasse = new UmlClass("Kunde", 0, 0);
        klasse.addAttribute("- name: String");
        klasse.addMethod("+ getName(): String");
        assertEquals(1, klasse.getAttributes().size());
        assertEquals(1, klasse.getMethods().size());
        klasse.removeAttribute("- name: String");
        assertTrue(klasse.getAttributes().isEmpty());
    }

	@Test
    void positionUndNameAendern() {
        UmlClass klasse = new UmlClass("Alt", 0, 0);
        klasse.setName("Neu");
        klasse.setPosition(150, 250);
        assertEquals("Neu", klasse.getName());
        assertEquals(150, klasse.getX());
        assertEquals(250, klasse.getY());
    }
	

}
