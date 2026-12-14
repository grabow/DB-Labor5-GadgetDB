package edu.hsog.db;

import javax.swing.*;
import java.awt.Dimension;

public class Main {
    public static void main(String[] args) throws Exception {
        Globals.initConnectionPool();
        RestoreDB.fillIfEmpty();
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        SwingUtilities.invokeLater(() -> generateJFrame().setVisible(true));
    }

    public static JFrame generateJFrame() {
        GUI gui = new GUI();
        JFrame frame = new JFrame("GadgetDB | Labor 5");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(gui.getMasterPanel());
        gui.getMasterPanel().setPreferredSize(new Dimension(800, 600));
        frame.pack();
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
