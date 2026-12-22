package de.rashid.umlcraft.controller;

public enum EditorMode {
	SELECT("Auswahl"),
    ADD_CLASS("Klasse"),
    ADD_ASSOCIATION("Assoziation"),
    ADD_INHERITANCE("Vererbung");
	
	private final String label;
	
	EditorMode(String lable) {
		this.label = lable;
	}
	
	public String getLabel() {
		return label;
	}
	
}
