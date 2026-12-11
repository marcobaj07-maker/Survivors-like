import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/**
 * TitlePanel class
 * A white title screen shown before the green game screen.
 * Renders a large centered "Wizard on the Run" title and three stacked
 * level-select buttons. The "Level 1" button launches the game screen.
 *
 * @author Marco Bajuyo
 * @version April 10, 2026
 */
class TitlePanel extends JPanel {

    // The big centered title text
    private final JLabel titleLabel;
    // Three level-select buttons
    private final JButton level1Button;
    private final JButton level2Button;
    private final JButton level3Button;

    // Fixed pixel dimensions used when laying out the buttons
    private static final int BUTTON_WIDTH = 160;
    private static final int BUTTON_HEIGHT = 40;
    private static final int BUTTON_SPACING = 12;

    /*
     * TitlePanel constructor - sets the background color and creates the title
     * label and the three level buttons.
     */
    public TitlePanel(Color color) {
        setBackground(color);
        // Null layout so the title and buttons can be centered manually
        setLayout(null);

        // Large title text, centered horizontally and positioned slightly up
        titleLabel = new JLabel("Wizard on the Run");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 48));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel);

        // Three stacked buttons
        level1Button = new JButton("Level 1");
        level2Button = new JButton("Level 2");
        level3Button = new JButton("Level 3");
        add(level1Button);
        add(level2Button);
        add(level3Button);

        // Re-center everything whenever the panel is resized
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutComponents();
            }
        });
    }

    /*
     * Registers an action to run when the "Level 1" button is pressed.
     * Used to switch from the title screen to the game screen.
     */
    public void setLevel1Action(Runnable action) {
        level1Button.addActionListener(e -> action.run());
    }

    /*
     * Registers an action to run when the "Level 2" button is pressed.
     * Used to switch from the title screen to the game screen.
     */
    public void setLevel2Action(Runnable action) {
        level2Button.addActionListener(e -> action.run());
    }

    /*
     * Registers an action to run when the "Level 3" button is pressed.
     * Used to switch from the title screen to the game screen.
     */
    public void setLevel3Action(Runnable action) {
        level3Button.addActionListener(e -> action.run());
    }

    /*
     * Positions the title and the three buttons. All are centered horizontally;
     * the title sits slightly above center and the buttons stack below it.
     */
    private void layoutComponents() {
        int w = getWidth();
        int h = getHeight();

        int titleHeight = 60;
        int buttonX = (w - BUTTON_WIDTH) / 2;

        // Center horizontally, shifted up vertically
        int titleY = (h - titleHeight) / 2 - 140;
        titleLabel.setBounds(0, titleY, w, titleHeight);

        // Stack the three buttons directly below the title text
        int buttonsStartY = titleY + titleHeight + 20;
        level1Button.setBounds(buttonX, buttonsStartY, BUTTON_WIDTH, BUTTON_HEIGHT);
        level2Button.setBounds(buttonX, buttonsStartY + (BUTTON_HEIGHT + BUTTON_SPACING),
                BUTTON_WIDTH, BUTTON_HEIGHT);
        level3Button.setBounds(buttonX, buttonsStartY + 2 * (BUTTON_HEIGHT + BUTTON_SPACING),
                BUTTON_WIDTH, BUTTON_HEIGHT);
    }

}
