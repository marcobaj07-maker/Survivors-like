import javax.swing.*;
import java.awt.*;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Initializes the GamePanel object and adds sprites
 *
 * @author Marco Bajuyo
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

            // Tracks the zombie-spawn speed multiplier and game-screen background
            // color for the currently selected level so "Retry Level" restarts the
            // same level. Level 1 = 1x spawn rate / green (#2f7a30), Level 2 = 2x /
            // teal (#0D5052), Level 3 = 4x / sand (#EDB380). Held in one-element
            // arrays because the button lambdas below both read and reassign them.
            final double[] spawnMultiplier = {1.0};
            final Color[] levelColor = {Color.decode("#2f7a30")};

            // Pressing "Level 1" starts a fresh level at the base zombie-spawn
            // rate and switches to the green game screen, where the wizard is
            // visible and moveable with WASD.
            titlePanel.setLevel1Action(() -> {
                spawnMultiplier[0] = 1.0;
                levelColor[0] = Color.decode("#2f7a30");
                panel.startLevel(spawnMultiplier[0], levelColor[0]);
                ((CardLayout) root.getLayout()).show(root, "game");
                panel.requestFocusInWindow();
            });

            // Pressing "Level 2" behaves like Level 1 but zombies spawn 2x as fast
            // on a teal (#0D5052) background.
            titlePanel.setLevel2Action(() -> {
                spawnMultiplier[0] = 2.0;
                levelColor[0] = Color.decode("#242F42");
                panel.startLevel(spawnMultiplier[0], levelColor[0]);
                ((CardLayout) root.getLayout()).show(root, "game");
                panel.requestFocusInWindow();
            });

            // Pressing "Level 3" behaves like Level 1 but zombies spawn 4x as fast
            // on a sand (#EDB380) background.
            titlePanel.setLevel3Action(() -> {
                spawnMultiplier[0] = 4.0;
                levelColor[0] = Color.decode("#EDB380");
                panel.startLevel(spawnMultiplier[0], levelColor[0]);
                ((CardLayout) root.getLayout()).show(root, "game");
                panel.requestFocusInWindow();
            });

            // "Title Screen" returns to the dormant title card: every sprite and
            // all game functionality are turned off exactly as on first run.
            titleScreenButton.addActionListener(e -> {
                panel.resetGame();
                ((CardLayout) root.getLayout()).show(root, "title");
            });

            // "Retry Level" restarts the level as if the same Level button had
            // just been pressed on the title screen, keeping its spawn multiplier.
            retryButton.addActionListener(e -> {
                panel.startLevel(spawnMultiplier[0]);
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

