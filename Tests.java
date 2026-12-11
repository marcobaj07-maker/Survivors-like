import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/*
 * Tests
 *
 * 10 different JUnit tests to make sure the game works properly.
 *
 * Each test exercises the non-GUI game logic: player/enemy movement, projectile
 * and powerup motion, off-screen removal, enemy-vs-projectile collisions, the
 * lives/scoring model, and the win ("timer") and lose ("lives") end conditions.
 * Three of the tests are dedicated to the upgrade system offered at the 60-second
 * mark of every level: the Fireball splash kill, the Lightning chain kill, and the
 * act of applying an upgrade (which swaps the attack image, marks the level as
 * upgraded, and selects the new attack type).
 *
 * A handful of the relevant routines are private inside GamePanel, so the tests
 * reach them through reflection. They never show a window, so no display is
 * needed; every GamePanel is put into its dormant (all-timers-stopped) state
 * immediately after construction so the asynchronous Swing timers cannot
 * interfere with the deterministic assertions below.
 *
 * @author Marco Bajuyo
 * @version 11 Dec 2026
 */
public class Tests {

    // ----- tiny reflection helpers (package-private classes, private fields) -----

    @SuppressWarnings("unchecked")
    private static <T> T get(Object target, String field) throws Exception {
        Field f = findField(target.getClass(), field);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    private static void set(Object target, String field, Object value) throws Exception {
        Field f = findField(target.getClass(), field);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Field findField(Class<?> c, String name) throws Exception {
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object invoke(Object target, String method, Class<?>[] types, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(method, types);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /*
     * Builds a GamePanel and immediately forces it into its dormant state (all
     * timers stopped, gameOver=true) so the level cannot tick behind the test.
     */
    private static GamePanel dormantPanel() {
        GamePanel panel = new GamePanel(Color.GREEN);
        panel.resetGame();
        return panel;
    }

    @SuppressWarnings("unchecked")
    private static <E> List<E> list(Object panel, String field) throws Exception {
        return (List<E>) get(panel, field);
    }

    // ============================================================================
    // 1) MOVEMENT - the player responds to WASD, and the Speed powerup scales it
    // ============================================================================
    @Test
    public void testPlayerMovementAndSpeedFactorTest() throws Exception {
        PixelSprite player = new PixelSprite("WizardBasic.png", 0, 0);
        double ox0 = get(player, "offsetX");
        double oy0 = get(player, "offsetY");

        // Base step is 8 px per key press
        press(player, java.awt.event.KeyEvent.VK_D); // right +8
        press(player, java.awt.event.KeyEvent.VK_W); // up    -8
        assertEquals(ox0 + 8.0, get(player, "offsetX"), 1e-9);
        assertEquals(oy0 - 8.0, get(player, "offsetY"), 1e-9);

        // With a 1.5x speed factor each press moves 12 px instead of 8
        player.setSpeedFactor(1.5);
        double ox1 = get(player, "offsetX");
        press(player, java.awt.event.KeyEvent.VK_A); // left -12
        assertEquals(ox1 - 12.0, get(player, "offsetX"), 1e-9);
    }

    private static void press(PixelSprite p, int keyCode) {
        p.keyPressed(new java.awt.event.KeyEvent(new JPanel(),
                java.awt.event.KeyEvent.KEY_PRESSED, 0, 0, keyCode, Character.MIN_VALUE));
    }

    // ============================================================================
    // 2) MOVEMENT - a projectile travels toward its target and dies off-screen
    // ============================================================================
    @Test
    public void testProjectileTravelsAndExpiresTest() {
        // Fired up-left from just inside the corner: it should leave the screen.
        ProjectileSprite proj = new ProjectileSprite(
                "WizardBasicAttack.png", 5, 5, 0, 0);
        assertFalse(proj.isDead(), "a fresh projectile should not start dead");
        double startX = proj.getCenterX();

        // It moves off its spawn point on the very first step
        proj.move(1000, 1000);
        assertNotEquals(startX, proj.getCenterX(), 1e-6, "projectile must advance");

        // Keep stepping; eventually its center passes the edge and it is removed
        int guard = 0;
        while (!proj.isDead() && guard < 1000) {
            proj.move(1000, 1000);
            guard++;
        }
        assertTrue(proj.isDead(), "projectile must die once it leaves the screen");
    }

    // ============================================================================
    // 3) MOVEMENT - zombies home in on the player (distance keeps shrinking)
    // ============================================================================
    @Test
    public void testZombieChasesPlayerTest() {
        ZombieSprite z = new ZombieSprite("Zombie.gif", 0, 0, 50);
        double px = 200, py = 200;
        double before = Math.hypot(z.getCenterX() - px, z.getCenterY() - py);
        z.move(px, py);
        double after = Math.hypot(z.getCenterX() - px, z.getCenterY() - py);
        assertTrue(after < before, "a zombie must move closer to the player each tick");

        // The Time powerup halves zombie speed: with factor 0.5 the per-tick
        // progress is smaller than at full speed.
        ZombieSprite fast = new ZombieSprite("Zombie.gif", 0, 0, 50);
        ZombieSprite slow = new ZombieSprite("Zombie.gif", 0, 0, 50);
        slow.setSpeedFactor(0.5);
        fast.move(px, py);
        slow.move(px, py);
        double fastDist = Math.hypot(fast.getCenterX() - px, fast.getCenterY() - py);
        double slowDist = Math.hypot(slow.getCenterX() - px, slow.getCenterY() - py);
        assertTrue(slowDist > fastDist,
                "half speed should leave the zombie farther from the player");
    }

    // ============================================================================
    // 4) MOVEMENT - enemy arrows travel at half the player's projectile speed
    // ============================================================================
    @Test
    public void testArrowMovesAtHalfProjectileSpeedTest() {
        ProjectileSprite bullet = new ProjectileSprite(
                "WizardBasicAttack.png", 500, 500, 500, 900); // straight down
        ArrowSprite arrow = new ArrowSprite("arrow.png", 500, 500, 500, 900);

        bullet.move(1000, 1000);
        arrow.move(1000, 1000);

        double bulletStep = bullet.getCenterY() - 500;
        double arrowStep = arrow.getCenterY() - 500;
        assertTrue(arrowStep > 0 && bulletStep > 0, "both should advance downward");
        assertEquals(0.5, arrowStep / bulletStep, 1e-6,
                "an arrow advances half as far as a bullet each tick");
    }

    // ============================================================================
    // 5) COLLISION - a basic shot consumes the zombie it strikes
    // ============================================================================
    @Test
    public void testBasicProjectileKillsHitZombieTest() throws Exception {
        GamePanel panel = dormantPanel();
        set(panel, "attackType", "basic");

        List<ZombieSprite> zombies = list(panel, "zombies");
        List<ProjectileSprite> projectiles = list(panel, "projectiles");

        ZombieSprite struck = new ZombieSprite("Zombie.gif", 400, 400, 50);
        ZombieSprite bystander = new ZombieSprite("Zombie.gif", 5, 5, 50); // far away
        zombies.add(struck);
        zombies.add(bystander);

        // Projectile centered exactly on the struck zombie guarantees overlap
        projectiles.add(new ProjectileSprite(
                "WizardBasicAttack.png", struck.getCenterX(), struck.getCenterY(),
                struck.getCenterX() + 1, struck.getCenterY()));

        invoke(panel, "checkProjectileZombieCollisions", new Class<?>[] {});

        assertEquals(1, zombies.size(), "basic attack kills only the struck zombie");
        assertTrue(zombies.contains(bystander), "the bystander must survive a basic hit");
        assertTrue(projectiles.isEmpty(), "the projectile is consumed by the kill");
    }

    // ============================================================================
    // 6) SCORING / LOSING - each hit costs a heart; the third ends the game
    // ============================================================================
    @Test
    public void testLivesDepleteToGameOverTest() throws Exception {
        GamePanel panel = dormantPanel();
        set(panel, "attackType", "basic"); // no shield dodging; deterministic
        set(panel, "lives", 3);
        set(panel, "gameOver", false);

        AtomicReference<String> cause = new AtomicReference<>();
        panel.setOnGameOver(cause::set);

        invoke(panel, "registerPlayerHit", new Class<?>[] {});
        assertEquals(2, (int) get(panel, "lives"));
        assertFalse((boolean) get(panel, "gameOver"), "still alive with hearts left");

        invoke(panel, "registerPlayerHit", new Class<?>[] {});
        assertEquals(1, (int) get(panel, "lives"));

        invoke(panel, "registerPlayerHit", new Class<?>[] {});
        assertEquals(0, (int) get(panel, "lives"));
        assertTrue((boolean) get(panel, "gameOver"), "losing all hearts ends the game");
        assertEquals("lives", cause.get(), "the lose condition reports the 'lives' cause");
    }

    // ============================================================================
    // 7) WINNING - surviving the countdown ends the game with the 'timer' cause
    // ============================================================================
    @Test
    public void testSurvivingTimerWinsTest() throws Exception {
        GamePanel panel = dormantPanel();
        set(panel, "gameOver", false);
        AtomicReference<String> cause = new AtomicReference<>();
        panel.setOnGameOver(cause::set);

        // Reaching the last timer frame is the win path used by Main.
        invoke(panel, "triggerGameOver", new Class<?>[] { String.class }, "timer");

        assertTrue((boolean) get(panel, "gameOver"), "game must be over after the timer");
        assertEquals("timer", cause.get(), "surviving the timer reports the 'timer' cause");
        assertTrue(list(panel, "zombies").isEmpty(), "gameplay is cleared on the win");
    }

    // ============================================================================
    // 8) UPGRADE - Fireball splash kills everything near the impact point
    // ============================================================================
    @Test
    public void testFireballUpgradeSplashTest() throws Exception {
        GamePanel panel = dormantPanel();
        set(panel, "attackType", "fireball"); // splash radius = 120 px

        List<ZombieSprite> zombies = list(panel, "zombies");
        ZombieSprite impact = new ZombieSprite("Zombie.gif", 400, 400, 50);
        ZombieSprite near = new ZombieSprite("Zombie.gif", 430, 430, 50);  // ~42 px away
        ZombieSprite far = new ZombieSprite("Zombie.gif", 900, 900, 50);   // ~707 px away
        zombies.add(impact);
        zombies.add(near);
        zombies.add(far);

        invoke(panel, "applyAttackEffect", new Class<?>[] { ZombieSprite.class }, impact);

        assertEquals(1, zombies.size(), "only the far zombie should survive the blast");
        assertTrue(zombies.contains(far), "a zombie outside the splash radius lives");
    }

    // ============================================================================
    // 9) UPGRADE - Lightning chains through a connected cluster only
    // ============================================================================
    @Test
    public void testLightningUpgradeChainTest() throws Exception {
        GamePanel panel = dormantPanel();
        set(panel, "attackType", "lightning"); // chain radius = 30 px

        List<ZombieSprite> zombies = list(panel, "zombies");
        // A horizontal chain spaced 25 px apart (within 30), then a gap.
        ZombieSprite a = new ZombieSprite("Zombie.gif", 400, 400, 50);
        ZombieSprite b = new ZombieSprite("Zombie.gif", 425, 400, 50);
        ZombieSprite c = new ZombieSprite("Zombie.gif", 450, 400, 50);
        ZombieSprite lonely = new ZombieSprite("Zombie.gif", 800, 400, 50);
        zombies.add(a);
        zombies.add(b);
        zombies.add(c);
        zombies.add(lonely);

        invoke(panel, "applyAttackEffect", new Class<?>[] { ZombieSprite.class }, a);

        assertEquals(1, zombies.size(), "the chain clears the connected cluster");
        assertTrue(zombies.contains(lonely), "the isolated zombie is not chained");
    }

    // ============================================================================
    // 10) UPGRADE - choosing an upgrade swaps art, attack type, and the level flag
    // ============================================================================
    @Test
    public void testApplyUpgradeSwapsAttackAndMarksLevelTest() throws Exception {
        GamePanel panel = dormantPanel(); // gameOver is true, so resume is a no-op
        set(panel, "gameOver", true);

        invoke(panel, "applyUpgrade", new Class<?>[] { String.class }, "fireball");

        assertEquals("fireball", get(panel, "attackType"));
        assertEquals("WizardFireballAttack.png", get(panel, "attackImageFile"));
        assertTrue((boolean) get(panel, "upgraded"),
                "applying an upgrade marks the level's second half");

        // A second upgrade choice replaces the first cleanly
        invoke(panel, "applyUpgrade", new Class<?>[] { String.class }, "lightning");
        assertEquals("lightning", get(panel, "attackType"));
        assertEquals("WizardLightningAttack.png", get(panel, "attackImageFile"));
    }
}
