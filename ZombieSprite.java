import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * ZombieSprite class
 * An animated sprite built from the several frames of an animated GIF. Each
 * zombie spawns at a random edge of the screen (handled by GamePanel) and then
 * homes in on the player every frame at 20% of the projectile speed.
 *
 * @author Purdue CS
 * @version April 10, 2026
 */
class ZombieSprite implements Sprite {

    // Current top-left draw position (advanced every frame toward the player)
    private double x;
    private double y;
    // The individual frames decoded from the animated GIF
    private final List<BufferedImage> frames;
    // Index of the frame currently being displayed
    private int frameIndex;
    // Number of game ticks to hold each frame before advancing the animation
    private static final int ANIMATION_TICKS_PER_FRAME = 2;
    // Ticks accumulated on the current frame
    private int animationTick;

    // Scaled image dimensions, computed once the first frame is loaded
    private int drawW;
    private int drawH;

    /*
     * ZombieSprite constructor - decodes every frame of the animated GIF, sets
     * the on-screen size (passed in by GamePanel so it can be sized relative to
     * the player), and positions the zombie centered on (startX, startY).
     */
    public ZombieSprite(String filename, double startX, double startY, int size) {
        frames = new ArrayList<>();
        try (ImageInputStream iis = ImageIO.createImageInputStream(new File(filename))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    reader.setInput(iis);
                    int count = reader.getNumImages(true);
                    for (int i = 0; i < count; i++) {
                        frames.add(reader.read(i));
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // All frames are the same dimensions, so use the first one for sizing
        if (!frames.isEmpty()) {
            // Preserve the source aspect ratio while matching the requested size
            BufferedImage first = frames.get(0);
            drawW = size;
            drawH = (int) Math.round(size * (first.getHeight() / (double) first.getWidth()));
        }

        // Center the spawn point on (startX, startY)
        this.x = startX - drawW / 2.0;
        this.y = startY - drawH / 2.0;
    }

    /*
     * Moves the zombie one step toward the given player center. The step
     * distance is 20% of the projectile speed so zombies are slower than shots.
     */
    public void move(double playerCenterX, double playerCenterY) {
        double cx = x + drawW / 2.0;
        double cy = y + drawH / 2.0;

        double dx = playerCenterX - cx;
        double dy = playerCenterY - cy;
        double len = Math.hypot(dx, dy);
        if (len > 0) {
            double speed = ProjectileSprite.getSpeed() * 0.2;
            x += dx / len * speed;
            y += dy / len * speed;
        }

        // Advance the GIF frame on a slower cadence so the animation is visible
        animationTick++;
        if (animationTick >= ANIMATION_TICKS_PER_FRAME) {
            animationTick = 0;
            if (!frames.isEmpty()) {
                frameIndex = (frameIndex + 1) % frames.size();
            }
        }
    }

    /*
     * Overrides interface draw method
     * Renders the current animation frame at the zombie's position.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (frames.isEmpty()) {
            return;
        }
        BufferedImage frame = frames.get(frameIndex);
        g.drawImage(frame, (int) Math.round(x), (int) Math.round(y), drawW, drawH, null);
    }

    // Horizontal center of the zombie
    public double getCenterX() {
        return x + drawW / 2.0;
    }

    // Vertical center of the zombie
    public double getCenterY() {
        return y + drawH / 2.0;
    }

    // Scaled width of the zombie's bounding box
    public int getDrawWidth() {
        return drawW;
    }

    // Scaled height of the zombie's bounding box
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
