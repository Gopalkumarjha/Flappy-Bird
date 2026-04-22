package flappybird;

import java.awt.*;
import java.awt.geom.*;

/**
 * Bird class - represents the player-controlled bird.
 * Handles physics (gravity, velocity), rendering, and collision bounds.
 */
public class Bird {

    // ── Position & Physics ──────────────────────────────────────────────────
    private double x;
    private double y;
    private double velocity;       // pixels per frame (positive = falling)

    private static final double GRAVITY      = 0.6;   // acceleration per frame
    private static final double JUMP_FORCE   = -11.0; // tighter, sharper upward impulse
    private static final double MAX_FALL     = 16.0;  // higher terminal velocity for snappier drop
    private static final int    SIZE         = 36;    // bounding-box side length

    // ── Wing animation ──────────────────────────────────────────────────────
    private int  wingFrame    = 0;
    private int  wingCounter  = 0;
    private static final int WING_SPEED = 4; // frames between wing-flap steps

    // ── Rotation ────────────────────────────────────────────────────────────
    private double angle = 0; // degrees; positive = nose-down

    // ── Colours ─────────────────────────────────────────────────────────────
    private static final Color BODY_COLOR   = new Color(255, 220, 50);
    private static final Color BELLY_COLOR  = new Color(255, 245, 150);
    private static final Color WING_COLOR   = new Color(230, 190, 30);
    private static final Color EYE_COLOR    = Color.WHITE;
    private static final Color PUPIL_COLOR  = new Color(30, 30, 60);
    private static final Color BEAK_COLOR   = new Color(255, 140, 0);

    // ────────────────────────────────────────────────────────────────────────

    public Bird(int startX, int startY) {
        this.x        = startX;
        this.y        = startY;
        this.velocity = 0;
    }

    // ── Game-loop update ─────────────────────────────────────────────────────

    /** Apply gravity and update position. Call once per game tick. */
    public void update() {
        velocity += GRAVITY;
        if (velocity > MAX_FALL) velocity = MAX_FALL;
        y += velocity;

        // Rotate nose up when jumping, nose down when falling
        angle = Math.min(90, Math.max(-30, velocity * 6.5));

        // Wing animation
        wingCounter++;
        if (wingCounter >= WING_SPEED) {
            wingCounter = 0;
            wingFrame   = (wingFrame + 1) % 3; // 0 = mid, 1 = up, 2 = down
        }
    }

    /** Give the bird an upward impulse. */
    public void jump() {
        velocity = JUMP_FORCE;
    }

    /** Reset to starting state. */
    public void reset(int startX, int startY) {
        this.x        = startX;
        this.y        = startY;
        this.velocity = 0;
        this.angle    = 0;
        this.wingFrame   = 0;
        this.wingCounter = 0;
    }

    // ── Rendering ────────────────────────────────────────────────────────────

    public void draw(Graphics2D g2) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Translate + rotate around bird centre
        int cx = (int) x + SIZE / 2;
        int cy = (int) y + SIZE / 2;
        g.translate(cx, cy);
        g.rotate(Math.toRadians(angle));

        int r = SIZE / 2; // radius

        // ── Body ──
        g.setColor(BODY_COLOR);
        g.fillOval(-r, -r, SIZE, SIZE);

        // ── Belly highlight ──
        g.setColor(BELLY_COLOR);
        g.fillOval(-r + 4, 2, SIZE - 10, SIZE / 2 - 2);

        // ── Wing (position depends on wingFrame) ──
        g.setColor(WING_COLOR);
        int wingY = switch (wingFrame) {
            case 1  -> -r - 4;   // up
            case 2  ->  r - 8;   // down
            default ->  0;        // mid
        };
        g.fillRoundRect(-r / 2 - 4, wingY, r + 2, 10, 6, 6);

        // ── Eye white ──
        g.setColor(EYE_COLOR);
        g.fillOval(r / 2 - 4, -r / 2, 14, 14);

        // ── Pupil ──
        g.setColor(PUPIL_COLOR);
        g.fillOval(r / 2 - 1, -r / 2 + 3, 8, 8);

        // ── Beak ──
        int[] bx = { r - 4, r + 12, r - 4 };
        int[] by = { -4,     0,      5 };
        g.setColor(BEAK_COLOR);
        g.fillPolygon(bx, by, 3);
        g.setColor(BEAK_COLOR.darker());
        g.drawLine(r - 4, 0, r + 10, 0); // beak crease

        g.dispose();
    }

    // ── Collision ────────────────────────────────────────────────────────────

    /** Returns a slightly inset rectangle for forgiving hit-detection. */
    public Rectangle getBounds() {
        int inset = 5;
        return new Rectangle((int) x + inset, (int) y + inset,
                             SIZE - inset * 2, SIZE - inset * 2);
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public double getX()        { return x; }
    public double getY()        { return y; }
    public int    getSize()     { return SIZE; }
    public double getVelocity() { return velocity; }
}
