import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * ProjectileSprite class
 * A sprite that travels in a straight line from a starting point toward a
 * target point. Once it moves off the edge of the screen it is marked dead so
 * the GamePanel can remove it.
 *
 * @author Marco Bajuyo
 * @version April 10, 2026
 */
class ProjectileSprite implements Sprite {

    // Current top-left draw position (advanced every frame)
    private double x;
    private double y;
    // Per-frame velocity components (constant direction + speed)
    private final double vx;
    private final double vy;
    // Image to be rendered
    private final BufferedImage image;
    // Display scale factor (2.0 = 100% larger than the natural image size)
    private static final double SCALE = 2.0;
    // Distance (in pixels) the projectile advances per frame
    private static final double SPEED = 18.0;

    // Scaled image dimensions, computed once the image is loaded
    private int drawW;
    private int drawH;
    // True once the projectile has left the visible area
    private boolean dead;
    // Multiplier applied to this projectile's per-frame velocity (1.0 = normal,
    // 0.5 = half speed). GamePanel sets it on every shot while the Time powerup
    // is active so player projectiles are slowed alongside the monsters.
    private double speedFactor = 1.0;

    /*
     * ProjectileSprite constructor - reads the image, places the projectile so
     * that its center starts at (startX, startY), and points it toward
     * (targetX, targetY).
     */
    public ProjectileSprite(String filename, double startX, double startY,
                            double targetX, double targetY) {
        BufferedImage img = null;
        try {
            img = ImageIO.read(new File(filename));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.image = img;

        // Compute the scaled size so the sprite can be centered on its start point
        if (image != null) {
            drawW = (int) Math.round(image.getWidth() * SCALE);
            drawH = (int) Math.round(image.getHeight() * SCALE);
        }
        this.x = startX - drawW / 2.0;
        this.y = startY - drawH / 2.0;

        // Normalize the direction from start to target and apply the speed
        double dx = targetX - startX;
        double dy = targetY - startY;
        double len = Math.hypot(dx, dy);
        if (len == 0) {
            len = 1; // avoid divide-by-zero; shoot straight down if clicked on self
            dy = 1;
        }
        this.vx = dx / len * SPEED;
        this.vy = dy / len * SPEED;
    }

    /*
     * Advances the projectile one step and flags it as dead once its center
     * passes the edge of the panel.
     */
    public void move(int frameW, int frameH) {
        // Advance the projectile toward its target (scaled by the speed factor)
        x += vx * speedFactor;
        y += vy * speedFactor;

        // Mark dead once the projectile's center passes the edge of the screen
        double centerX = x + drawW / 2.0;
        double centerY = y + drawH / 2.0;
        if (centerX < 0 || centerY < 0 || centerX > frameW || centerY > frameH) {
            dead = true;
        }
    }

    /*
     * Overrides interface draw method
     * Renders the projectile at its current position.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (image == null) {
            return;
        }
        // Render the projectile at the scaled size
        g.drawImage(image, (int) Math.round(x), (int) Math.round(y), drawW, drawH, null);
    }

    // Whether the projectile has left the visible area and can be removed
    public boolean isDead() {
        return dead;
    }

    // Mark the projectile dead so the GamePanel removes it (e.g. on a hit)
    public void kill() {
        dead = true;
    }

    // Sets this projectile's speed multiplier (1.0 = normal, 0.5 = half speed).
    public void setSpeedFactor(double factor) {
        this.speedFactor = factor;
    }

    // Horizontal center of the projectile
    public double getCenterX() {
        return x + drawW / 2.0;
    }

    // Vertical center of the projectile
    public double getCenterY() {
        return y + drawH / 2.0;
    }

    // Scaled width of the projectile's bounding box
    public int getDrawWidth() {
        return drawW;
    }

    // Scaled height of the projectile's bounding box
    public int getDrawHeight() {
        return drawH;
    }

    // Per-frame travel distance, used by other sprites to match their speed
    public static double getSpeed() {
        return SPEED;
    }

    // Method to get x value for draw
    @Override
    public double getX() {
        return this.x;
    }

    // Method to get y value for draw
    @Override
    public double getY() {
        return this.y;
    }
}
