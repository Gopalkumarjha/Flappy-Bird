package flappybird;

import javax.swing.SwingUtilities;

/**
 * Main – application entry point.
 *
 * Launch with:
 *   javac -d out src/flappybird/*.java
 *   java  -cp out flappybird.Main
 *
 * Or simply run Main.java directly from IntelliJ / Eclipse.
 */
public class Main {

    public static void main(String[] args) {
        // Always create/update Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(GameFrame::new);
    }
}
