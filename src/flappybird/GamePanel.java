package flappybird;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * GamePanel – the central game component with selectable difficulty modes.
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {

    public static final int WIDTH  = 480;
    public static final int HEIGHT = 640;

    private static final int TICK_MS = 1000 / 60;
    private final Timer gameTimer;

    private enum State { START, PLAYING, PAUSED, GAME_OVER }
    private State state = State.START;

    private final Bird             bird;
    private final Background       background;
    private final HighScoreManager scoreManager;
    private final SoundManager     sound;

    private final List<Pipe> pipes = new ArrayList<>();
    private static final int PIPE_SPACING = 220; 
    
    // Difficulty
    private int selectedDifficulty = 0; // 0=EASY, 1=MED, 2=HARD
    private double currentPipeSpeed = 3.0;
    private int    currentGapSize   = 180;

    private int score     = 0;
    private boolean newHighScore = false;

    private final BufferedImage offscreen; 
    private float       flashAlpha  = 0f;  
    private int         shakeAmount = 0;   
    private int         shakeX = 0;

    // Transitions
    private float screenFadeAlpha = 1.0f; 

    private int   scorePopY    = 0;
    private float scorePopAlpha = 0f;

    private static final Font FONT_HUGE   = new Font("Arial Black", Font.BOLD, 64);
    private static final Font FONT_LARGE  = new Font("Arial Black", Font.BOLD, 40);
    private static final Font FONT_MEDIUM = new Font("Arial Rounded MT Bold", Font.PLAIN, 26);
    private static final Font FONT_SMALL  = new Font("Arial Rounded MT Bold", Font.PLAIN, 18);
    private static final Font FONT_TINY   = new Font("Arial", Font.BOLD, 14);

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);

        offscreen = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);

        background   = new Background(WIDTH, HEIGHT);
        bird         = new Bird(WIDTH / 4, HEIGHT / 2);
        scoreManager = new HighScoreManager();
        sound        = new SoundManager();

        gameTimer = new Timer(TICK_MS, this);
        gameTimer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == State.PLAYING) {
            update();
        } else if (state == State.START || state == State.GAME_OVER) {
            background.update(1.0, score);
        }
        
        if (screenFadeAlpha > 0) {
            screenFadeAlpha = Math.max(0, screenFadeAlpha - 0.05f);
        }
        
        repaint();
    }

    private void update() {
        background.update(currentPipeSpeed, score);
        bird.update();
        managePipes();

        for (Pipe p : pipes) {
            p.update();
        }

        if (bird.getY() + bird.getSize() >= background.getGroundY()) {
            triggerGameOver();
            return;
        }

        if (bird.getY() < -50) {
            triggerGameOver();
            return;
        }

        for (Pipe p : pipes) {
            if (p.collidesWith(bird)) {
                triggerGameOver();
                return;
            }
        }

        for (Pipe p : pipes) {
            if (p.checkScore(bird)) {
                score++;
                sound.playScore();
                scorePopY    = (int) bird.getY() - 20;
                scorePopAlpha = 1.0f;
            }
        }

        if (scorePopAlpha > 0) {
            scorePopY    -= 1;
            scorePopAlpha = Math.max(0, scorePopAlpha - 0.03f);
        }

        if (shakeAmount > 0) {
            shakeAmount--;
            shakeX = (shakeAmount % 2 == 0) ? 4 : -4;
        } else {
            shakeX = 0;
        }

        if (flashAlpha > 0) {
            flashAlpha = Math.max(0, flashAlpha - 0.06f);
        }
    }

    private void managePipes() {
        if (pipes.isEmpty()) {
            pipes.add(new Pipe(WIDTH + 100, HEIGHT, currentPipeSpeed, currentGapSize));
        }

        Pipe last = pipes.get(pipes.size() - 1);
        if (last.getX() < WIDTH - PIPE_SPACING) {
            pipes.add(new Pipe(WIDTH + 20, HEIGHT, currentPipeSpeed, currentGapSize));
        }

        pipes.removeIf(Pipe::isOffScreen);
    }

    private void triggerGameOver() {
        state = State.GAME_OVER;
        sound.playCollision();
        flashAlpha  = 0.8f;
        shakeAmount = 15; 
        newHighScore = scoreManager.submit(score);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = offscreen.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        switch (state) {
            case START     -> drawStartScreen(g2);
            case PLAYING,
                 PAUSED    -> drawGameScreen(g2);
            case GAME_OVER -> drawGameOverScreen(g2);
        }
        
        if (screenFadeAlpha > 0) {
            g2.setColor(new Color(0, 0, 0, screenFadeAlpha));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
        }

        g2.dispose();
        g.drawImage(offscreen, shakeX, 0, null);
    }

    private void drawStartScreen(Graphics2D g) {
        background.draw(g);
        
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        drawCard(g, WIDTH / 2 - 180, 80, 360, 140);
        drawOutlinedText(g, "FLAPPY BIRD", FONT_LARGE, WIDTH / 2, 140, new Color(255, 220, 50), Color.BLACK);
        drawOutlinedText(g, "Java Edition", FONT_SMALL, WIDTH / 2, 175, Color.WHITE, new Color(50, 50, 50));

        bird.draw(g);

        drawCard(g, WIDTH / 2 - 160, HEIGHT / 2 - 20, 320, 130);
        
        int pulseAlpha = (int)(100 + 155 * Math.abs(Math.sin(System.currentTimeMillis() / 400.0)));
        drawCentredText(g, "Press  SPACE  to Start", FONT_SMALL, WIDTH / 2, HEIGHT / 2 + 15, new Color(60, 60, 60, pulseAlpha));
        
        drawCentredText(g, "Select Difficulty (Press 1, 2 or 3)", FONT_TINY, WIDTH / 2, HEIGHT / 2 + 45, new Color(100, 100, 100));
        
        String d1 = selectedDifficulty == 0 ? "> 1.EASY <" : "1.EASY";
        String d2 = selectedDifficulty == 1 ? "> 2.MED <" : "2.MED";
        String d3 = selectedDifficulty == 2 ? "> 3.HARD <" : "3.HARD";
        drawCentredText(g, d1 + "    " + d2 + "    " + d3, FONT_TINY, WIDTH / 2, HEIGHT / 2 + 70, new Color(200, 100, 0));

        drawCentredText(g, "P = Pause    M = Mute", FONT_TINY, WIDTH / 2, HEIGHT / 2 + 95, new Color(100, 100, 100));

        if (!sound.isEnabled()) {
            drawCentredText(g, "🔇 SOUND OFF", FONT_TINY, WIDTH - 60, 20, Color.LIGHT_GRAY);
        }
    }

    private void drawGameScreen(Graphics2D g) {
        background.draw(g);
        for (Pipe p : pipes) p.draw(g);
        bird.draw(g);

        drawOutlinedText(g, String.valueOf(score), FONT_HUGE, WIDTH / 2, 90, Color.WHITE, new Color(40, 40, 40));

        if (scoreManager.getHighScore() > 0) {
            drawOutlinedText(g, "BEST " + scoreManager.getHighScore(), FONT_TINY, WIDTH / 2, 118, new Color(255, 220, 100), new Color(60,40,0));
        }

        if (scorePopAlpha > 0) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, scorePopAlpha));
            drawOutlinedText(g, "+1", FONT_MEDIUM, (int) bird.getX() + 30, scorePopY, new Color(255, 255, 50), Color.BLACK);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        if (flashAlpha > 0) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        if (state == State.PAUSED) {
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            drawCard(g, WIDTH / 2 - 120, HEIGHT / 2 - 70, 240, 140);
            drawOutlinedText(g, "PAUSED", FONT_LARGE, WIDTH / 2, HEIGHT / 2 - 10, new Color(255, 220, 50), Color.BLACK);
            
            int pulseAlpha = (int)(100 + 155 * Math.abs(Math.sin(System.currentTimeMillis() / 400.0)));
            drawCentredText(g, "Press P to Resume", FONT_SMALL, WIDTH / 2, HEIGHT / 2 + 35, new Color(80, 80, 80, pulseAlpha));
        }

        String diffText = selectedDifficulty == 0 ? "EASY" : selectedDifficulty == 1 ? "MEDIUM" : "HARD";
        Color  diffCol  = selectedDifficulty == 2 ? new Color(255,80,80) : selectedDifficulty == 1 ? new Color(255,180,0) : new Color(80,200,80);
        g.setColor(diffCol);
        g.setFont(FONT_TINY);
        g.drawString(diffText, WIDTH - g.getFontMetrics().stringWidth(diffText) - 12, 20);

        if (!sound.isEnabled()) { g.setColor(Color.LIGHT_GRAY); g.setFont(FONT_TINY); g.drawString("M", 12, 20); }
    }

    private void drawGameOverScreen(Graphics2D g) {
        background.draw(g);
        for (Pipe p : pipes) p.draw(g);
        bird.draw(g);

        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        if (flashAlpha > 0) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha));
            g.setColor(Color.RED);
            g.fillRect(0, 0, WIDTH, HEIGHT);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }

        int cardW = 340, cardH = 320;
        int cardX = WIDTH / 2 - cardW / 2, cardY = HEIGHT / 2 - cardH / 2 - 20;
        drawCard(g, cardX, cardY, cardW, cardH);

        drawOutlinedText(g, "GAME OVER", FONT_LARGE, WIDTH / 2, cardY + 60, new Color(255, 70, 70), new Color(80, 0, 0));

        g.setColor(new Color(180, 180, 180, 120));
        g.fillRect(cardX + 20, cardY + 75, cardW - 40, 2);

        drawCentredText(g, "SCORE", FONT_TINY, WIDTH / 2 - 80, cardY + 110, new Color(100, 100, 100));
        drawCentredText(g, String.valueOf(score), FONT_LARGE, WIDTH / 2 - 80, cardY + 150, Color.DARK_GRAY);

        drawCentredText(g, "LEADERBOARD", FONT_TINY, WIDTH / 2 + 70, cardY + 105, new Color(100, 100, 100));
        List<Integer> tops = scoreManager.getTopScores();
        int ty = cardY + 130;
        for (int i = 0; i < Math.min(3, tops.size()); i++) {
            drawCentredText(g, "#" + (i+1) + "  -  " + tops.get(i), FONT_SMALL, WIDTH / 2 + 70, ty, new Color(220, 150, 0));
            ty += 25;
        }

        if (newHighScore) {
            int pulseAlpha = (int)(200 + 55 * Math.sin(System.currentTimeMillis() / 200.0));
            drawOutlinedText(g, "⭐ NEW BEST! ⭐", FONT_SMALL, WIDTH / 2, cardY + 215, new Color(255, 220, 50, pulseAlpha), new Color(120, 80, 0));
        }

        g.setColor(new Color(180, 180, 180, 120));
        g.fillRect(cardX + 20, cardY + 235, cardW - 40, 2);

        int pulseAlpha = (int)(100 + 155 * Math.abs(Math.sin(System.currentTimeMillis() / 400.0)));
        drawCentredText(g, "SPACE  –  Play Again", FONT_SMALL, WIDTH / 2, cardY + 275, new Color(60, 130, 60, pulseAlpha));
        drawCentredText(g, "ESC  –  Return to Menu", FONT_TINY, WIDTH / 2, cardY + 300, new Color(100, 100, 100));
    }

    private void drawCard(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(x + 4, y + 4, w, h, 20, 20);
        g.setColor(new Color(255, 255, 255, 230));
        g.fillRoundRect(x, y, w, h, 20, 20);
        g.setColor(new Color(200, 200, 200, 180));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, h, 20, 20);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawOutlinedText(Graphics2D g, String text, Font font, int cx, int cy, Color fill, Color outline) {
        g.setFont(font);    FontMetrics fm = g.getFontMetrics();
        int tx = cx - fm.stringWidth(text) / 2, ty = cy;
        g.setColor(outline);
        for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) if (dx != 0 || dy != 0) g.drawString(text, tx + dx, ty + dy);
        g.setColor(fill);   g.drawString(text, tx, ty);
    }

    private void drawCentredText(Graphics2D g, String text, Font font, int cx, int cy, Color color) {
        g.setFont(font);    g.setColor(color);
        g.drawString(text, cx - g.getFontMetrics().stringWidth(text) / 2, cy);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        
        if (state == State.START) {
            if (code == KeyEvent.VK_1 || code == KeyEvent.VK_NUMPAD1) selectedDifficulty = 0;
            if (code == KeyEvent.VK_2 || code == KeyEvent.VK_NUMPAD2) selectedDifficulty = 1;
            if (code == KeyEvent.VK_3 || code == KeyEvent.VK_NUMPAD3) selectedDifficulty = 2;
            
            if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_UP) {
                if (selectedDifficulty > 0) selectedDifficulty--;
            }
            if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_DOWN) {
                if (selectedDifficulty < 2) selectedDifficulty++;
            }
        }

        if (code == KeyEvent.VK_SPACE) {
            switch (state) {
                case START -> startGame();
                case PLAYING -> { bird.jump(); sound.playJump(); }
                case GAME_OVER -> startGame();
                default -> {}
            }
        }
        if (code == KeyEvent.VK_P && state == State.PLAYING)  state = State.PAUSED;
        else if (code == KeyEvent.VK_P && state == State.PAUSED) state = State.PLAYING;

        if (code == KeyEvent.VK_ESCAPE && state == State.GAME_OVER) resetToMenu();
        if (code == KeyEvent.VK_M) sound.setEnabled(!sound.isEnabled());
    }

    @Override public void keyReleased(KeyEvent e) {}  
    @Override public void keyTyped(KeyEvent e) {}

    private void startGame() {
        pipes.clear();
        score            = 0;
        
        if (selectedDifficulty == 0) {
            currentPipeSpeed = 3.0; // Easy: slow, big gap
            currentGapSize   = 180;
        } else if (selectedDifficulty == 1) {
            currentPipeSpeed = 4.5; // Med: normal
            currentGapSize   = 140;
        } else {
            currentPipeSpeed = 7.0; // Hard: fast, small gap
            currentGapSize   = 105;
        }

        newHighScore     = false;
        flashAlpha       = 0;
        shakeAmount      = 0;
        scorePopAlpha    = 0;
        screenFadeAlpha  = 1.0f; 
        bird.reset(WIDTH / 4, HEIGHT / 2);
        state = State.PLAYING;
    }

    private void resetToMenu() {
        pipes.clear();
        bird.reset(WIDTH / 4, HEIGHT / 2);
        screenFadeAlpha = 1.0f;
        state = State.START;
    }
}
