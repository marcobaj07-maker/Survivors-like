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
 * @author Marco Bajuyo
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

    // ----- Upgrade artwork (player animated GIF + attack PNG) per upgrade -----
    private static final String FIREBALL_PLAYER_GIF = "WizardFireball.gif";
    private static final String LIGHTNING_PLAYER_GIF = "WizardLightning.gif";
    private static final String SHIELD_PLAYER_GIF = "WizardShield.gif";
    private static final String FIREBALL_ATTACK_PNG = "WizardFireballAttack.png";
    private static final String LIGHTNING_ATTACK_PNG = "WizardLightningAttack.png";
    // The Shield keeps the basic attack projectile; the shield art is reused only
    // as the aura graphic drawn behind the player.
    private static final String SHIELD_GRAPHIC_PNG = "WizardShieldAttack.png";

    // Radius (pixels) within which a Fireball hit kills all zombies at once
    private static final double FIREBALL_SPLASH_RADIUS = 120.0;
    // Distance (pixels) a Lightning bolt chains from a struck zombie to the next
    private static final double LIGHTNING_CHAIN_RADIUS = 30.0;
    // Radius (pixels) around the player where the Shield aura slows zombies
    private static final double SHIELD_SLOW_RADIUS = 150.0;
    // Fraction of speed applied to zombies inside the Shield aura (0.5 = half)
    private static final double SHIELD_SLOW_FACTOR = 0.5;
    // Probability (0.0-1.0) the Shield lets the player keep a heart when hit
    private static final double SHIELD_DODGE_CHANCE = 0.5;
    // Shield aura graphic is drawn behind the player at this size multiple
    private static final double SHIELD_GRAPHIC_SCALE = 4.0;

    // How long each timer frame is displayed before switching to the next
    private static final int TIMER_FRAME_INTERVAL_MS = 4000;
    // How often a new zombie spawns, in milliseconds (7 seconds)
    private static final int ZOMBIE_SPAWN_INTERVAL_MS = 7000;
    // Zombies are drawn 20% larger than the player sprite
    private static final double ZOMBIE_SIZE_FACTOR = 1.4;
    // Filename of the animated skeleton sprite sheet (a multi-frame GIF)
    private static final String SKELETON_IMAGE = "Skeleton.gif";
    // Filename of the arrow projectile fired by skeletons
    private static final String ARROW_IMAGE = "arrow.png";
    // Skeletons are drawn the same size as zombies
    private static final double SKELETON_SIZE_FACTOR = 1.4;
    // Each skeleton fires an arrow every 3 seconds after spawning
    private static final int SKELETON_FIRE_INTERVAL_MS = 3000;
    // Length of one animation-timer tick, used to convert ms into tick counts
    private static final int ANIMATION_TICK_MS = 64;

    // ----- Powerups -----
    // Filenames for the three powerup collectibles
    private static final String TIME_POWER_IMAGE = "timePower.png";
    private static final String SPEED_POWER_IMAGE = "speedPower.png";
    private static final String HEALTH_POWER_IMAGE = "healthPower.png";
    // How often a powerup appears, in milliseconds (25 seconds)
    private static final int POWERUP_SPAWN_INTERVAL_MS = 25000;
    // How long an uncollected powerup lingers before disappearing (10 seconds)
    private static final int POWERUP_LIFETIME_MS = 10000;
    // How long the Speed and Time powerup effects last once collected (7 seconds).
    // The Health powerup's extra life is permanent and is not governed by this.
    private static final int POWERUP_EFFECT_MS = 7000;
    // The Speed powerup multiplies the player's movement distance per press
    private static final double SPEED_POWER_FACTOR = 1.5;
    // The Time powerup halves the speed of monsters and all projectiles
    private static final double TIME_POWER_FACTOR = 0.5;
    // Lifetime/effect durations expressed in animation ticks
    private static final int POWERUP_LIFETIME_TICKS = POWERUP_LIFETIME_MS / ANIMATION_TICK_MS;
    private static final int POWERUP_EFFECT_TICKS = POWERUP_EFFECT_MS / ANIMATION_TICK_MS;
    // Powerups are drawn slightly smaller than the player sprite
    private static final double POWERUP_SIZE_FACTOR = 1.2;
    // Skeleton spawn intervals (ms) per level/half:
    //   Level 2 second half (after upgrade): every 7s.
    //   Level 3 first half: every 5s. Level 3 second half: every 3.5s.
    private static final int SKELETON_L2_SECOND_MS = 7000;
    private static final int SKELETON_L3_FIRST_MS = 5000;
    private static final int SKELETON_L3_SECOND_MS = 3500;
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
    // How long into a level (ms) the upgrade pause triggers (60 seconds)
    private static final int UPGRADE_PAUSE_AT_MS = 60000;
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
    // One-shot timer that fires at the 60-second mark of each level to pause the
    // game and offer the upgrade. Not repeats(); the single upgrade happens once.
    private final Timer upgradeTimer;
    // Callback fired when the game ends; receives the cause ("timer" or "lives")
    private java.util.function.Consumer<String> onGameOver;
    // Set to true once the game has ended so all timers/listeners stop reacting
    private boolean gameOver;
    // True while the upgrade menu is open: all gameplay is frozen but the level
    // is not ended, so sprites stay visible behind a translucent overlay.
    private boolean paused;
    // The currently selected attack type ("basic", "fireball", "lightning",
    // "shield"). Determines the projectile image and its collision behavior.
    private String attackType = "basic";
    // Filename of the attack image currently used for new projectiles.
    private String attackImageFile = ATTACK_IMAGE;
    // Translucent white panel (with the upgrade buttons) shown during a pause.
    private UpgradeOverlay upgradeOverlay;
    // Number of lives the player has remaining (starts at MAX_LIVES)
    private int lives;
    // The full-health heart image loaded from HEART_IMAGE
    private BufferedImage heartImg;
    // The lost-health heart image loaded from LOST_HEART_IMAGE
    private BufferedImage lostHeartImg;
    // The shield aura graphic (SHIELD_GRAPHIC_PNG) drawn behind the player when
    // the Shield upgrade is active
    private BufferedImage shieldImg;
    // A list of active skeletons chasing the player and firing arrows
    private final ArrayList<SkeletonSprite> skeletons;
    // A list of enemy arrows currently in flight
    private final ArrayList<ArrowSprite> arrows;
    // The periodic skeleton spawner
    private final Timer skeletonSpawnTimer;
    // The level currently being played (1, 2, or 3); drives skeleton spawning.
    private int currentLevel = 1;
    // True once the upgrade has been chosen, marking the level's "second half".
    private boolean upgraded = false;

    // A list of powerups currently on screen waiting to be collected
    private final ArrayList<PowerupSprite> powerups = new ArrayList<>();
    // The periodic powerup spawner (every 25 seconds)
    private Timer powerupSpawnTimer;
    // Animation ticks remaining on the Speed powerup effect (0 = inactive)
    private int speedPowerTicks = 0;
    // Animation ticks remaining on the Time powerup effect (0 = inactive)
    private int timePowerTicks = 0;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        projectiles = new ArrayList<>();
        zombies = new ArrayList<>();
        skeletons = new ArrayList<>();
        arrows = new ArrayList<>();
        gameOver = false;
        paused = false;
        lives = MAX_LIVES;
        setFocusable(true);
        setBackground(color);
        // OverlayLayout lets the upgrade overlay paint on top of the sprites this
        // panel draws itself, and to capture mouse clicks only while it is shown.
        setLayout(new OverlayLayout(this));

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
        // Load the shield aura graphic used by the Shield upgrade
        try {
            shieldImg = ImageIO.read(new File(SHIELD_GRAPHIC_PNG));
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

        // Build the translucent upgrade overlay (hidden until the 60-second mark).
        upgradeOverlay = new UpgradeOverlay();
        add(upgradeOverlay);
        upgradeOverlay.setVisible(false);

        // Pressing anywhere on the game screen fires a projectile from the
        // wizard toward the click position. There is no cooldown between shots.
        // Using mousePressed (instead of mouseClicked) ensures every press
        // registers, even if the cursor moves between pressing and releasing.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (gameOver || paused) {
                    return;
                }
                shootAt(e.getX(), e.getY());
            }
        });

        // Debug/test shortcuts: pressing "v" instantly triggers the win condition
        // (identical to surviving the full countdown) and pressing "x" instantly
        // triggers the lose condition (identical to losing all three hearts).
        // Registered directly on the panel so it works regardless of which sprite
        // is active. Ignored once the game is already over.
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (gameOver) {
                    return;
                }
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_V) {
                    triggerGameOver("timer");
                } else if (e.getKeyCode() == java.awt.event.KeyEvent.VK_X) {
                    triggerGameOver("lives");
                }
            }
        });

        // Sets a basic timer that advances projectiles, chases zombies, and
        // repaints on a set interval
        animationTimer = new Timer(64, e -> {
            if (gameOver || paused) {
                return;
            }
            int w = getWidth();
            int h = getHeight();
            // Advance the wizard's animation (and ignore nothing while playing)
            wizard.tick();
            // The Time powerup halves the speed of all monsters and projectiles
            // (including the player's shots); the Speed powerup makes the player
            // move 50% faster. Recompute this tick's factors from the remaining
            // effect counters (a count of 0 means the effect is inactive).
            if (speedPowerTicks > 0) {
                speedPowerTicks--;
            }
            if (timePowerTicks > 0) {
                timePowerTicks--;
            }
            double timeFactor = timePowerTicks > 0 ? TIME_POWER_FACTOR : 1.0;
            double playerFactor = speedPowerTicks > 0 ? SPEED_POWER_FACTOR : 1.0;
            // The Speed powerup changes movement only, never projectile speed
            wizard.setSpeedFactor(playerFactor);
            // Advance every projectile (slowed by the Time powerup) and drop the
            // ones that left the screen
            for (ProjectileSprite p : projectiles) {
                p.setSpeedFactor(timeFactor);
                p.move(w, h);
            }
            projectiles.removeIf(ProjectileSprite::isDead);
            // Make every zombie chase the player, slowed by the Shield aura (near
            // the player) and by the Time powerup (globally); the two compose.
            if (player != null) {
                double px = player.getCenterX();
                double py = player.getCenterY();
                for (ZombieSprite z : zombies) {
                    double shieldFactor = 1.0;
                    if ("shield".equals(attackType)) {
                        double d = Math.hypot(z.getCenterX() - px, z.getCenterY() - py);
                        shieldFactor = d <= SHIELD_SLOW_RADIUS ? SHIELD_SLOW_FACTOR : 1.0;
                    }
                    z.setSpeedFactor(shieldFactor * timeFactor);
                    z.move(px, py);
                }
            }
            // Make every skeleton chase the player (slowed by the Time powerup)
            // and fire an arrow on cooldown
            if (player != null) {
                double px = player.getCenterX();
                double py = player.getCenterY();
                for (SkeletonSprite sk : skeletons) {
                    sk.setSpeedFactor(timeFactor);
                    sk.move(px, py);
                    if (sk.shouldFireAndReset()) {
                        ArrowSprite a = new ArrowSprite(ARROW_IMAGE,
                                sk.getCenterX(), sk.getCenterY(), px, py);
                        a.setSpeedFactor(timeFactor);
                        arrows.add(a);
                    }
                }
            }
            // Advance every enemy arrow (slowed by the Time powerup) and drop the
            // ones that left the screen
            int aw = getWidth();
            int ah = getHeight();
            for (ArrowSprite a : arrows) {
                a.setSpeedFactor(timeFactor);
                a.move(aw, ah);
            }
            arrows.removeIf(ArrowSprite::isDead);
            // Remove any zombie struck by a projectile (and that projectile)
            checkProjectileZombieCollisions();
            // Remove any skeleton struck by a projectile (and that projectile)
            checkProjectileSkeletonCollisions();
            // Remove any enemy arrow struck by a player projectile (and that arrow)
            checkProjectileArrowCollisions();
            // Check whether any zombie has collided with the player
            checkZombiePlayerCollisions();
            // Check whether any skeleton or arrow has collided with the player
            checkSkeletonPlayerCollisions();
            checkArrowPlayerCollisions();
            // Age every powerup, apply any collection effect, and drop the ones
            // that lingered past their lifetime without being collected
            for (PowerupSprite pu : powerups) {
                pu.tick();
            }
            checkPowerupCollisions();
            powerups.removeIf(pu -> pu.isExpired(POWERUP_LIFETIME_TICKS));
            repaint();
        });
        animationTimer.start();

        // Spawn a new zombie at a random screen edge every 7 seconds
        zombieSpawnTimer = new Timer(ZOMBIE_SPAWN_INTERVAL_MS, e -> {
            if (!gameOver && !paused) {
                spawnZombie();
            }
        });
        zombieSpawnTimer.start();

        // The skeleton spawner is created here but its interval and started/stopped
        // state are driven by startLevel/applyUpgrade depending on the level and
        // whether the upgrade has been chosen (the "second half" of a level).
        skeletonSpawnTimer = new Timer(SKELETON_L2_SECOND_MS, e -> {
            if (!gameOver && !paused) {
                spawnSkeleton();
            }
        });
        skeletonSpawnTimer.setRepeats(true);

        // Spawn a powerup at a random on-screen location every 25 seconds. It is
        // started/stopped alongside the rest of the level timers in
        // startLevel/clearToDormantState so nothing appears on the title screen.
        powerupSpawnTimer = new Timer(POWERUP_SPAWN_INTERVAL_MS, e -> {
            if (!gameOver && !paused) {
                spawnPowerup();
            }
        });
        powerupSpawnTimer.setRepeats(true);

        // Advance the countdown timer by one GIF frame every 4 seconds, but
        // only while the game screen is actually visible. When the tick fires
        // while the last frame is already showing, that means the last frame
        // has been on screen for its full 4-second window: end the game.
        countdownTimer = new Timer(TIMER_FRAME_INTERVAL_MS, e -> {
            if (gameOver || paused || !isShowing()) {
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

        // Fire once, 60 seconds into each level, to open the upgrade menu.
        upgradeTimer = new Timer(UPGRADE_PAUSE_AT_MS, e -> enterUpgradePause());
        upgradeTimer.setRepeats(false);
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
        skeletonSpawnTimer.stop();
        powerupSpawnTimer.stop();
        countdownTimer.stop();
        upgradeTimer.stop();

        sprites.clear();
        projectiles.clear();
        zombies.clear();
        skeletons.clear();
        arrows.clear();
        powerups.clear();

        // No powerup effects carry over between levels
        speedPowerTicks = 0;
        timePowerTicks = 0;
        wizard.setSpeedFactor(1.0);

        gameOver = true;
        paused = false;
        lives = MAX_LIVES;
        upgraded = false;
        // A fresh level always begins with the basic wizard and basic attack.
        attackType = "basic";
        attackImageFile = ATTACK_IMAGE;
        wizard.setImageFile(PLAYER_IMAGE);
        wizard.setPaused(false);
        if (upgradeOverlay != null) {
            upgradeOverlay.setVisible(false);
        }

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
        paused = false;

        // Apply this level's background color when one was requested.
        if (background != null) {
            setBackground(background);
        }

        // Scale the zombie spawner's interval by the requested multiplier.
        zombieSpawnMultiplier = spawnMultiplier;
        currentLevel = levelFromMultiplier(spawnMultiplier);
        int spawnDelay = (int) (ZOMBIE_SPAWN_INTERVAL_MS / zombieSpawnMultiplier);
        zombieSpawnTimer.setDelay(spawnDelay);
        zombieSpawnTimer.setInitialDelay(spawnDelay);
animationTimer.start();
zombieSpawnTimer.start();
countdownTimer.start();
// Powerups appear every 25 seconds for the whole level.
powerupSpawnTimer.setDelay(POWERUP_SPAWN_INTERVAL_MS);
powerupSpawnTimer.setInitialDelay(POWERUP_SPAWN_INTERVAL_MS);
powerupSpawnTimer.start();
// Arm the one-shot upgrade pause for the 60-second mark of this level.
upgradeTimer.setInitialDelay(UPGRADE_PAUSE_AT_MS);
upgradeTimer.start();
// Skeleton spawning depends on the level and (not yet) the upgrade.
configureSkeletonSpawning();

repaint();
}

/*
* Maps a level's zombie-spawn speed multiplier to its level number so the
* skeleton schedule can be chosen without the caller passing the number
* explicitly: 1.0 -> Level 1, 2.0 -> Level 2, 4.0 -> Level 3 (anything else
* defaults to Level 1).
*/
private static int levelFromMultiplier(double multiplier) {
if (Math.abs(multiplier - 4.0) < 0.01) {
    return 3;
}
if (Math.abs(multiplier - 2.0) < 0.01) {
    return 2;
}
return 1;
}


    /*
     * Configures the skeleton spawner for the current level and whether the level
     * is in its first or second half (tracked by upgraded):
     *   - Level 1: no skeletons at all.
     *   - Level 2: no skeletons in the first half; every 7s once upgraded.
     *   - Level 3: every 5s in the first half; every 3.5s once upgraded.
     * In all skeleton cases they spawn alongside the already-running zombies.
     */
    private void configureSkeletonSpawning() {
        int interval;
        boolean enabled;
        if (currentLevel == 3) {
            enabled = true;
            interval = upgraded ? SKELETON_L3_SECOND_MS : SKELETON_L3_FIRST_MS;
        } else if (currentLevel == 2) {
            enabled = upgraded;
            interval = SKELETON_L2_SECOND_MS;
        } else {
            enabled = false;
            interval = SKELETON_L2_SECOND_MS;
        }
        if (enabled && !gameOver) {
            skeletonSpawnTimer.setDelay(interval);
            skeletonSpawnTimer.setInitialDelay(interval);
            skeletonSpawnTimer.start();
        } else {
            skeletonSpawnTimer.stop();
        }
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
     * Freezes all gameplay for the upgrade selection. Every gameplay timer is
     * stopped so nothing moves, spawns, or counts down, the wizard's animation is
     * paused, and the translucent overlay is shown on top of the still-visible
     * sprites. The single 60-second upgrade window means the upgrade timer is
     * left stopped (it does not repeat within a level).
     */
    private void enterUpgradePause() {
        if (gameOver || paused) {
            return;
        }
        paused = true;
        animationTimer.stop();
        zombieSpawnTimer.stop();
        skeletonSpawnTimer.stop();
        powerupSpawnTimer.stop();
        countdownTimer.stop();
        wizard.setPaused(true);
        // Make the translucent veil visible and force a re-layout so
        // OverlayLayout stretches it to the full screen before repainting.
        upgradeOverlay.setVisible(true);
        revalidate();
        repaint();
    }

    /*
     * Applies the chosen upgrade: swaps the wizard to its animated GIF, sets the
     * projectile attack image and behavior, then resumes all gameplay and hides
     * the overlay.
     */
    private void applyUpgrade(String type) {
        attackType = type;
        switch (type) {
            case "fireball":
                wizard.setImageFile(FIREBALL_PLAYER_GIF);
                attackImageFile = FIREBALL_ATTACK_PNG;
                break;
            case "lightning":
                wizard.setImageFile(LIGHTNING_PLAYER_GIF);
                attackImageFile = LIGHTNING_ATTACK_PNG;
                break;
            case "shield":
                wizard.setImageFile(SHIELD_PLAYER_GIF);
                // Shield keeps the basic attack projectile; its aura graphic is
                // drawn behind the player instead (see paintComponent).
                attackImageFile = ATTACK_IMAGE;
                break;
            default:
                break;
        }
        // Choosing the upgrade marks the level's second half, which may enable or
        // accelerate skeleton spawning.
        upgraded = true;
        resumeFromPause();
        configureSkeletonSpawning();
    }

    /*
     * Unfreezes gameplay after an upgrade is chosen: hide the overlay, resume the
     * wizard's animation, and restart the animation/spawn/countdown timers.
     */
    private void resumeFromPause() {
        paused = false;
        upgradeOverlay.setVisible(false);
        revalidate();
        wizard.setPaused(false);
        if (!gameOver) {
            animationTimer.start();
            zombieSpawnTimer.start();
            powerupSpawnTimer.start();
            countdownTimer.start();
        }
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
        skeletonSpawnTimer.stop();
        powerupSpawnTimer.stop();
        countdownTimer.stop();
        upgradeTimer.stop();
        sprites.clear();
        projectiles.clear();
        zombies.clear();
        skeletons.clear();
        arrows.clear();
        powerups.clear();
        if (upgradeOverlay != null) {
            upgradeOverlay.setVisible(false);
        }
        repaint();
        if (onGameOver != null) {
            onGameOver.accept(cause);
        }
    }

    // Fraction of each sprite's bounding box that counts as its "body" for
    // collisions. The GIF/PNG artwork has a lot of transparent margin, so using
    // the full box makes hits trigger early; this shrinks the test to roughly
    // the visible sprite (0.5 = half-width/tall box centered on each sprite).
    private static final double HITBOX_FACTOR = 0.35;

    /*
     * Detects collisions between live projectiles and zombies. Each sprite gets
     * a hitbox centered on its own center, scaled by HITBOX_FACTOR so the
     * transparent image margins don't cause premature hits. When a projectile's
     * hitbox overlaps a zombie's hitbox, the projectile is consumed and the
     * zombies struck depend on the current attack: Fireball kills everything
     * within FIREBALL_SPLASH_RADIUS of the hit, Lightning chains outward
     * killing zombies within LIGHTNING_CHAIN_RADIUS of each struck zombie, and
     * Basic/Shield kill only the directly hit zombie. Uses explicit iterators
     * when removing zombies to avoid ConcurrentModificationException.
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
                    // The hit zombie is removed, and depending on the attack the
                    // effect spreads to nearby zombies.
                    applyAttackEffect(z);
                    break;       // this projectile is consumed by the hit
                }
            }
        }
        // Drop any projectiles that just landed a hit
        projectiles.removeIf(ProjectileSprite::isDead);
    }

    /*
     * Removes the directly-hit zombie and applies the current attack's splash or
     * chain behavior to the rest of the horde. Fireball kills every zombie within
     * FIREBALL_SPLASH_RADIUS of the impact point. Lightning repeatedly kills any
     * zombie within LIGHTNING_CHAIN_RADIUS of a zombie that was just killed,
     * chaining outward until no more zombies are in range. Basic and Shield only
     * remove the single struck zombie.
     */
    private void applyAttackEffect(ZombieSprite hit) {
        double impactX = hit.getCenterX();
        double impactY = hit.getCenterY();
        zombies.remove(hit);

        switch (attackType) {
            case "fireball": {
                // Kill all zombies within the splash radius of the impact point.
                zombies.removeIf(z ->
                        Math.hypot(z.getCenterX() - impactX, z.getCenterY() - impactY)
                                <= FIREBALL_SPLASH_RADIUS);
                break;
            }
            case "lightning": {
                // Chain outward: keep killing any zombie within the chain radius of
                // a zombie that just got struck, until the wave reaches no one new.
                java.util.ArrayDeque<ZombieSprite> frontier = new java.util.ArrayDeque<>();
                frontier.add(hit);
                java.util.Set<ZombieSprite> struck =
                        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                struck.add(hit);
                while (!frontier.isEmpty()) {
                    ZombieSprite src = frontier.poll();
                    double sx = src.getCenterX();
                    double sy = src.getCenterY();
                    for (ZombieSprite z : new ArrayList<>(zombies)) {
                        if (struck.contains(z)) {
                            continue;
                        }
                        if (Math.hypot(z.getCenterX() - sx, z.getCenterY() - sy)
                                <= LIGHTNING_CHAIN_RADIUS) {
                            struck.add(z);
                            frontier.add(z);
                            zombies.remove(z);
                        }
                    }
                }
                break;
            }
            default:
                // "basic" and "shield" strikes only kill the directly hit zombie.
                break;
        }
    }

    /*
     * Detects collisions between zombies and the player using the same
     * HITBOX_FACTOR-scaled hitbox system as projectile-zombie collisions.
     * When a zombie's hitbox overlaps the player's hitbox, the zombie is
     * removed. The Shield upgrade gives the player a SHIELD_DODGE_CHANCE
     * probability of avoiding the heart loss. If a life is lost and lives reach
     * zero, the game ends.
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

        boolean zombieHitPlayer = false;
        for (java.util.Iterator<ZombieSprite> it = zombies.iterator(); it.hasNext();) {
            ZombieSprite z = it.next();
            // Zombie's shrunk half-extents
            double zhw = z.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double zhh = z.getDrawHeight() * HITBOX_FACTOR / 2.0;
            // Axis-aligned overlap between the player and zombie hitboxes
            if (Math.abs(pcx - z.getCenterX()) < (phw + zhw)
                    && Math.abs(pcy - z.getCenterY()) < (phh + zhh)) {
                it.remove(); // zombie is consumed by the collision
                zombieHitPlayer = true;
            }
        }

        if (!zombieHitPlayer) {
            return;
        }

        // The Shield gives a chance to dodge the hit entirely (keep the heart).
        if ("shield".equals(attackType)
                && random.nextDouble() < SHIELD_DODGE_CHANCE) {
            return;
        }

        lives--;
        if (lives <= 0) {
            lives = 0;
            triggerGameOver("lives");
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
     * Creates a skeleton at a random position along one of the four screen edges.
     * Skeletons are sized like zombies and are given a fire-cooldown expressed in
     * animation ticks (SKELETON_FIRE_INTERVAL_MS converted using the animation
     * loop's period) so each fires an arrow roughly every 3 seconds. No-op until
     * the player sprite is set and the game screen is visible.
     */
    private void spawnSkeleton() {
        if (player == null || !isShowing()) {
            return;
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        int size = (int) Math.round(player.getDrawWidth() * SKELETON_SIZE_FACTOR);
        int fireTicks = Math.max(1, SKELETON_FIRE_INTERVAL_MS / ANIMATION_TICK_MS);

        // Pick one of the four edges at random and place the skeleton's center on it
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
        skeletons.add(new SkeletonSprite(SKELETON_IMAGE, spawnX, spawnY, size, fireTicks));
    }

    /*
     * Creates a single powerup at a random on-screen location (kept fully within
     * the panel bounds by an inset) and gives it one of the three types at random.
     * It is sized slightly smaller than the player sprite. No-op until the player
     * sprite is set and the game screen is visible, mirroring the other spawners.
     */
    private void spawnPowerup() {
        if (player == null || !isShowing()) {
            return;
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        int size = (int) Math.round(player.getDrawWidth() * POWERUP_SIZE_FACTOR);

        // Choose one of the three powerup types uniformly at random
        int kind = random.nextInt(3);
        String type;
        String image;
        if (kind == 0) {
            type = "timePower";
            image = TIME_POWER_IMAGE;
        } else if (kind == 1) {
            type = "speedPower";
            image = SPEED_POWER_IMAGE;
        } else {
            type = "healthPower";
            image = HEALTH_POWER_IMAGE;
        }

        // Keep the whole powerup on screen by insetting the center by one size
        int margin = size;
        int maxX = Math.max(margin + 1, w - margin);
        int maxY = Math.max(margin + 1, h - margin);
        double spawnX = margin + random.nextDouble() * (maxX - margin);
        double spawnY = margin + random.nextDouble() * (maxY - margin);

        powerups.add(new PowerupSprite(image, type, spawnX, spawnY, size));
    }

    /*
     * Detects collisions between powerups and the player using the same
     * HITBOX_FACTOR-scaled, body-centered hitboxes as the other collisions. When
     * the player touches a powerup it is collected: it disappears and its effect
     * is applied via applyPowerupEffect.
     */
    private void checkPowerupCollisions() {
        if (player == null || gameOver) {
            return;
        }
        double phw = player.getDrawWidth() * HITBOX_FACTOR / 2.0;
        double phh = player.getDrawHeight() * HITBOX_FACTOR / 2.0;
        double pcx = player.getCenterX();
        double pcy = player.getCenterY();

        for (java.util.Iterator<PowerupSprite> it = powerups.iterator(); it.hasNext();) {
            PowerupSprite pu = it.next();
            double uw = pu.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double uh = pu.getDrawHeight() * HITBOX_FACTOR / 2.0;
            if (Math.abs(pcx - pu.getCenterX()) < (phw + uw)
                    && Math.abs(pcy - pu.getCenterY()) < (phh + uh)) {
                it.remove();
                applyPowerupEffect(pu.getType());
            }
        }
    }

    /*
     * Applies the effect of a collected powerup. The Health powerup grants +1 life
     * (up to MAX_LIVES) permanently. The Speed powerup refreshes a timer that
     * makes the player move 50% faster for POWERUP_EFFECT_TICKS. The Time powerup
     * refreshes a timer that halves the speed of all monsters and projectiles for
     * the same duration. Re-collecting Speed or Time simply restarts its timer.
     */
    private void applyPowerupEffect(String type) {
        switch (type) {
            case "healthPower":
                if (lives < MAX_LIVES) {
                    lives++;
                }
                break;
            case "speedPower":
                speedPowerTicks = POWERUP_EFFECT_TICKS;
                break;
            case "timePower":
                timePowerTicks = POWERUP_EFFECT_TICKS;
                break;
            default:
                break;
        }
    }

    /*
     * Shared helper for applying player damage when an enemy (zombie, skeleton,
     * or arrow) contacts the player. The Shield upgrade gives the player a
     * SHIELD_DODGE_CHANCE probability of keeping the heart. If a life is lost and
     * lives reach zero, the game ends with the "lives" cause.
     */
    private void registerPlayerHit() {
        if ("shield".equals(attackType)
                && random.nextDouble() < SHIELD_DODGE_CHANCE) {
            return;
        }
        lives--;
        if (lives <= 0) {
            lives = 0;
            triggerGameOver("lives");
        }
    }

    /*
     * Detects collisions between live player projectiles and skeletons, using the
     * same HITBOX_FACTOR-scaled, body-centered hitboxes as zombie collisions. A
     * projectile that strikes a skeleton is consumed and the skeleton removed. A
     * basic strike removes only the hit skeleton; Fireball and Lightning also
     * apply their splash/chain behavior to nearby skeletons after first clearing
     * the struck one.
     */
    private void checkProjectileSkeletonCollisions() {
        for (ProjectileSprite p : projectiles) {
            if (p.isDead()) {
                continue;
            }
            double phw = p.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double phh = p.getDrawHeight() * HITBOX_FACTOR / 2.0;
            for (java.util.Iterator<SkeletonSprite> it = skeletons.iterator(); it.hasNext();) {
                SkeletonSprite sk = it.next();
                double shw = sk.getDrawWidth() * HITBOX_FACTOR / 2.0;
                double shh = sk.getDrawHeight() * HITBOX_FACTOR / 2.0;
                if (Math.abs(p.getCenterX() - sk.getCenterX()) < (phw + shw)
                        && Math.abs(p.getCenterY() - sk.getCenterY()) < (phh + shh)) {
                    p.kill();
                    applyAttackEffectToSkeleton(sk);
                    break;
                }
            }
        }
        projectiles.removeIf(ProjectileSprite::isDead);
    }

    /*
     * Removes the directly-hit skeleton and applies the current attack's splash or
     * chain behavior to nearby skeletons, mirroring the zombie version.
     */
    private void applyAttackEffectToSkeleton(SkeletonSprite hit) {
        double impactX = hit.getCenterX();
        double impactY = hit.getCenterY();
        skeletons.remove(hit);

        switch (attackType) {
            case "fireball":
                skeletons.removeIf(sk ->
                        Math.hypot(sk.getCenterX() - impactX, sk.getCenterY() - impactY)
                                <= FIREBALL_SPLASH_RADIUS);
                break;
            case "lightning": {
                java.util.ArrayDeque<SkeletonSprite> frontier = new java.util.ArrayDeque<>();
                frontier.add(hit);
                java.util.Set<SkeletonSprite> struck =
                        java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                struck.add(hit);
                while (!frontier.isEmpty()) {
                    SkeletonSprite src = frontier.poll();
                    double sx = src.getCenterX();
                    double sy = src.getCenterY();
                    for (SkeletonSprite sk : new ArrayList<>(skeletons)) {
                        if (struck.contains(sk)) {
                            continue;
                        }
                        if (Math.hypot(sk.getCenterX() - sx, sk.getCenterY() - sy)
                                <= LIGHTNING_CHAIN_RADIUS) {
                            struck.add(sk);
                            frontier.add(sk);
                            skeletons.remove(sk);
                        }
                    }
                }
                break;
            }
            default:
                break;
        }
    }

    /*
     * Detects collisions between live player projectiles and enemy arrows. When a
     * projectile overlaps an arrow, both are removed so the player can "shoot
     * down" incoming arrows. A single projectile is consumed per hit.
     */
    private void checkProjectileArrowCollisions() {
        for (ProjectileSprite p : projectiles) {
            if (p.isDead()) {
                continue;
            }
            double phw = p.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double phh = p.getDrawHeight() * HITBOX_FACTOR / 2.0;
            for (java.util.Iterator<ArrowSprite> it = arrows.iterator(); it.hasNext();) {
                ArrowSprite a = it.next();
                if (a.isDead()) {
                    continue;
                }
                double ahw = a.getDrawWidth() * HITBOX_FACTOR / 2.0;
                double ahh = a.getDrawHeight() * HITBOX_FACTOR / 2.0;
                if (Math.abs(p.getCenterX() - a.getCenterX()) < (phw + ahw)
                        && Math.abs(p.getCenterY() - a.getCenterY()) < (phh + ahh)) {
                    p.kill();
                    a.kill();
                    break;
                }
            }
        }
        projectiles.removeIf(ProjectileSprite::isDead);
        arrows.removeIf(ArrowSprite::isDead);
    }

    /*
     * Detects collisions between skeletons and the player. On contact the
     * skeleton is consumed and the player takes a hit via registerPlayerHit().
     */
    private void checkSkeletonPlayerCollisions() {
        if (player == null || gameOver) {
            return;
        }
        double phw = player.getDrawWidth() * HITBOX_FACTOR / 2.0;
        double phh = player.getDrawHeight() * HITBOX_FACTOR / 2.0;
        double pcx = player.getCenterX();
        double pcy = player.getCenterY();

        boolean hit = false;
        for (java.util.Iterator<SkeletonSprite> it = skeletons.iterator(); it.hasNext();) {
            SkeletonSprite sk = it.next();
            double shw = sk.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double shh = sk.getDrawHeight() * HITBOX_FACTOR / 2.0;
            if (Math.abs(pcx - sk.getCenterX()) < (phw + shw)
                    && Math.abs(pcy - sk.getCenterY()) < (phh + shh)) {
                it.remove();
                hit = true;
            }
        }
        if (hit) {
            registerPlayerHit();
        }
    }

    /*
     * Detects collisions between enemy arrows and the player. On contact the
     * arrow is consumed and the player takes a hit via registerPlayerHit().
     */
    private void checkArrowPlayerCollisions() {
        if (player == null || gameOver) {
            return;
        }
        double phw = player.getDrawWidth() * HITBOX_FACTOR / 2.0;
        double phh = player.getDrawHeight() * HITBOX_FACTOR / 2.0;
        double pcx = player.getCenterX();
        double pcy = player.getCenterY();

        boolean hit = false;
        for (java.util.Iterator<ArrowSprite> it = arrows.iterator(); it.hasNext();) {
            ArrowSprite a = it.next();
            if (a.isDead()) {
                continue;
            }
            double ahw = a.getDrawWidth() * HITBOX_FACTOR / 2.0;
            double ahh = a.getDrawHeight() * HITBOX_FACTOR / 2.0;
            if (Math.abs(pcx - a.getCenterX()) < (phw + ahw)
                    && Math.abs(pcy - a.getCenterY()) < (phh + ahh)) {
                it.remove();
                hit = true;
            }
        }
        if (hit) {
            registerPlayerHit();
        }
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
     * given target point, using the attack image for the current upgrade.
     * No-op until the player sprite is set.
     */
    private void shootAt(int targetX, int targetY) {
        if (player == null) {
            return;
        }
        projectiles.add(new ProjectileSprite(attackImageFile,
                player.getCenterX(), player.getCenterY(), targetX, targetY));
    }

    // Method that loops through all sprites and draws them every time repaint is called by the timer
    protected void paintComponent(Graphics g) {
        // This super call is required!
        super.paintComponent(g);
        // When the Shield upgrade is active, draw its aura graphic behind the
        // player (so the wizard stays visible on top of it), sized 4x the player.
        if ("shield".equals(attackType) && shieldImg != null && player != null) {
            int sw = (int) Math.round(player.getDrawWidth() * SHIELD_GRAPHIC_SCALE);
            int sh = (int) Math.round(shieldImg.getHeight()
                    * (sw / (double) shieldImg.getWidth()));
            int sx = (int) Math.round(player.getCenterX() - sw / 2.0);
            int sy = (int) Math.round(player.getCenterY() - sh / 2.0);
            g.drawImage(shieldImg, sx, sy, sw, sh, null);
        }
        // Loop through sprites and call draw on each
        for (Sprite s : sprites) {
            s.draw((Graphics2D) g, s.getX(), s.getY(), getWidth(), getHeight());
        }
        // Draw collectible powerups beneath the enemies/projectiles so they read
        // as items lying on the ground that the player walks over to collect
        for (PowerupSprite pu : powerups) {
            pu.draw((Graphics2D) g, pu.getX(), pu.getY(), getWidth(), getHeight());
        }
        // Draw zombies on top of the sprites
        for (ZombieSprite z : zombies) {
            z.draw((Graphics2D) g, z.getX(), z.getY(), getWidth(), getHeight());
        }
        // Draw skeletons on top of the zombies
        for (SkeletonSprite sk : skeletons) {
            sk.draw((Graphics2D) g, sk.getX(), sk.getY(), getWidth(), getHeight());
        }
        // Draw enemy arrows on top of the enemies
        for (ArrowSprite a : arrows) {
            a.draw((Graphics2D) g, a.getX(), a.getY(), getWidth(), getHeight());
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

    /*
     * UpgradeOverlay
     * A translucent white panel that fills the game screen while the game is
     * paused at the 60-second mark. The background is drawn at partial opacity so
     * the frozen sprites remain mostly visible behind it. It shows a centered
     * "Choose your upgrade" heading at the top and three buttons (Fireball,
     * Lightning, Shield) centered horizontally in the middle. Choosing an upgrade
     * applies it and resumes the game.
     */
    private class UpgradeOverlay extends JPanel {
        UpgradeOverlay() {
            setLayout(null);
            setOpaque(false); // we paint our own translucent background

            JLabel heading = new JLabel("Choose your upgrade", SwingConstants.CENTER);
            heading.setFont(new Font("SansSerif", Font.BOLD, 32));
            heading.setForeground(Color.BLACK);

            JButton fireballBtn = new JButton("Fireball");
            JButton lightningBtn = new JButton("Lightning");
            JButton shieldBtn = new JButton("Shield");

            fireballBtn.addActionListener(e -> applyUpgrade("fireball"));
            lightningBtn.addActionListener(e -> applyUpgrade("lightning"));
            shieldBtn.addActionListener(e -> applyUpgrade("shield"));

            add(heading);
            add(fireballBtn);
            add(lightningBtn);
            add(shieldBtn);

            // Lay the children out whenever the overlay is resized to the panel.
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    doLayoutChildren(heading, fireballBtn, lightningBtn, shieldBtn);
                }
            });
        }

        /*
         * Positions the heading at the top-center and the three upgrade buttons in
         * a single row centered both horizontally and vertically within the panel.
         */
        private void doLayoutChildren(JComponent heading, JButton... buttons) {
            int w = getWidth();
            int h = getHeight();
            int headingH = 44;
            heading.setBounds(0, 40, w, headingH);

            int btnW = 140;
            int btnH = 48;
            int gap = 24;
            int totalW = buttons.length * btnW + (buttons.length - 1) * gap;
            int startX = (w - totalW) / 2;
            int btnY = (h - btnH) / 2;
            for (int i = 0; i < buttons.length; i++) {
                buttons[i].setBounds(startX + i * (btnW + gap), btnY, btnW, btnH);
            }
        }

        // Paint the translucent white veil behind the heading and buttons.
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(255, 255, 255, 190));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }

        // Report the parent panel's size in every dimension so OverlayLayout
        // stretches this overlay (the translucent veil + buttons) to fill the
        // whole game screen rather than shrinking to its children.
        @Override
        public Dimension getPreferredSize() {
            return GamePanel.this.getSize();
        }

        @Override
        public Dimension getMinimumSize() {
            return GamePanel.this.getSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return GamePanel.this.getSize();
        }
    }

}
