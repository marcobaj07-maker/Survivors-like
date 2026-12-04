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
    // A list of active zombies chasing the player
    private final ArrayList<ZombieSprite> zombies;
    // The wizard sprite, used as the origin point for new projectiles
    private PixelSprite player;
    // Filename of the attack image used for projectiles
    private static final String ATTACK_IMAGE = "WizardBasicAttack.png";
    // Filename of the animated zombie sprite sheet (a multi-frame GIF)
    private static final String ZOMBIE_IMAGE = "Zombie.gif";
    // How often a new zombie spawns, in milliseconds (7 seconds)
    private static final int ZOMBIE_SPAWN_INTERVAL_MS = 7000;
    // Zombies are drawn 20% larger than the player sprite
    private static final double ZOMBIE_SIZE_FACTOR = 1.2;
    // Source of randomness for picking spawn edges/positions
    private final java.util.Random random = new java.util.Random();

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        projectiles = new ArrayList<>();
        zombies = new ArrayList<>();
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

        // Sets a basic timer that advances projectiles, chases zombies, and
        // repaints on a set interval
        new Timer(64, e -> {
            int w = getWidth();
            int h = getHeight();
            // Advance every projectile and drop the ones that left the screen
            for (ProjectileSprite p : projectiles) {
                p.move(w, h);
            }
            projectiles.removeIf(ProjectileSprite::isDead);
            // Make every zombie chase the player's current center
            if (player != null) {
                double px = player.getCenterX();
                double py = player.getCenterY();
                for (ZombieSprite z : zombies) {
                    z.move(px, py);
                }
            }
            repaint();
        }).start();

        // Spawn a new zombie at a random screen edge every 7 seconds
        new Timer(ZOMBIE_SPAWN_INTERVAL_MS, e -> spawnZombie()).start();
    }

    /*
     * Creates a zombie at a random position along one of the four screen edges.
     * The zombie is sized 20% larger than the player sprite. No-op until the
     * player sprite is set (needed to determine the size and to be chasable).
     */
    private void spawnZombie() {
        // Do not spawn while the game screen is hidden (e.g. sitting on the
        // title screen), otherwise zombies pile up off-screen and all chase the
        // player's unpainted default position when the game is finally shown.
        if (player == null || !isShowing()) {
            return;
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        int size = (int) Math.round(player.getDrawWidth() * ZOMBIE_SIZE_FACTOR);

        // Pick one of the four edges at random and place the zombie's center on it
        double spawnX;
        double spawnY;
        switch (random.nextInt(4)) {
            case 0: // top edge
                spawnX = random.nextInt(w);
                spawnY = 0;
                break;
            case 1: // right edge
                spawnX = w;
                spawnY = random.nextInt(h);
                break;
            case 2: // bottom edge
                spawnX = random.nextInt(w);
                spawnY = h;
                break;
            default: // left edge
                spawnX = 0;
                spawnY = random.nextInt(h);
                break;
        }
        zombies.add(new ZombieSprite(ZOMBIE_IMAGE, spawnX, spawnY, size));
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
        // Draw zombies on top of the sprites
        for (ZombieSprite z : zombies) {
            z.draw((Graphics2D) g, z.getX(), z.getY(), getWidth(), getHeight());
        }
        // Draw projectiles on top of everything else
        for (ProjectileSprite p : projectiles) {
            p.draw((Graphics2D) g, p.getX(), p.getY(), getWidth(), getHeight());
        }
    }

}
