# UMLCraft (`v1.0`)

**UMLCraft** ist eine schlanke Java-Desktop-Anwendung zum Erstellen, Bearbeiten, Speichern und Laden von **UML-Klassendiagrammen** (*Unified Modeling Language*).  
Das Projekt entstand im Rahmen meiner Vollzeit-Umschulung zum **Fachinformatiker für Anwendungsentwicklung** (IAL, 2026–2028) als vollständiges Übungs- und Portfolio-Projekt nach IHK-Vorgehensmodell (Lastenheft, Pflichtenheft, UML-Planung, Scrum-Sprints, MVC-Architektur, JUnit-5-Tests und Abschlussdokumentation).

---

## Funktionsumfang (`v1.0` – Use Cases `UC-01` bis `UC-09`)

- **Klasse anlegen (`UC-01`):** Per Werkzeugleiste und Klick auf die Zeichenfläche neue UML-Klassen platzieren.
- **Klasse bearbeiten (`UC-02`):** Doppelklick oder Menü öffnet den `ClassEditDialog` für Klassenname, Attribute und Methoden.
- **Klasse verschieben (`UC-03`):** Flüssiges Drag & Drop direkt auf der Raster-Zeichenfläche.
- **Klasse löschen (`UC-04`):** Per `Entf`, Menü oder Dialog entfernen – zugehörige Beziehungen werden automatisch mitgelöscht (*Kaskadenlöschen*).
- **Beziehung erstellen (`UC-05`):** Geführter 2-Klick-Ablauf (Quelle → Ziel) für **Assoziationen** (mit Bezeichnung und Multiplizitäten) sowie **Vererbung** (hohles UML-Dreieck direkt am Box-Rand).
- **Beziehung bearbeiten (`UC-06`):** Doppelklick auf eine Beziehung öffnet den `RelationEditDialog`.
- **Beziehung löschen (`UC-07`):** Ausgewählte Beziehung per `Entf`, Menü oder Dialog entfernen.
- **Diagramm speichern (`UC-08`):** Diagramme über `Strg+S` und `JFileChooser` als UTF-8-`.json`-Datei sichern – vollständig in **reinem Java 21** ohne externe JSON-Bibliotheken.
- **Diagramm laden (`UC-09`):** Gespeicherte `.json`-Diagramme über `Strg+O` vollständig inklusive Positionen, Attributen, Methoden und Beziehungen wiederherstellen (sowie **Neues Diagramm** über `Strg+N`).

---

## Architektur (MVC + Persistenz)

Das Projekt folgt konsequent dem **Model-View-Controller-Muster (MVC)** mit separater Persistenzschicht:

```text
src/de/rashid/umlcraft/
├── Main.java                       # Einstiegspunkt (Swing Event Dispatch Thread)
├── model/                          # Fachlogik & Datenmodell (ohne GUI-Abhängigkeit)
│   ├── Diagram.java                # Verwaltung von Klassen, Beziehungen & Kaskadenlöschen
│   ├── UmlClass.java               # Klasse (ID, Name, Position, Attribute, Methoden)
│   ├── UmlRelation.java            # Beziehung (Quelle, Ziel, Typ, Label, Multiplizitäten)
│   └── RelationType.java           # Enum: ASSOCIATION, INHERITANCE
├── persistence/                    # Dateispeicherung in reinem Java 21
│   └── JsonDiagramStorage.java     # JSON-Serialisierung & eigener Parser (UTF-8)
├── controller/                     # Ablauf- und Benutzersteuerung
│   ├── EditorController.java       # Maus-/Klick-Logik, Drag & Drop, Datei-Operationen
│   └── EditorMode.java             # Modi: SELECT, ADD_CLASS, ADD_ASSOCIATION, ADD_INHERITANCE
└── view/                           # Swing-Benutzeroberfläche
    ├── MainFrame.java              # Hauptfenster, Menüleiste, Toolbar, Statusleiste, Shortcuts
    ├── DiagramPanel.java           # Raster-Canvas, Klassen-Boxen, Pfeile & Trefferprüfung
    ├── ClassEditDialog.java        # Modaler Dialog für Klassendaten
    └── RelationEditDialog.java     # Modaler Dialog für Beziehungsdaten
```

**Umfang:** 12 produktive Java-Klassen (1.663 Zeilen) + 5 JUnit-5-Testklassen (275 Zeilen, **16/16 Tests grün**).

---

## Voraussetzungen & Start

- **Java:** JDK 21 (keine externen Laufzeit-Bibliotheken erforderlich)
- **IDE:** Eclipse (oder beliebige Java-21-IDE) mit JUnit 5 für die Tests

### Start in Eclipse
1. Projekt in Eclipse importieren (`File → Open Projects from File System...`).
2. `src/de/rashid/umlcraft/Main.java` öffnen → Rechtsklick → **Run As → Java Application**.

### Tests ausführen
- Ordner `test/` → Rechtsklick → **Run As → JUnit Test** (`16/16` Tests in `SetupTest`, `UmlClassTest`, `UmlRelationTest`, `DiagramTest`, `JsonDiagramStorageTest`).

---

## Bedienung & Tastenkürzel

| Aktion | Tastenkürzel / Bedienung |
|---|---|
| Neues Diagramm | `Strg + N` oder **Datei → Neu** |
| Diagramm öffnen (`.json`) | `Strg + O` oder **Datei → Öffnen...** |
| Diagramm speichern (`.json`) | `Strg + S` oder **Datei → Speichern...** |
| Element bearbeiten | Doppelklick auf Klasse oder Beziehung |
| Ausgewähltes Element löschen | `Entf` oder **Bearbeiten → Ausgewähltes Element löschen** |

---

## Entstehung & Transparenz

Dieses Projekt wurde von mir (**Rashid Hosseini**) konzipiert, geplant (Lastenheft, Pflichtenheft, Netzplan, Use-Case-, Klassen-, Paket- und Aktivitätsdiagramm) und Schritt für Schritt in Eclipse aufgebaut, getestet und verstanden.  
Bei der schrittweisen Umsetzung, Fehlersuche und Dokumentation habe ich ein KI-gestütztes Lern-Coaching genutzt und alle Komponenten eigenständig nachvollzogen, getestet und in meinem eigenen Workflow integriert.

---

## Lizenz & Status

- **Version:** `1.0` (Dezember 2026)
- **Autor:** Rashid Hosseini ([GitHub: Rashidho9](https://github.com/Rashidho9))
