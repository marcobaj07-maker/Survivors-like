import javax.swing.*;
import java.awt.*;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Initializes the GamePanel object and adds sprites
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

public class Main {

    // Main method for the program
    public static void main(String[] args) {
        // Run the GUI
        createGUI();
    }

    /*
     * Declares the invokeLater()
     * Sets up the JFrame and GamePanel
     * Adds sprites to the GamePanel
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            // Initialize JFrame
            JFrame frame = new JFrame("Wizard on the Run");

            // CardLayout lets the white title screen show before the green game screen
            JPanel root = new JPanel(new CardLayout());

            // Initialize the white TitlePanel (no wizard sprite on the title screen)
            TitlePanel titlePanel = new TitlePanel(Color.WHITE);

            // Initialize the end screen, shown when the game ends. Its background
            // is set by the GamePanel's onGameOver callback based on the cause
            // ("timer" -> light blue #ADD8E6, "lives" -> dark red #8B0000).
            JPanel endPanel = new JPanel();
            endPanel.setBackground(Color.decode("#ADD8E6"));

            // Initialize the dark green GamePanel
            GamePanel panel = new GamePanel(Color.decode("#2f7a30"));

            // Add the wizard sprite to the GamePanel and register it as the
            // player so projectiles can be fired from its center.
            // The image is centered on the screen by the sprite's draw logic,
            // so the x/y values passed here are placeholders.
            PixelSprite wizard = new PixelSprite("WizardBasic.png", 0, 0);
            panel.addSprite(wizard);
            panel.setPlayer(wizard);

            // Add all three cards, showing the title screen first
            root.add(titlePanel, "title");
            root.add(panel, "game");
            root.add(endPanel, "end");
            ((CardLayout) root.getLayout()).show(root, "title");

            // Pressing "Level 1" switches to the green game screen, where the
            // wizard is visible and moveable with WASD
            titlePanel.setLevel1Action(() -> {
                ((CardLayout) root.getLayout()).show(root, "game");
                panel.requestFocusInWindow();
            });

            // When the game ends (timer runs out or all lives lost), update the
            // end screen's background color based on the cause and switch to it.
            // Losing all lives shows a dark-red (#8B0000) end screen; running out
            // the timer keeps the light-blue (#ADD8E6) end screen.
            panel.setOnGameOver(cause -> {
                if ("lives".equals(cause)) {
                    endPanel.setBackground(Color.decode("#8B0000"));
                } else {
                    endPanel.setBackground(Color.decode("#ADD8E6"));
                }
                endPanel.repaint();
                ((CardLayout) root.getLayout()).show(root, "end");
            });

            // Set up the frame parameters and make visible
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);
            frame.add(root);
            frame.setVisible(true);
        });
    }
}

