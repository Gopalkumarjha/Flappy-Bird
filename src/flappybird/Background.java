package flappybird;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Background – draws a multi-layer parallax scrolling scene with Day/Night dynamically shifting.
 */
public class Background {

    private final int W;
    private final int H;

    public static final int GROUND_HEIGHT = 70;
    private double groundOffset = 0;
    private static final int SUN_RADIUS = 80;

    private static class Mountain {
        double x;
        int    width, height;
    }
    private final List<Mountain> farMountains = new ArrayList<>();
    private final List<Mountain> nearPines    = new ArrayList<>();

    // ── Score-based Time of Day Palettes ────────────────────────────────────
    
    private static class Palette {
        Color top, mid, bot, sun, far, near;
        Palette(Color t, Color m, Color b, Color s, Color f, Color n) {
            top=t; mid=m; bot=b; sun=s; far=f; near=n;
        }
    }

    private final Palette PALETTE_DUSK = new Palette(
        new Color(26, 11, 46), new Color(180, 58, 107), new Color(253, 141, 103),
        new Color(255, 204, 102, 230), new Color(59, 28, 74), new Color(33, 11, 44)
    );
    
    private final Palette PALETTE_NIGHT = new Palette(
        new Color(5, 5, 20), new Color(15, 20, 60), new Color(40, 50, 90),
        new Color(220, 230, 255, 230), new Color(20, 25, 45), new Color(10, 10, 20)
    );

    private final Palette PALETTE_DAWN = new Palette(
        new Color(70, 90, 130), new Color(200, 120, 100), new Color(255, 180, 120),
        new Color(255, 255, 180, 240), new Color(100, 70, 90), new Color(50, 40, 60)
    );

    private final Palette PALETTE_DAY = new Palette(
        new Color(80, 170, 240), new Color(150, 200, 255), new Color(200, 240, 255),
        new Color(255, 255, 220, 255), new Color(90, 160, 200), new Color(60, 130, 170)
    );

    // Current interpolated colors
    private Color curTop, curMid, curBot, curSun, curFar, curNear;

    private static final Color GROUND_TOP = new Color(0, 255, 204);
    private static final Color GROUND_MID = new Color(43, 20, 68);
    private static final Color GROUND_BOT = new Color(20, 9, 36);

    private static final Random RNG = new Random();
    private int timeScore = 0; // Tracks game progress for time of day

    public Background(int width, int height) {
        this.W = width;
        this.H = height;
        curTop = PALETTE_DUSK.top; curMid = PALETTE_DUSK.mid; curBot = PALETTE_DUSK.bot;
        curSun = PALETTE_DUSK.sun; curFar = PALETTE_DUSK.far; curNear = PALETTE_DUSK.near;
        spawnFarMountains();
        spawnNearPines();
    }

    private void spawnFarMountains() {
        int cx = 0;
        while (cx < W * 2) {
            Mountain m = new Mountain();
            m.x = cx;
            m.width = 200 + RNG.nextInt(150);
            m.height = 100 + RNG.nextInt(80);
            farMountains.add(m);
            cx += m.width - 50;
        }
    }

    private void spawnNearPines() {
        int cx = 0;
        while (cx < W * 2) {
            Mountain m = new Mountain();
            m.x = cx;
            m.width = 80 + RNG.nextInt(60);
            m.height = 60 + RNG.nextInt(50);
            nearPines.add(m);
            cx += m.width / 2;
        }
    }

    public void update(double pipeSpeed, int currentScore) {
        this.timeScore = currentScore;
        updateColors();

        groundOffset = (groundOffset + pipeSpeed) % 40;

        double farSpeed = pipeSpeed * 0.2;
        for (Mountain m : farMountains) m.x -= farSpeed;
        if (!farMountains.isEmpty() && farMountains.get(0).x + farMountains.get(0).width < 0) {
            Mountain removed = farMountains.remove(0);
            Mountain last = farMountains.get(farMountains.size() - 1);
            removed.x = last.x + last.width - 50;
            removed.height = 100 + RNG.nextInt(80);
            removed.width = 200 + RNG.nextInt(150);
            farMountains.add(removed);
        }

        double nearSpeed = pipeSpeed * 0.6;
        for (Mountain m : nearPines) m.x -= nearSpeed;
        if (!nearPines.isEmpty() && nearPines.get(0).x + nearPines.get(0).width < 0) {
            Mountain removed = nearPines.remove(0);
            Mountain last = nearPines.get(nearPines.size() - 1);
            removed.x = last.x + last.width / 2;
            removed.height = 60 + RNG.nextInt(50);
            removed.width = 80 + RNG.nextInt(60);
            nearPines.add(removed);
        }
    }

