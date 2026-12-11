import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * PowerupSprite class
 * A collectible powerup that appears at a random spot on the screen (placed by
 * GamePanel). It carries a type - "timePower", "speedPower", or "healthPower" -
 * and renders its matching artwork. The sprite does not move; it simply counts
 * how many animation ticks it has been on screen so GamePanel can make it
 * disappear after its lifetime if the player never touches it.
 *
 * @author Marco Bajuyo
 * @version December 10, 2026
 */
class PowerupSprite implements Sprite {

    // One of "timePower", "speedPower", "healthPower"
    private final String type;
    // Current top-left draw position (fixed; powerups do not move)
    private double x;
    private double y;
    // Image to be rendered
    private final BufferedImage image;
    // Scaled image dimensions, computed once the image is loaded
    private int drawW;
    private int drawH;
    // How many animation ticks this powerup has been alive; GamePanel advances
    // it each frame and removes the powerup once it reaches its lifetime.
    private int ageTicks;

    /*
     * PowerupSprite constructor - reads the image, sizes it to the requested
     * width (preserving the source aspect ratio), and centers it on
     * (startX, startY). The type string identifies which effect to apply on
     * collection.
     */
    public PowerupSprite(String filename, String type, double startX, double startY,
                         int size) {
        this.type = type;
        BufferedImage img = null;
        try {
            img = ImageIO.read(new File(filename));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.image = img;

        if (image != null) {
            drawW = size;
            drawH = (int) Math.round(size * (image.getHeight() / (double) image.getWidth()));
        }

        // Center the spawn point on (startX, startY)
        this.x = startX - drawW / 2.0;
        this.y = startY - drawH / 2.0;
    }

    // The powerup's effect identifier
    public String getType() {
        return type;
    }

    /*
     * Advances this powerup's age by one animation tick. Called by GamePanel
     * every frame so the lifetime counter freezes while the game is paused.
     */
    public void tick() {
        ageTicks++;
    }

    // True once this powerup has been on screen for the given number of ticks
    // without being collected, so GamePanel can remove it.
    public boolean isExpired(int lifetimeTicks) {
        return ageTicks >= lifetimeTicks;
    }

    /*
     * Overrides interface draw method
     * Renders the powerup at its fixed position.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (image == null) {
            return;
        }
        g.drawImage(image, (int) Math.round(x), (int) Math.round(y), drawW, drawH, null);
    }

    // Horizontal center of the powerup
    public double getCenterX() {
        return x + drawW / 2.0;
    }

    // Vertical center of the powerup
    public double getCenterY() {
        return y + drawH / 2.0;
    }

    // Scaled width of the powerup's bounding box
    public int getDrawWidth() {
        return drawW;
    }

    // Scaled height of the powerup's bounding box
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
