import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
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
    // The single persistent player wizard owned by this panel. It is created
    // (and registered as a KeyListener) exactly once in the constructor and
    // reused across level restarts so key listeners are never stacked.
    private PixelSprite wizard;
    // Filename of the wizard (player) sprite
    private static final String PLAYER_IMAGE = "WizardBasic.png";
    // Filename of the attack image used for projectiles
    private static final String ATTACK_IMAGE = "WizardBasicAttack.png";
    // Filename of the animated zombie sprite sheet (a multi-frame GIF)
    private static final String ZOMBIE_IMAGE = "Zombie.gif";
    // Filename of the 2-minute countdown timer sprite sheet (30-frame GIF)
    private static final String TIMER_IMAGE = "Timer.gif";
    // Filename for the full-health heart icon in the HUD
    private static final String HEART_IMAGE = "heart.png";
    // Filename for the lost-health heart icon in the HUD
    private static final String LOST_HEART_IMAGE = "lostHeart.png";
    // How long each timer frame is displayed before switching to the next
    private static final int TIMER_FRAME_INTERVAL_MS = 4000;
    // How often a new zombie spawns, in milliseconds (7 seconds)
    private static final int ZOMBIE_SPAWN_INTERVAL_MS = 7000;
    // Zombies are drawn 20% larger than the player sprite
    private static final double ZOMBIE_SIZE_FACTOR = 1.4;
    // Total number of lives the player starts with
    private static final int MAX_LIVES = 3;
    // Width of each heart icon in the HUD (pixels)
    private static final int HEART_WIDTH = 60;
    // Height of each heart icon in the HUD (pixels)
    private static final int HEART_HEIGHT = 60;
    // Horizontal padding between heart icons
    private static final int HEART_PADDING = -15;
    // Distance from the right edge of the panel to the last heart
    private static final int HEART_MARGIN_RIGHT = 10;
    // Distance from the top edge of the panel to the top of the hearts
    private static final int HEART_MARGIN_TOP = -15;
    // Source of randomness for picking spawn edges/positions
    private final java.util.Random random = new java.util.Random();

    // The countdown-timer sprite drawn at the top-center of the game screen.
    // Not final because each level restart rebuilds it so the countdown
    // resets back to frame 0.
    private TimerSprite timerSprite;
    // The animation loop that moves projectiles and zombies
    private final Timer animationTimer;
    // The periodic zombie spawner
    private final Timer zombieSpawnTimer;
    // How much faster than the base rate zombies spawn on the current level
    // (1.0 = Level 1, 2.0 = Level 2, 4.0 = Level 3). The spawner's delay is the
    // base interval divided by this value, so a larger multiplier means a
    // shorter interval and therefore faster spawning.
    private double zombieSpawnMultiplier = 1.0;
    // The 4-second interval that advances the timer sprite's frame
    private final Timer countdownTimer;
    // Callback fired when the game ends; receives the cause ("timer" or "lives")
    private java.util.function.Consumer<String> onGameOver;
    // Set to true once the game has ended so all timers/listeners stop reacting
    private boolean gameOver;
    // Number of lives the player has remaining (starts at MAX_LIVES)
    private int lives;
    // The full-health heart image loaded from HEART_IMAGE
    private BufferedImage heartImg;
    // The lost-health heart image loaded from LOST_HEART_IMAGE
    private BufferedImage lostHeartImg;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        projectiles = new ArrayList<>();
        zombies = new ArrayList<>();
        gameOver = false;
        lives = MAX_LIVES;
        setFocusable(true);
        setBackground(color);

        // Load the heart icon images for the lives HUD
        try {
            heartImg = ImageIO.read(new File(HEART_IMAGE));
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            lostHeartImg = ImageIO.read(new File(LOST_HEART_IMAGE));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // The countdown timer is always the first entry in the sprite list so it
        // renders above the player but is still removed automatically when the
        // game-over routine clears the sprite list.
        timerSprite = new TimerSprite(TIMER_IMAGE);
        sprites.add(timerSprite);

        // Create the single persistent wizard once and register it as the player.
        // The image is centered on screen by the sprite's draw logic, so the x/y
        // values are placeholders. Registering here (rather than in Main) keeps a
        // one-to-one relationship with its KeyListener across level restarts.
        wizard = new PixelSprite(PLAYER_IMAGE, 0, 0);
        addSprite(wizard);
        setPlayer(wizard);

        // Pressing anywhere on the game screen fires a projectile from the
        // wizard toward the click position. There is no cooldown between shots.
        // Using mousePressed (instead of mouseClicked) ensures every press
        // registers, even if the cursor moves between pressing and releasing.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (gameOver) {
                    return;
                }
                shootAt(e.getX(), e.getY());
            }
        });

        // Sets a basic timer that advances projectiles, chases zombies, and
        // repaints on a set interval
        animationTimer = new Timer(64, e -> {
            if (gameOver) {
                return;
            }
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
            // Remove any zombie struck by a projectile (and that projectile)
            checkProjectileZombieCollisions();
            // Check whether any zombie has collided with the player
            checkZombiePlayerCollisions();
            repaint();
        });
        animationTimer.start();

        // Spawn a new zombie at a random screen edge every 7 seconds
        zombieSpawnTimer = new Timer(ZOMBIE_SPAWN_INTERVAL_MS, e -> {
            if (!gameOver) {
                spawnZombie();
            }
        });
        zombieSpawnTimer.start();

        // Advance the countdown timer by one GIF frame every 4 seconds, but
        // only while the game screen is actually visible. When the tick fires
        // while the last frame is already showing, that means the last frame
        // has been on screen for its full 4-second window: end the game.
        countdownTimer = new Timer(TIMER_FRAME_INTERVAL_MS, e -> {
            if (gameOver || !isShowing()) {
                return;
            }
            if (timerSprite.isLastFrame()) {
                triggerGameOver("timer");
            } else {
                timerSprite.advanceFrame();
                repaint();
            }
        });
        countdownTimer.start();
    }

    /*
     * Registers a callback to invoke when the game ends. The callback receives
     * a string describing the cause: "timer" when the countdown runs out and
     * "lives" when the player has lost all three hearts. Typically used by Main
     * to switch to an "end" screen with the appropriate background color.
     */
    public void setOnGameOver(java.util.function.Consumer<String> action) {
        this.onGameOver = action;
    }

    /*
     * Clears every runtime game state back to the dormant first-run condition:
     * all internal timers are stopped (so nothing moves or spawns behind an
     * inactive card), the sprite/projectile/zombie lists are emptied, lives are
     * refilled, and the countdown is reset. Used both when the game ends and
     * when returning to the title screen, so sprites and functionality are fully
     * off exactly as upon first running.
     */
    private void clearToDormantState() {
        animationTimer.stop();
        zombieSpawnTimer.stop();
        countdownTimer.stop();

        sprites.clear();
        projectiles.clear();
        zombies.clear();

        gameOver = true;
        lives = MAX_LIVES;

        // Rebuild the countdown sprite so its frame reads full again.
        timerSprite = new TimerSprite(TIMER_IMAGE);
        sprites.add(timerSprite);

        // Re-center the persistent wizard for the next level without ever
        // re-registering it, which would stack duplicate KeyListeners.
        wizard.resetPosition();
    }

    /*
     * Restarts the level as if the user had just pressed a Level button on the
     * title screen: clear back to a clean state, then arm and start every
     * timer so a fresh, running level begins immediately.
     */
    public void startLevel() {
        startLevel(1.0, null);
    }

    /*
     * Starts a fresh level with a given zombie-spawn speed multiplier: the base
     * ZOMBIE_SPAWN_INTERVAL_MS is divided by spawnMultiplier to set the spawner's
     * interval, so a larger value spawns zombies faster (2.0 = twice as fast,
     * 4.0 = four times as fast). The first spawn and every subsequent one use the
     * scaled interval.
     */
    public void startLevel(double spawnMultiplier) {
        startLevel(spawnMultiplier, null);
    }

    /*
     * Starts a fresh level with a given zombie-spawn speed multiplier and game
     * background color. A null background leaves the panel's current color
     * unchanged; a non-null one is applied so each level can have its own screen
     * tint. Otherwise identical to startLevel(double).
     */
    public void startLevel(double spawnMultiplier, Color background) {
        clearToDormantState();
        // Restore the active, playable configuration: the wizard is on screen
        // again as a sprite and the game is no longer flagged as over.
        sprites.add(wizard);
        setPlayer(wizard);
        gameOver = false;

        // Apply this level's background color when one was requested.
        if (background != null) {
            setBackground(background);
        }

        // Scale the zombie spawner's interval by the requested multiplier.
        zombieSpawnMultiplier = spawnMultiplier;
        int spawnDelay = (int) (ZOMBIE_SPAWN_INTERVAL_MS / zombieSpawnMultiplier);
        zombieSpawnTimer.setDelay(spawnDelay);
        zombieSpawnTimer.setInitialDelay(spawnDelay);

        animationTimer.start();
        zombieSpawnTimer.start();
        countdownTimer.start();

        repaint();
    }

    /*
     * Resets all sprites and game functionality to the dormant first-run state
     * (used when returning to the title screen). The panel keeps only the
     * countdown sprite (off-screen behind the title card) and all timers are
     * stopped, so nothing runs until the next level starts.
     */
    public void resetGame() {
        clearToDormantState();
        repaint();
    }

    /*
     * Ends all game-screen functionality: stops every internal Swing timer,
     * clears every sprite/projectile/zombie, repaints the (now empty) panel,
     * and notifies any registered game-over callback. The cause parameter is
     * forwarded to the callback so the listener (e.g. Main) can choose the
     * appropriate end-screen styling.
     */
    private void triggerGameOver(String cause) {
        gameOver = true;
        animationTimer.stop();
        zombieSpawnTimer.stop();
        countdownTimer.stop();
        sprites.clear();
        projectiles.clear();
        zombies.clear();
        repaint();
        if (onGameOver != null) {
            onGameOver.accept(cause);
        }
    }

    // Fraction of each sprite's bounding box that counts as its "body" for
    // collisions. The GIF/PNG artwork has a lot of transparent margin, so using
    // the full box makes hits trigger early; this shrinks the test to roughly
    // the visible sprite (0.5 = half-width/tall box centered on each sprite).
    private static final double HITBOX_FACTOR = 0.2;

    /*
     * Detects collisions between live projectiles and zombies. Each sprite gets
     * a hitbox centered on its own center, scaled by HITBOX_FACTOR so the
     * transparent image margins don't cause premature hits. When a projectile's
     * hitbox overlaps a zombie's hitbox, both are removed: the projectile is
     * marked dead and the zombie is dropped from its list. A projectile can only
     * hit one zombie per frame, so it stops checking once it lands a hit. Uses
     * an explicit iterator when removing zombies to avoid a
     * ConcurrentModificationException.
     */
    private void checkProjectileZombieCollisions() {
        for (ProjectileSprite p : projectiles) {
            if (p.isDead()) {
                continue; // already consumed or off-screen this frame
            }
            // Projectile's shrunk half-extents
            double phw = p.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double phh = p.getDrawHeight() * HITBOX_FACTOR / 2.0;
            for (java.util.Iterator<ZombieSprite> it = zombies.iterator(); it.hasNext();) {
                ZombieSprite z = it.next();
                // Zombie's shrunk half-extents
                double zhw = z.getDrawWidth() * HITBOX_FACTOR / 2.0;
                double zhh = z.getDrawHeight() * HITBOX_FACTOR / 2.0;
                // Axis-aligned overlap between the two center-based hitboxes
                if (Math.abs(p.getCenterX() - z.getCenterX()) < (phw + zhw)
                        && Math.abs(p.getCenterY() - z.getCenterY()) < (phh + zhh)) {
                    p.kill();    // projectile is removed on the next sweep
                    it.remove(); // zombie removed immediately
                    break;       // this projectile is consumed by the hit
                }
            }
        }
        // Drop any projectiles that just landed a hit
        projectiles.removeIf(ProjectileSprite::isDead);
    }

    /*
     * Detects collisions between zombies and the player using the same
     * HITBOX_FACTOR-scaled hitbox system as projectile-zombie collisions.
     * When a zombie's hitbox overlaps the player's hitbox, the zombie is
     * removed and a life is lost. If lives reach zero, the game ends.
     */
    private void checkZombiePlayerCollisions() {
        if (player == null || gameOver) {
            return;
        }
        // Player's shrunk half-extents (same hitbox factor as projectiles/zombies)
        double phw = player.getDrawWidth() * HITBOX_FACTOR / 2.0;
        double phh = player.getDrawHeight() * HITBOX_FACTOR / 2.0;
        double pcx = player.getCenterX();
        double pcy = player.getCenterY();

        boolean lifeLost = false;
        for (java.util.Iterator<ZombieSprite> it = zombies.iterator(); it.hasNext();) {
            ZombieSprite z = it.next();
            // Zombie's shrunk half-extents
            double zhw = z.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double zhh = z.getDrawHeight() * HITBOX_FACTOR / 2.0;
            // Axis-aligned overlap between the player and zombie hitboxes
            if (Math.abs(pcx - z.getCenterX()) < (phw + zhw)
                    && Math.abs(pcy - z.getCenterY()) < (phh + zhh)) {
                it.remove(); // zombie is consumed by the collision
                lifeLost = true;
            }
        }

        if (lifeLost) {
            lives--;
            if (lives <= 0) {
                lives = 0;
                triggerGameOver("lives");
            }
        }
    }

    /*
     * Draws the lives HUD in the top-right corner. Hearts are drawn right-to-left:
     * lost hearts (shown as lostHeart.png) are drawn on the left side of the row
     * and remaining hearts (shown as heart.png) on the right side, so the visual
     * reads naturally as hearts being lost from left to right.
     */
    private void drawLivesHud(Graphics2D g) {
        int totalHeartsWidth = MAX_LIVES * HEART_WIDTH + (MAX_LIVES - 1) * HEART_PADDING;
        int startX = getWidth() - HEART_MARGIN_RIGHT - totalHeartsWidth;
        int startY = HEART_MARGIN_TOP;

        // Hearts are drawn left-to-right. The first (leftmost) hearts represent
        // lost lives (lostHeart.png), the remaining ones represent current lives
        // (heart.png). This makes lives deplete left-to-right visually.
        int lostLives = MAX_LIVES - lives;
        for (int i = 0; i < MAX_LIVES; i++) {
            int hx = startX + i * (HEART_WIDTH + HEART_PADDING);
            if (i < lostLives) {
                // This position represents a lost life
                if (lostHeartImg != null) {
                    g.drawImage(lostHeartImg, hx, startY, HEART_WIDTH, HEART_HEIGHT, null);
                }
            } else {
                // This position still has a full heart
                if (heartImg != null) {
                    g.drawImage(heartImg, hx, startY, HEART_WIDTH, HEART_HEIGHT, null);
                }
            }
        }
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
        // Draw the lives HUD (hearts) on top of all game elements
        if (!gameOver) {
            drawLivesHud((Graphics2D) g);
        }
    }

}
