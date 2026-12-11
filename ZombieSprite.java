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
 * @author Marco Bajuyo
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

    // Multiplier applied to this zombie's speed (1.0 = normal, 0.5 = slowed).
    // GamePanel updates it every tick so abilities like the Shield aura can
    // slow nearby zombies.
    private double speedFactor = 1.0;

    // The sprite art has transparent margins and the visible body is not
    // centered in the image box, so collisions computed from the box center
    // sit above/left of the body and only the "upper portion" of a zombie ever
    // registers a hit. bodyOffX/bodyOffY are fractional offsets (-0.5..0.5 of
    // the drawn size) from the box center to the center of the opaque body,
    // measured once from the first frame, and used by getCenterX/getCenterY so
    // hit detection lines up with what is actually visible on screen.
    private double bodyOffX;
    private double bodyOffY;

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
            computeBodyOffset(first);
        }

        // Center the spawn point on (startX, startY)
        this.x = startX - drawW / 2.0;
        this.y = startY - drawH / 2.0;
    }

    /*
     * Measures the bounding box of the frame's non-transparent pixels and stores
     * the offset from the frame's geometric center to that box's center as a
     * fraction of the frame size. getCenterX/getCenterY apply this so the
     * collision point matches the zombie's visible body rather than its padded
     * image box.
     */
    private void computeBodyOffset(BufferedImage frame) {
        int w = frame.getWidth();
        int h = frame.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                if ((frame.getRGB(px, py) >>> 24) > 20) {
                    if (px < minX) minX = px;
                    if (px > maxX) maxX = px;
                    if (py < minY) minY = py;
                    if (py > maxY) maxY = py;
                }
            }
        }
        // If the frame is fully transparent, fall back to the box center.
        if (maxX < minX || maxY < minY) {
            bodyOffX = 0;
            bodyOffY = 0;
            return;
        }
        double bodyCx = (minX + maxX) / 2.0;
        double bodyCy = (minY + maxY) / 2.0;
        bodyOffX = (bodyCx - w / 2.0) / w;
        bodyOffY = (bodyCy - h / 2.0) / h;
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
            double speed = ProjectileSprite.getSpeed() * 0.2 * speedFactor;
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

    // Sets this zombie's speed multiplier (1.0 = normal, 0.5 = half speed).
    public void setSpeedFactor(double factor) {
        this.speedFactor = factor;
    }

    // Horizontal center of the zombie's visible body (box center adjusted by the
    // measured opaque offset).
    public double getCenterX() {
        return x + drawW / 2.0 + bodyOffX * drawW;
    }

    // Vertical center of the zombie's visible body (box center adjusted by the
    // measured opaque offset).
    public double getCenterY() {
        return y + drawH / 2.0 + bodyOffY * drawH;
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