    private void updateColors() {
        // Transition times based on score
        Palette target;
        if (timeScore < 10) target = PALETTE_DUSK;
        else if (timeScore < 25) target = PALETTE_NIGHT;
        else if (timeScore < 40) target = PALETTE_DAWN;
        else target = PALETTE_DAY;

        // Lerp towards target
        curTop = lerp(curTop, target.top, 0.02f);
        curMid = lerp(curMid, target.mid, 0.02f);
        curBot = lerp(curBot, target.bot, 0.02f);
        curSun = lerp(curSun, target.sun, 0.02f);
        curFar = lerp(curFar, target.far, 0.02f);
        curNear= lerp(curNear, target.near, 0.02f);
    }

    private Color lerp(Color a, Color b, float fraction) {
        int red   = (int)(a.getRed()   + (b.getRed()   - a.getRed())   * fraction);
        int green = (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * fraction);
        int blue  = (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * fraction);
        int alpha = (int)(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * fraction);
        return new Color(red, green, blue, alpha);
    }

    public void draw(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawSky(g);
        
        // Stars during night
        if (curTop.getBlue() > curTop.getRed() && curTop.getRed() < 50) {
            g.setColor(new Color(255, 255, 255, (int)(150 * (50-curTop.getRed())/50.0)));
            g.fillOval(W/4, H/5, 2, 2);
            g.fillOval(W - 100, H/4, 3, 3);
            g.fillOval(W/2 + 50, H/8, 2, 2);
        }

        drawSun(g);
        drawFarMountains(g);
        drawNearPines(g);
        drawGround(g);
    }

    private void drawSky(Graphics2D g) {
        float[] dist = {0.0f, 0.6f, 1.0f};
        Color[] colors = {curTop, curMid, curBot};
        LinearGradientPaint gp = new LinearGradientPaint(0, 0, 0, H - GROUND_HEIGHT, dist, colors);
        g.setPaint(gp);
        g.fillRect(0, 0, W, H - GROUND_HEIGHT);
    }

    private void drawSun(Graphics2D g) {
        g.setColor(curSun);
        int sunY = H - GROUND_HEIGHT - 80;
        int sunX = W / 2 - SUN_RADIUS + 50;
        g.fillOval(sunX, sunY, SUN_RADIUS * 2, SUN_RADIUS * 2);
        g.setColor(new Color(curSun.getRed(), curSun.getGreen(), curSun.getBlue(), 80)); 
        g.fillOval(sunX - 10, sunY - 10, (SUN_RADIUS + 10) * 2, (SUN_RADIUS + 10) * 2);
    }

    private void drawFarMountains(Graphics2D g) {
        g.setColor(curFar);
        int baseY = H - GROUND_HEIGHT;
        for (Mountain m : farMountains) {
            int[] xs = { (int)m.x, (int)(m.x + m.width / 2), (int)(m.x + m.width) };
            int[] ys = { baseY, baseY - m.height, baseY };
            g.fillPolygon(xs, ys, 3);
        }
    }

    private void drawNearPines(Graphics2D g) {
        g.setColor(curNear);
        int baseY = H - GROUND_HEIGHT;
        for (Mountain m : nearPines) {
            int cx = (int)(m.x + m.width / 2);
            int[] xs = { cx - m.width / 2, cx, cx + m.width / 2 };
            int[] ys = { baseY, baseY - m.height, baseY };
            g.fillPolygon(xs, ys, 3);
        }
    }

    private void drawGround(Graphics2D g) {
        int groundY = H - GROUND_HEIGHT;
        GradientPaint dirt = new GradientPaint(0, groundY + 4, GROUND_MID, 0, H, GROUND_BOT);
        g.setPaint(dirt);
        g.fillRect(0, groundY, W, GROUND_HEIGHT);

        g.setColor(GROUND_TOP);
        g.fillRect(0, groundY, W, 6);

        g.setColor(new Color(180, 58, 107, 180)); 
        g.setStroke(new BasicStroke(3f));
        int spacing = 30;
        int startX = - (int) groundOffset * 2 - H; 
        for (int x = startX; x < W + H; x += spacing) {
            g.drawLine(x, groundY + 6, x - GROUND_HEIGHT, H);
        }
        g.setStroke(new BasicStroke(1f));
        
        g.setColor(new Color(255, 255, 255, 120));
        g.fillRect(0, groundY, W, 2);
    }

    public int getGroundY() { return H - GROUND_HEIGHT; }
}
