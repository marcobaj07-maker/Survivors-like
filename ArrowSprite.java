import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * ArrowSprite class
 * A projectile fired by a skeleton that travels in a straight line toward the
 * player at half the speed of the player's attack projectiles. Arrows can be
 * destroyed by the player's own projectiles and damage the player on contact.
 * Once an arrow leaves the screen or is shot down it is marked dead so the
 * GamePanel can remove it.
 *
 * @author Marco Bajuyo
 * @version December 10, 2026
 */
class ArrowSprite implements Sprite {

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
    // Arrows travel at half the player's projectile speed
    private static final double SPEED_FACTOR = 0.5;

    // Scaled image dimensions, computed once the image is loaded
    private int drawW;
    private int drawH;
    // True once the arrow has left the visible area or been shot down
    private boolean dead;
    // Multiplier applied to this arrow's per-frame velocity (1.0 = normal,
    // 0.5 = half speed). GamePanel sets it on every arrow while the Time
    // powerup is active so enemy projectiles are slowed alongside the monsters.
    private double speedFactor = 1.0;

    /*
     * ArrowSprite constructor - reads the image, places the arrow so that its
     * center starts at (startX, startY), and points it toward (targetX, targetY)
     * at half the player projectile speed.
     */
    public ArrowSprite(String filename, double startX, double startY,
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

        // Normalize the direction from start to target and apply the (halved) speed
        double dx = targetX - startX;
        double dy = targetY - startY;
        double len = Math.hypot(dx, dy);
        if (len == 0) {
            len = 1; // avoid divide-by-zero; fire straight down if on top of self
            dy = 1;
        }
        double speed = ProjectileSprite.getSpeed() * SPEED_FACTOR;
        this.vx = dx / len * speed;
        this.vy = dy / len * speed;
    }

    /*
     * Advances the arrow one step and flags it as dead once its center passes the
     * edge of the panel.
     */
    public void move(int frameW, int frameH) {
        x += vx * speedFactor;
        y += vy * speedFactor;

        double centerX = x + drawW / 2.0;
        double centerY = y + drawH / 2.0;
        if (centerX < 0 || centerY < 0 || centerX > frameW || centerY > frameH) {
            dead = true;
        }
    }

    /*
     * Overrides interface draw method
     * Renders the arrow at its current position.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (image == null) {
            return;
        }
        g.drawImage(image, (int) Math.round(x), (int) Math.round(y), drawW, drawH, null);
    }

    // Whether the arrow has left the visible area or been shot down
    public boolean isDead() {
        return dead;
    }

    // Mark the arrow dead so the GamePanel removes it (e.g. when shot by the player)
    public void kill() {
        dead = true;
    }

    // Sets this arrow's speed multiplier (1.0 = normal, 0.5 = half speed).
    public void setSpeedFactor(double factor) {
        this.speedFactor = factor;
    }

    // Horizontal center of the arrow
    public double getCenterX() {
        return x + drawW / 2.0;
    }

    // Vertical center of the arrow
    public double getCenterY() {
        return y + drawH / 2.0;
    }

    // Scaled width of the arrow's bounding box
    public int getDrawWidth() {
        return drawW;
    }

    // Scaled height of the arrow's bounding box
    public int getDrawHeight() {
        return drawH;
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
