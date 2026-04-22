package flappybird;

import java.awt.*;
import java.awt.geom.*;

/**
 * Pipe class - represents a pair of vertical pipe obstacles.
 * Each Pipe object contains a top pipe and a bottom pipe with a gap between them.
 */
public class Pipe {

    // ── Dimensions ───────────────────────────────────────────────────────────
    public static final int WIDTH     = 80;
    private static final int CAP_HEIGHT = 30;
    private static final int CAP_EXTRA  = 8;  // how much wider the cap is

    // ── Gap settings ─────────────────────────────────────────────────────────
    private static final int MIN_TOP_Y = 60;  // minimum height of top pipe

    // ── State ────────────────────────────────────────────────────────────────
    private double x;
    private int    topHeight;     // height of the top (downward-facing) pipe
    private int    gapSize;
    private int    screenHeight;
    private boolean scored = false;  // true once the bird has passed this pipe

    // ── Speed (can increase with difficulty) ─────────────────────────────────
    private double speed;

    // ── Colours ─────────────────────────────────────────────────────────────
    private static final Color PIPE_GREEN      = new Color(80, 190, 80);
    private static final Color PIPE_DARK       = new Color(50, 150, 50);
    private static final Color PIPE_HIGHLIGHT  = new Color(130, 220, 100);
    private static final Color CAP_GREEN       = new Color(60, 170, 60);
    private static final Color CAP_DARK        = new Color(40, 130, 40);

    // ────────────────────────────────────────────────────────────────────────

    public Pipe(double startX, int screenHeight, double speed, int targetGapSize) {
        this.x            = startX;
        this.screenHeight = screenHeight;
        this.speed        = speed;
        this.gapSize      = targetGapSize;
        randomiseGap();
    }

    /** Randomise the gap position based on current target size. */
    private void randomiseGap() {
        int maxTopY = screenHeight - gapSize - MIN_TOP_Y - Background.GROUND_HEIGHT - 20; 
        if (maxTopY < MIN_TOP_Y) maxTopY = MIN_TOP_Y;
        topHeight = MIN_TOP_Y + (int)(Math.random() * (maxTopY - MIN_TOP_Y));
    }

    // ── Game-loop update ─────────────────────────────────────────────────────

    public void update() {
        x -= speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean isOffScreen() {
        return x + WIDTH < 0;
    }

    // ── Rendering ────────────────────────────────────────────────────────────

    public void draw(Graphics2D g2) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Exact sub-pixel translation for perfectly smooth frame-independent-feeling motion
        g.translate(x, 0);

        // ── Top pipe (hangs down from top of screen) ──
        drawPipeSegment(g, 0, 0, WIDTH, topHeight, true);

        // ── Bottom pipe (rises from below the gap) ──
        int bottomY = topHeight + gapSize;
        drawPipeSegment(g, 0, bottomY, WIDTH, screenHeight - bottomY, false);

        g.dispose();
    }

    /** Draw one pipe shaft + cap. isTop → cap faces downward. Works at relative coords (px=0) */
    private void drawPipeSegment(Graphics2D g, int px, int py, int pw, int ph, boolean isTop) {
        // Shaft
        g.setColor(PIPE_GREEN);
        g.fillRect(px, py, pw, ph);

        // Left shadow strip
        g.setColor(PIPE_DARK);
        g.fillRect(px, py, 8, ph);

        // Right highlight strip
        g.setColor(PIPE_HIGHLIGHT);
        g.fillRect(px + pw - 10, py, 4, ph);

        // Cap
        int capX  = px - CAP_EXTRA;
        int capW  = pw + CAP_EXTRA * 2;
        int capY  = isTop ? py + ph - CAP_HEIGHT : py;

        g.setColor(CAP_GREEN);
        g.fillRoundRect(capX, capY, capW, CAP_HEIGHT, 8, 8);

        g.setColor(CAP_DARK);
        g.fillRoundRect(capX, capY, 10, CAP_HEIGHT, 8, 8);

        g.setColor(new Color(130, 220, 100));
        g.fillRoundRect(capX + capW - 14, capY, 5, CAP_HEIGHT, 4, 4);

        // Cap outline
        g.setColor(PIPE_DARK.darker());
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(capX, capY, capW, CAP_HEIGHT, 8, 8);
    }

    // ── Collision ────────────────────────────────────────────────────────────

    public boolean collidesWith(Bird bird) {
        Rectangle birdRect = bird.getBounds();
        return getTopBounds().intersects(birdRect) ||
               getBottomBounds().intersects(birdRect);
    }

    public Rectangle getTopBounds() {
        return new Rectangle((int) x, 0, WIDTH, topHeight);
    }

    public Rectangle getBottomBounds() {
        int bottomY = topHeight + gapSize;
        return new Rectangle((int) x, bottomY, WIDTH, screenHeight - bottomY);
    }

    // ── Scoring helper ───────────────────────────────────────────────────────

    public boolean checkScore(Bird bird) {
        if (!scored && bird.getX() + bird.getSize() / 2.0 > x + WIDTH) {
            scored = true;
            return true;
        }
        return false;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public double getX()       { return x; }
    public int    getTopHeight(){ return topHeight; }
    public int    getGapSize() { return gapSize; }
}
