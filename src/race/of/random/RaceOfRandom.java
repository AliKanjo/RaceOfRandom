/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package race.of.random;

import java.util.Scanner;

/**
 *
 * @author Admin
 */
public class RaceOfRandom {

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║    RACE GAME SIMULATION SYSTEM (GUI)   ║");
        System.out.println("╚════════════════════════════════════════╝\n");
        
        RaceTrack track = new RaceTrack();
        track.loadFormat();
        track.printTrack();
        
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Set system look and feel for premium visual aesthetics
                    javax.swing.UIManager.setLookAndFeel(
                        javax.swing.UIManager.getSystemLookAndFeelClassName()
                    );
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                
                RaceVisualizer visualizer = new RaceVisualizer(track);
                visualizer.setVisible(true);
            }
        });
    }
}