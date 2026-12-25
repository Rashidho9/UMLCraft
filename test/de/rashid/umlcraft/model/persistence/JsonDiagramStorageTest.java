package de.rashid.umlcraft.model.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.model.UmlRelation;
import de.rashid.umlcraft.persistence.JsonDiagramStorage;

class JsonDiagramStorageTest {

    private final JsonDiagramStorage storage = new JsonDiagramStorage();

    @Test
    void speichernUndLadenErhaeltAlleDaten(@TempDir Path tempDir) throws IOException {
        Diagram original = new Diagram("Online-Shop");
        UmlClass kunde = new UmlClass("Kunde", 80, 100);
        kunde.addAttribute("- id: int");
        kunde.addAttribute("- name: String");
        kunde.addMethod("+ getName(): String");
        original.addClass(kunde);

        UmlClass bestellung = new UmlClass("Bestellung", 320, 140);
        bestellung.addAttribute("- nummer: String");
        bestellung.addMethod("+ berechnen(): double");
        original.addClass(bestellung);

        UmlRelation rel = new UmlRelation(kunde.getId(), bestellung.getId(), RelationType.ASSOCIATION);
        rel.setSourceMultiplicity("1");
        rel.setTargetMultiplicity("0..*");
        rel.setLabel("tätigt");
        original.addRelation(rel);

        Path datei = tempDir.resolve("shop.json");
        storage.save(original, datei);

        Diagram geladen = storage.load(datei);

        assertEquals("Online-Shop", geladen.getTitle());
        assertEquals(2, geladen.getClasses().size());
        assertEquals(1, geladen.getRelations().size());

        UmlClass geladenerKunde = geladen.findClassById(kunde.getId());
        assertNotNull(geladenerKunde);
        assertEquals("Kunde", geladenerKunde.getName());
        assertEquals(80, geladenerKunde.getX());
        assertEquals(100, geladenerKunde.getY());
        assertEquals(2, geladenerKunde.getAttributes().size());
        assertEquals(1, geladenerKunde.getMethods().size());

        UmlRelation geladeneRel = geladen.getRelations().get(0);
        assertEquals(RelationType.ASSOCIATION, geladeneRel.getType());
        assertEquals("1", geladeneRel.getSourceMultiplicity());
        assertEquals("0..*", geladeneRel.getTargetMultiplicity());
        assertEquals("tätigt", geladeneRel.getLabel());
    }

    @Test
    void leeresDiagrammSpeichernUndLaden(@TempDir Path tempDir) throws IOException {
        Diagram leer = new Diagram("Leer");
        Path datei = tempDir.resolve("leer.json");

        storage.save(leer, datei);
        Diagram geladen = storage.load(datei);

        assertEquals("Leer", geladen.getTitle());
        assertTrue(geladen.getClasses().isEmpty());
        assertTrue(geladen.getRelations().isEmpty());
    }

    @Test
    void sonderzeichenWerdenSauberGespeichert(@TempDir Path tempDir) throws IOException {
        Diagram diagram = new Diagram("Übung \"ÄÖÜ\"");
        UmlClass c = new UmlClass("Pfad-Test", 10, 20);
        c.addAttribute("- pfad: \"C:\\Daten\"");
        diagram.addClass(c);

        Path datei = tempDir.resolve("sonderzeichen.json");
        storage.save(diagram, datei);
        Diagram geladen = storage.load(datei);

        assertEquals("Übung \"ÄÖÜ\"", geladen.getTitle());
        assertEquals("- pfad: \"C:\\Daten\"", geladen.getClasses().get(0).getAttributes().get(0));
    }

    @Test
    void kaputtesJsonWirftIoException(@TempDir Path tempDir) throws IOException {
        Path kaputt = tempDir.resolve("kaputt.json");
        Files.writeString(kaputt, "{ das ist kein gueltiges json");

        assertThrows(IOException.class, () -> storage.load(kaputt));
    }
}