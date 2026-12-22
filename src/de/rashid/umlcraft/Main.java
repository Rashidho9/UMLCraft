package de.rashid.umlcraft;

import javax.swing.SwingUtilities;

import de.rashid.umlcraft.view.MainFrame;

public class Main {

	public static void main(String[] args) {
		
		// Swing-Fenster immer im Event Dispatch Thread (EDT) starten,
        // damit die Oberfläche stabil und ohne Grafikfehler läuft.
		
		SwingUtilities.invokeLater(() ->{
			MainFrame frame = new MainFrame();
			frame.setVisible(true);
		});
        

	}

}
