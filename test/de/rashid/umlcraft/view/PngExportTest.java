package de.rashid.umlcraft.view;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.rashid.umlcraft.model.Diagram;
import de.rashid.umlcraft.model.RelationType;
import de.rashid.umlcraft.model.UmlClass;
import de.rashid.umlcraft.model.UmlRelation;

class PngExportTest {

    @Test
    void renderDiagramImageCreatesNonEmptyImage() {
        Diagram diagram = new Diagram("Test");
        UmlClass a = new UmlClass("Kunde", 50, 50);
        diagram.addClass(a);

        DiagramPanel panel = new DiagramPanel(diagram);
        BufferedImage img = panel.renderDiagramImage();

        assertNotNull(img);
        assertTrue(img.getWidth() >= 800);
        assertTrue(img.getHeight() >= 600);
    }

    @Test
    void exportedPngCanBeWrittenAndReadBack(@TempDir Path tempDir) throws Exception {
        Diagram diagram = new Diagram("ExportTest");
        UmlClass a = new UmlClass("A", 40, 40);
        UmlClass b = new UmlClass("B", 260, 80);
        diagram.addClass(a);
        diagram.addClass(b);
        diagram.addRelation(new UmlRelation(a.getId(), b.getId(), RelationType.INHERITANCE));

        DiagramPanel panel = new DiagramPanel(diagram);
        BufferedImage img = panel.renderDiagramImage();

        Path pngFile = tempDir.resolve("diagramm.png");
        assertTrue(ImageIO.write(img, "png", pngFile.toFile()));
        assertTrue(Files.exists(pngFile));
        assertTrue(Files.size(pngFile) > 0);

        BufferedImage reloaded = ImageIO.read(pngFile.toFile());
        assertNotNull(reloaded);
        assertEquals(img.getWidth(), reloaded.getWidth());
        assertEquals(img.getHeight(), reloaded.getHeight());
    }
}