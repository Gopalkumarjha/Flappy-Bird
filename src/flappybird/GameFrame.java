package flappybird;

import javax.swing.*;
import java.awt.*;

/**
 * GameFrame – the main application window.
 *
 * Responsibilities:
 *   - Create and configure the JFrame
 *   - Embed the GamePanel
 *   - Centre the window on screen
 */
public class GameFrame extends JFrame {

    public GameFrame() {
        super("Flappy Bird – Java Edition");

        GamePanel gamePanel = new GamePanel();
        add(gamePanel);

        // Standard JFrame setup
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();                        // sizes the frame to fit the panel
        setLocationRelativeTo(null);   // centre on screen

        // Custom title-bar icon (drawn programmatically so no image file is required)
        setIconImage(createIcon());

        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    /** Create a tiny yellow circle as the window icon. */
    private Image createIcon() {
        int size = 32;
        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(size, size,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(255, 220, 50));
        g.fillOval(2, 2, size - 4, size - 4);
        g.setColor(new Color(255, 140, 0));
        int[] bx = { size - 8, size + 4, size - 8 };
        int[] by = { size / 2 - 4, size / 2, size / 2 + 4 };
        g.fillPolygon(bx, by, 3);
        g.dispose();
        return img;
    }
}
