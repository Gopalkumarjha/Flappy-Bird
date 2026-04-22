# 🐦 Flappy Bird – Java Edition

A complete desktop Flappy Bird clone built with **Core Java + Swing**.  
No external libraries required – everything runs from the JDK alone.

---

## Project Structure

```
FlappyBird/
├── src/
│   └── flappybird/
│       ├── Main.java            ← Entry point
│       ├── GameFrame.java       ← JFrame window
│       ├── GamePanel.java       ← Game loop, rendering, input, state machine
│       ├── Bird.java            ← Bird physics, animation, collision bounds
│       ├── Pipe.java            ← Obstacle generation, movement, scoring
│       ├── Background.java      ← Parallax sky, clouds, mountains, ground
│       ├── SoundManager.java    ← Synthesized sound effects (no audio files)
│       └── HighScoreManager.java← File-based persistent high score
└── README.md
```

---

## How to Compile & Run

### Option 1 – Command Line (any OS with JDK 11+)

```bash
# 1. Navigate to the project root
cd FlappyBird

# 2. Compile all sources into the out/ directory
javac -d out src/flappybird/*.java

# 3. Run the game
java -cp out flappybird.Main
```

### Option 2 – IntelliJ IDEA

1. **Open** IntelliJ → *File → Open* → select the `FlappyBird` folder.
2. Right-click `src` → **Mark Directory as → Sources Root**.
3. Open `Main.java` and click the green **▶ Run** button (or press `Shift+F10`).

### Option 3 – Eclipse

1. *File → New → Java Project* → uncheck "Use default location" → point to `FlappyBird`.
2. Right-click the project → *Build Path → Configure Build Path* → set `src` as source folder.
3. Run `Main.java` as a Java Application.

---

## Controls

| Key       | Action                        |
|-----------|-------------------------------|
| `SPACE`   | Jump / Start game / Restart   |
| `P`       | Pause / Resume                |
| `M`       | Toggle sound on/off           |
| `ESC`     | Return to main menu (game over screen only) |

---

## Features

| Feature                    | Details                                                      |
|----------------------------|--------------------------------------------------------------|
| **Physics**                | Gravity + velocity clamping + rotation based on velocity     |
| **Animated bird**          | 3-frame wing flap, beak, eye, belly highlight                |
| **Pipes**                  | Randomised gap height/position, smooth scroll                |
| **Parallax background**    | Sky gradient, scrolling mountains, fluffy clouds, ground     |
| **Collision detection**    | Inset AABB for forgiving hit-detection                       |
| **Scoring**                | Real-time score counter with pop-up animation                |
| **High score**             | Persisted to `~/flappy_highscore.dat` via file I/O          |
| **Difficulty scaling**     | Pipe speed increases every 5 points (EASY → MEDIUM → HARD)  |
| **Sound effects**          | Synthesized jump, score, and collision sounds (no .wav files)|
| **Screen shake + flash**   | On collision for satisfying feedback                         |
| **Pause / Resume**         | Full pause overlay                                           |
| **Double buffering**       | Off-screen `BufferedImage` → zero flicker                    |
| **Anti-aliasing**          | `Graphics2D` rendering hints throughout                      |

---

## OOP Design

| Class                | Responsibility                                                  |
|----------------------|-----------------------------------------------------------------|
| `Main`               | Entry point; ensures Swing runs on the EDT                     |
| `GameFrame`          | Window lifecycle, icon generation                              |
| `GamePanel`          | State machine (START/PLAYING/PAUSED/GAME_OVER), game loop (Timer), input |
| `Bird`               | Position, velocity, gravity, jump, wing animation, rendering   |
| `Pipe`               | Random gap generation, movement, collision rectangles, scoring |
| `Background`         | Parallax layers: sky, mountains, clouds, scrolling ground      |
| `SoundManager`       | Synthesizes PCM audio on daemon threads                        |
| `HighScoreManager`   | Reads/writes score to flat file in user home directory         |

---

## Requirements

- **Java 11 or later** (tested on Java 21)
- A display (Swing requires a windowed environment)
