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

            // Initialize the dark green GamePanel. The panel creates and owns its
            // own persistent wizard sprite, so nothing needs to be added here.
            GamePanel panel = new GamePanel(Color.decode("#2f7a30"));

            // Initialize the end screen, shown when the game ends (win or lose).
            // Its background color and result label are set by the GamePanel's
            // onGameOver callback based on the cause ("timer" -> win / light blue
            // #ADD8E6, "lives" -> lose / dark red #8B0000). It carries two buttons:
            // one returns to the title screen, the other retries the level.
            JPanel endPanel = new JPanel(null);
            endPanel.setBackground(Color.decode("#ADD8E6"));

            JLabel endLabel = new JLabel("You Win!", SwingConstants.CENTER);
            endLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
            endLabel.setForeground(Color.BLACK);

            JButton titleScreenButton = new JButton("Title Screen");
            JButton retryButton = new JButton("Retry Level");

            endPanel.add(endLabel);
            endPanel.add(titleScreenButton);
            endPanel.add(retryButton);

            // Re-center the end-screen label and buttons whenever it resizes,
            // mirroring the title screen's layout style.
            final int endButtonWidth = 160;
            final int endButtonHeight = 40;
            endPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    int w = endPanel.getWidth();
                    int h = endPanel.getHeight();
                    int titleHeight = 60;
                    int titleY = (h - titleHeight) / 2 - 120;
                    endLabel.setBounds(0, titleY, w, titleHeight);
                    int bx = (w - endButtonWidth) / 2;
                    int buttonsY = titleY + titleHeight + 40;
                    titleScreenButton.setBounds(bx, buttonsY, endButtonWidth, endButtonHeight);
                    retryButton.setBounds(bx, buttonsY + (endButtonHeight + 12),
                            endButtonWidth, endButtonHeight);
                }
            });

            // Add all three cards, showing the title screen first
            root.add(titlePanel, "title");
            root.add(panel, "game");
            root.add(endPanel, "end");
            ((CardLayout) root.getLayout()).show(root, "title");

            // Pressing "Level 1" starts a fresh level and switches to the green
            // game screen, where the wizard is visible and moveable with WASD.
            titlePanel.setLevel1Action(() -> {
                panel.startLevel();
                ((CardLayout) root.getLayout()).show(root, "game");
                panel.requestFocusInWindow();
            });

            // "Title Screen" returns to the dormant title card: every sprite and
            // all game functionality are turned off exactly as on first run.
            titleScreenButton.addActionListener(e -> {
                panel.resetGame();
                ((CardLayout) root.getLayout()).show(root, "title");
            });

            // "Retry Level" restarts the level as if "Level 1" had just been
            // pressed on the title screen.
            retryButton.addActionListener(e -> {
                panel.startLevel();
                ((CardLayout) root.getLayout()).show(root, "game");
                panel.requestFocusInWindow();
            });

            // When the game ends (timer runs out = win, or all lives lost = lose),
            // first drop the panel back to its dormant first-run state so no
            // sprites or timers keep running behind the end card, then style the
            // end screen based on the cause and switch to it. Losing all lives
            // shows a dark-red (#8B0000) "You Lose!" screen; running out the timer
            // keeps the light-blue (#ADD8E6) "You Win!" screen.
            panel.setOnGameOver(cause -> {
                panel.resetGame();
                if ("lives".equals(cause)) {
                    endPanel.setBackground(Color.decode("#8B0000"));
                    endLabel.setText("You Lose!");
                } else {
                    endPanel.setBackground(Color.decode("#ADD8E6"));
                    endLabel.setText("You Win!");
                }
                endPanel.revalidate();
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

