import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * PixelSprite class
 * An example sprite class that reads from a PNG file and has a default animation
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

class PixelSprite implements Sprite, KeyListener {

    // x y coordinate
    private double x;
    private double y;
    // Image to be rendered
    private BufferedImage image;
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

    /*
     * PixelSprite constructor - takes an image filename, reads the image file and stores it.
     * Sets starting x and y values
     */
    public PixelSprite(String filename, int x, int y) {
        this.x = x;
        this.y = y;
        try {
            image = ImageIO.read(new File(filename));
        } catch (IOException e) {
            e.printStackTrace();
        }
        // Pre-compute the scaled dimensions so the sprite's drawn size is known
        // even before the first draw call (used for projectile/zombie sizing).
        if (image != null) {
            drawW = (int) Math.round(image.getWidth() * SCALE);
            drawH = (int) Math.round(image.getHeight() * SCALE);
        }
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
     * Overrides interface draw method
     * Renders the image centered on the panel. No animation is performed by
     * code because the image files themselves are already animated.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (image == null) {
            return;
        }

        // Compute the scaled dimensions (50% larger than the natural image size)
        drawW = (int) Math.round(image.getWidth() * SCALE);
        drawH = (int) Math.round(image.getHeight() * SCALE);

        // Compute the top-left position that centers the image in the panel
        int px = (frameW - drawW) / 2;
        int py = (frameH - drawH) / 2;

        // Apply the keyboard-driven movement offset on top of the centered position
        px += (int) Math.round(offsetX);
        py += (int) Math.round(offsetY);

        // Track the position used for drawing
        this.x = px;
        this.y = py;

        // Draw the image at the scaled size
        g.drawImage(image, px, py, drawW, drawH, null);
    }

    /*
     * Handles key presses to move the sprite.
     * w = forward (up), s = backward (down), a = left, d = right.
     */
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                offsetY -= MOVE_STEP; // forward / up
                break;
            case KeyEvent.VK_S:
                offsetY += MOVE_STEP; // backward / down
                break;
            case KeyEvent.VK_A:
                offsetX -= MOVE_STEP; // left
                break;
            case KeyEvent.VK_D:
                offsetX += MOVE_STEP; // right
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

