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
 * SkeletonSprite class
 * An animated skeleton enemy built from the frames of an animated GIF. Like a
 * zombie it spawns at a random screen edge (handled by GamePanel) and homes in
 * on the player, but it moves at 25% of the zombie speed and periodically fires
 * an arrow at the player. The number of ticks between shots is supplied by
 * GamePanel so firing stays in lock-step with the game animation loop (and
 * therefore freezes automatically while the game is paused).
 *
 * @author Marco Bajuyo
 * @version December 10, 2026
 */
class SkeletonSprite implements Sprite {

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

    // Skeletons move at 25% of a zombie's speed (a zombie chases at 20% of the
    // projectile speed, so this is 0.25 of that).
    private static final double SKELETON_SPEED_FACTOR = 0.25;

    // Ticks accumulated since the last shot was fired
    private int fireTick;
    // Number of animation ticks between shots
    private final int fireIntervalTicks;

    // The sprite art has transparent margins and the visible body may not be
    // centered in the image box, so collisions computed from the box center can
    // miss the body. bodyOffX/bodyOffY are fractional offsets (-0.5..0.5 of the
    // drawn size) from the box center to the center of the opaque body, measured
    // once from the first frame, and used by getCenterX/getCenterY.
    private double bodyOffX;
    private double bodyOffY;

    // Scaled image dimensions, computed once the first frame is loaded
    private int drawW;
    private int drawH;

    // Multiplier applied to this skeleton's chase speed (1.0 = normal,
    // 0.5 = half speed). GamePanel updates it each tick while the Time powerup
    // is active so skeletons slow down alongside the zombies.
    private double speedFactor = 1.0;

    /*
     * SkeletonSprite constructor - decodes every frame of the animated GIF, sets
     * the on-screen size, positions the skeleton centered on (startX, startY),
     * and stores how many ticks to wait between shots (fireIntervalTicks).
     */
    public SkeletonSprite(String filename, double startX, double startY, int size,
                          int fireIntervalTicks) {
        this.fireIntervalTicks = fireIntervalTicks;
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
     * fraction of the frame size, so getCenterX/getCenterY line up with the
     * visible body rather than the padded image box.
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
     * Moves the skeleton one step toward the given player center at 25% of the
     * zombie chase speed and advances its animation and fire cooldown.
     */
    public void move(double playerCenterX, double playerCenterY) {
        double cx = getCenterX();
        double cy = getCenterY();

        double dx = playerCenterX - cx;
        double dy = playerCenterY - cy;
        double len = Math.hypot(dx, dy);
        if (len > 0) {
            double speed = ProjectileSprite.getSpeed() * 0.2 * SKELETON_SPEED_FACTOR * speedFactor;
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

        // Count toward the next shot
        fireTick++;
    }

    /*
     * Returns true once every fireIntervalTicks ticks have elapsed since the last
     * shot (or since spawning) and resets the cooldown. GamePanel calls this each
     * animation tick and fires a new arrow when it returns true.
     */
    public boolean shouldFireAndReset() {
        if (fireTick >= fireIntervalTicks) {
            fireTick = 0;
            return true;
        }
        return false;
    }

    /*
     * Overrides interface draw method
     * Renders the current animation frame at the skeleton's position.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (frames.isEmpty()) {
            return;
        }
        BufferedImage frame = frames.get(frameIndex);
        g.drawImage(frame, (int) Math.round(x), (int) Math.round(y), drawW, drawH, null);
    }

    // Sets this skeleton's speed multiplier (1.0 = normal, 0.5 = half speed).
    public void setSpeedFactor(double factor) {
        this.speedFactor = factor;
    }

    // Horizontal center of the skeleton's visible body
    public double getCenterX() {
        return x + drawW / 2.0 + bodyOffX * drawW;
    }

    // Vertical center of the skeleton's visible body
    public double getCenterY() {
        return y + drawH / 2.0 + bodyOffY * drawH;
    }

    // Scaled width of the skeleton's bounding box
    public int getDrawWidth() {
        return drawW;
    }

    // Scaled height of the skeleton's bounding box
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
