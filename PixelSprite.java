import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * PixelSprite class
 * A sprite that loads an image file (single-frame PNG or multi-frame animated
 * GIF), moves with WASD, and can have its artwork swapped at runtime (used by
 * the upgrade system to switch between the basic wizard and the
 * Fireball/Lightning/Shield variants). When the sprite has multiple frames
 * they are cycled on every tick so the GIF animates continuously. The sprite
 * can also be paused, which freezes both movement and animation while keeping
 * the current frame on screen.
 *
 * @author Marco Bajuyo
 * @version December 10, 2026
 */

class PixelSprite implements Sprite, KeyListener {

    // x y coordinate
    private double x;
    private double y;
    // The decoded frames of the current image (one entry for a PNG)
    private List<BufferedImage> frames = new ArrayList<>();
    // Index of the frame currently being displayed
    private int frameIndex;
    // Ticks accumulated on the current frame before advancing the animation
    private int animationTick;
    // Number of ticks to hold each animation frame before advancing
    private static final int ANIMATION_TICKS_PER_FRAME = 4;
    // Display scale factor (1.5 = 50% larger than the natural image size)
    private static final double SCALE = 1.5;
    // Distance (in pixels) the sprite travels for a single key press
    private static final double MOVE_STEP = 8.0;
    // Cumulative movement offset applied on top of the centered base position
    private double offsetX;
    private double offsetY;
    // Scaled dimensions used in the most recent draw (used to find the center)
    private int drawW;
    private int drawH;
    // When true, key presses are ignored and the animation is frozen
    private boolean paused;
    // Multiplier applied to each key press's movement distance (1.0 = normal,
    // 1.5 = the Speed powerup's 50% faster movement). GamePanel updates it while
    // a speed powerup is active.
    private double speedFactor = 1.0;

    /*
     * PixelSprite constructor - takes an image filename, loads every frame of
     * the image (a PNG yields one frame, an animated GIF yields all of them),
     * and sets starting x and y values
     */
    public PixelSprite(String filename, int x, int y) {
        this.x = x;
        this.y = y;
        loadFrames(filename);
    }

    /*
     * Decodes every frame of the given image file (PNG or animated GIF) into
     * the frames list and pre-computes the scaled dimensions from the first
     * frame so the sprite's drawn size is known even before the first draw.
     */
    private void loadFrames(String filename) {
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
        frameIndex = 0;
        animationTick = 0;
        recomputeSize();
    }

    /*
     * Recomputes the scaled draw dimensions from the first frame. All frames of
     * an animated GIF share the same dimensions, so the first is sufficient.
     */
    private void recomputeSize() {
        if (!frames.isEmpty()) {
            BufferedImage first = frames.get(0);
            drawW = (int) Math.round(first.getWidth() * SCALE);
            drawH = (int) Math.round(first.getHeight() * SCALE);
        }
    }

    /*
     * Swaps the sprite's artwork at runtime (e.g. to the Fireball wizard). The
     * movement offset is preserved so the wizard stays where it currently is.
     */
    public void setImageFile(String filename) {
        loadFrames(filename);
    }

    /*
     * Freezes or unfreezes the sprite: while paused, key presses are ignored
     * and the animation loop does not advance frames.
     */
    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    /*
     * Sets this sprite's movement speed multiplier. A value of 1.0 is the normal
     * step per key press; the Speed powerup uses 1.5 to move 50% faster. Only
     * affects movement, not the displayed animation.
     */
    public void setSpeedFactor(double factor) {
        this.speedFactor = factor;
    }

    // Width of the sprite as it is rendered on screen (post-scale)
    public int getDrawWidth() {
        return drawW;
    }

    // Height of the sprite as it is rendered on screen (post-scale)
    public int getDrawHeight() {
        return drawH;
    }

    /*
     * Advances the animation by one game tick. Called by GamePanel every
     * animation frame; does nothing while paused so the sprite keeps showing
     * the same frame while the game is frozen.
     */
    public void tick() {
        if (paused || frames.size() <= 1) {
            return;
        }
        animationTick++;
        if (animationTick >= ANIMATION_TICKS_PER_FRAME) {
            animationTick = 0;
            frameIndex = (frameIndex + 1) % frames.size();
        }
    }

    /*
     * Overrides interface draw method
     * Renders the current animation frame centered on the panel.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (frames.isEmpty()) {
            return;
        }

        // Compute the scaled dimensions (50% larger than the natural image size)
        BufferedImage frame = frames.get(frameIndex);
        drawW = (int) Math.round(frame.getWidth() * SCALE);
        drawH = (int) Math.round(frame.getHeight() * SCALE);

        // Compute the top-left position that centers the image in the panel
        int px = (frameW - drawW) / 2;
        int py = (frameH - drawH) / 2;

        // Apply the keyboard-driven movement offset on top of the centered position
        px += (int) Math.round(offsetX);
        py += (int) Math.round(offsetY);

        // Track the position used for drawing
        this.x = px;
        this.y = py;

        // Draw the frame at the scaled size
        g.drawImage(frame, px, py, drawW, drawH, null);
    }

    /*
     * Handles key presses to move the sprite.
     * w = forward (up), s = backward (down), a = left, d = right.
     * While paused, input is ignored so the sprite holds its position.
     */
    @Override
    public void keyPressed(KeyEvent e) {
        if (paused) {
            return;
        }
        double step = MOVE_STEP * speedFactor;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                offsetY -= step; // forward / up
                break;
            case KeyEvent.VK_S:
                offsetY += step; // backward / down
                break;
            case KeyEvent.VK_A:
                offsetX -= step; // left
                break;
            case KeyEvent.VK_D:
                offsetX += step; // right
                break;
            default:
                break;
        }
    }

    /*
     * Clears the keyboard-driven movement offset so the next draw recenters the
     * sprite. Used when a level is restarted so the wizard begins centered as it
     * would on a fresh run.
     */
    public void resetPosition() {
        offsetX = 0;
        offsetY = 0;
    }

    // Required by KeyListener; not used for movement.
    @Override
    public void keyReleased(KeyEvent e) {
    }

    // Required by KeyListener; not used for movement.
    @Override
    public void keyTyped(KeyEvent e) {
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

    // Horizontal center of the sprite, used as the projectile spawn point
    public double getCenterX() {
        return this.x + drawW / 2.0;
    }

    // Vertical center of the sprite, used as the projectile spawn point
    public double getCenterY() {
        return this.y + drawH / 2.0;
    }
}
