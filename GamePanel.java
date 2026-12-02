import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * GamePanel class
 * A class that extends JPanel
 * Constructor sets background color, initializes the sprite array, and starts an animation timer
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

class GamePanel extends JPanel {
    // A list that contains the sprites to be animated
    private final ArrayList<Sprite> sprites;
    // A list of active projectiles currently in flight
    private final ArrayList<ProjectileSprite> projectiles;
    // The wizard sprite, used as the origin point for new projectiles
    private PixelSprite player;
    // Filename of the attack image used for projectiles
    private static final String ATTACK_IMAGE = "WizardBasicAttack.png";

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        projectiles = new ArrayList<>();
        setFocusable(true);
        setBackground(color);

        // Pressing anywhere on the game screen fires a projectile from the
        // wizard toward the click position. There is no cooldown between shots.
        // Using mousePressed (instead of mouseClicked) ensures every press
        // registers, even if the cursor moves between pressing and releasing.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                shootAt(e.getX(), e.getY());
            }
        });

        // Sets a basic timer that advances projectiles and repaints on a set interval
        new Timer(64, e -> {
            int w = getWidth();
            int h = getHeight();
            // Advance every projectile and drop the ones that left the screen
            for (ProjectileSprite p : projectiles) {
                p.move(w, h);
            }
            projectiles.removeIf(ProjectileSprite::isDead);
            repaint();
        }).start();
    }

    /*
     * Stores a reference to the wizard sprite so projectiles can originate
     * from its center.
     */
    public void setPlayer(PixelSprite p) {
        this.player = p;
    }

    // Method to add sprites to the game panel
    public void addSprite(Sprite s) {
        this.sprites.add(s);
        // The panel is focusable and is the component that actually receives key
        // events. If a sprite is also a KeyListener, attach it to the panel so it
        // is notified of those key events.
        if (s instanceof KeyListener) {
            addKeyListener((KeyListener) s);
        }
    }

    /*
     * Creates a projectile at the wizard's center and aims it toward the
     * given target point. No-op until the player sprite is set.
     */
    private void shootAt(int targetX, int targetY) {
        if (player == null) {
            return;
        }
        projectiles.add(new ProjectileSprite(ATTACK_IMAGE,
                player.getCenterX(), player.getCenterY(), targetX, targetY));
    }

    // Method that loops through all sprites and draws them every time repaint is called by the timer
    protected void paintComponent(Graphics g) {
        // This super call is required!
        super.paintComponent(g);
        // Loop through sprites and call draw on each
        for (Sprite s : sprites) {
            s.draw((Graphics2D) g, s.getX(), s.getY(), getWidth(), getHeight());
        }
        // Draw projectiles on top of the sprites
        for (ProjectileSprite p : projectiles) {
            p.draw((Graphics2D) g, p.getX(), p.getY(), getWidth(), getHeight());
        }
    }

}
