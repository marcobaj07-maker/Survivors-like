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
 * TimerSprite class
 * A sprite that displays one frame of an animated GIF at a time, centered
 * horizontally at the top of the screen. The frame is advanced externally
 * (by GamePanel) every 4 seconds to act as a 2-minute countdown timer.
 *
 * @author Marco Bajuyo
 * @version December 5, 2026
 */
class TimerSprite implements Sprite {

    // The individual frames decoded from the animated GIF
    private final List<BufferedImage> frames;
    // Index of the frame currently being displayed
    private int frameIndex;
    // Scaled image dimensions
    private int drawW;
    private int drawH;
    // The top-left position used during the most recent draw
    private double x;
    private double y;
    private final int SCALE = 4;

    /*
     * TimerSprite constructor - decodes every frame of the animated GIF and
     * pre-computes the draw dimensions from the first frame.
     */
    public TimerSprite(String filename) {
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

        // All frames share the same dimensions; use the first for sizing
        if (!frames.isEmpty()) {
            BufferedImage first = frames.get(0);
            drawW = first.getWidth() * SCALE;
            drawH = first.getHeight() * SCALE;
        }
    }

    /*
     * Advances to the next frame. Returns true if the frame was advanced,
     * or false if we have already displayed the last frame (timer complete).
     */
    public boolean advanceFrame() {
        if (frames.isEmpty()) {
            return false;
        }
        if (frameIndex < frames.size() - 1) {
            frameIndex++;
            return true;
        }
        return false;
    }

    /*
     * Returns true if the current frame is the last frame in the sequence.
     */
    public boolean isLastFrame() {
        return !frames.isEmpty() && frameIndex >= frames.size() - 1;
    }

    /*
     * Returns the total number of frames loaded from the GIF.
     */
    public int getTotalFrames() {
        return frames.size();
    }

    /*
     * Draws the current frame centered horizontally at the very top of the panel.
     */
    @Override
    public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        if (frames.isEmpty()) {
            return;
        }
        // Center horizontally, pinned to the top (y = -30)
        int px = (frameW - drawW) / 2;
        int py = -30;
        this.x = px;
        this.y = py;

        BufferedImage frame = frames.get(frameIndex);
        g.drawImage(frame, px, py, drawW, drawH, null);
    }

    // Scaled width of the sprite's bounding box
    public int getDrawWidth() {
        return drawW;
    }

    // Scaled height of the sprite's bounding box
    public int getDrawHeight() {
        return drawH;
    }

    @Override
    public double getX() {
        return this.x;
    }

    @Override
    public double getY() {
        return this.y;
    }
}
