package edu.hsog.db;

import javax.swing.*;

public class GUI {
    private JPanel masterPanel;

    public GUI() {
        // Ohne Swing UI Designer wird GUI.form beim Bauen nicht verarbeitet.
        if (masterPanel == null) {
            masterPanel = new JPanel();
        }
    }

    public JPanel getMasterPanel() {
        return masterPanel;
    }
}
