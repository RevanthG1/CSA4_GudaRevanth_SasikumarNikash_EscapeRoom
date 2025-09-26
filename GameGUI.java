import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;

import java.io.File;
import java.util.Random;

/**
 * Escape Room Game Board with Arrow-key movement,
 * prize pickup (E), invisible traps, 5 lives, and Shift-jump.
 */
public class GameGUI extends JComponent implements KeyListener
{
    static final long serialVersionUID = 141L;

    private static final int WIDTH = 510;
    private static final int HEIGHT = 360;
    private static final int SPACE_SIZE = 60;
    private static final int GRID_W = 8;
    private static final int GRID_H = 5;
    private static final int START_LOC_X = 15;
    private static final int START_LOC_Y = 15;

    // player position
    private int x = START_LOC_X;
    private int y = START_LOC_Y;
    private Point playerLoc = new Point(x, y);

    // images
    private Image bgImage;
    private Image player;
    private Image prizeImage;

    // objects
    private Rectangle[] walls = new Rectangle[0];
    private Rectangle[] prizes = new Rectangle[0];
    private Rectangle[] traps = new Rectangle[0];

    // counts
    private int totalWalls = 20;
    private int totalPrizes = 3;
    private int totalTraps = 5;

    // scoring & lives
    private int score = 0;
    private int playerSteps = 0;
    private int lives = 5;

    // scoring constants
    private final int prizeVal = 10;
    private final int trapPenalty = 5;
    private final int offGridPenalty = 5;
    private final int hitWallPenalty = 5;
    private final int endVal = 10;

    // window
    private JFrame frame;

    public GameGUI()
    {
        try { bgImage = ImageIO.read(new File("grid.png")); } catch(Exception e){System.err.println("grid.png missing");}
        try { prizeImage = ImageIO.read(new File("coin.png")); } catch(Exception e){System.err.println("coin.png missing");}
        try { player = ImageIO.read(new File("player.png")); } catch(Exception e){System.err.println("player.png missing");}
        frame = new JFrame();
        frame.setSize(WIDTH, HEIGHT);
        frame.setTitle("EscapeRoom");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        frame.setVisible(true);
        frame.setResizable(false);

        // keyboard input
        frame.addKeyListener(this);
        frame.setFocusable(true);
        frame.requestFocus();
    }

    /** Build walls, prizes, and traps */
    public void createBoard()
    {
        Random rand = new Random();

        // traps
        traps = new Rectangle[totalTraps];
        for (int i = 0; i < totalTraps; i++) {
            int h = rand.nextInt(GRID_H);
            int w = rand.nextInt(GRID_W);
            traps[i] = new Rectangle(w * SPACE_SIZE + 15, h * SPACE_SIZE + 15, 15, 15);
        }

        // prizes
        prizes = new Rectangle[totalPrizes];
        for (int i = 0; i < totalPrizes; i++) {
            int h = rand.nextInt(GRID_H);
            int w = rand.nextInt(GRID_W);
            prizes[i] = new Rectangle(w * SPACE_SIZE + 15, h * SPACE_SIZE + 15, 15, 15);
        }

        // walls
        walls = new Rectangle[totalWalls];
        for (int i = 0; i < totalWalls; i++) {
            int h = rand.nextInt(GRID_H);
            int w = rand.nextInt(GRID_W);
            if (rand.nextInt(2) == 0)
                walls[i] = new Rectangle(w * SPACE_SIZE + SPACE_SIZE - 5, h * SPACE_SIZE, 8, SPACE_SIZE);
            else
                walls[i] = new Rectangle(w * SPACE_SIZE, h * SPACE_SIZE + SPACE_SIZE - 5, SPACE_SIZE, 8);
        }
    }

    /** Keyboard controls */
    public void keyPressed(KeyEvent e)
    {
        int code = e.getKeyCode();
        boolean jump = e.isShiftDown(); // Shift = jump 2 spaces
        int step = jump ? SPACE_SIZE * 2 : SPACE_SIZE;

        if (code == KeyEvent.VK_LEFT)  handleMove(-step, 0);
        if (code == KeyEvent.VK_RIGHT) handleMove(step, 0);
        if (code == KeyEvent.VK_UP)    handleMove(0, -step);
        if (code == KeyEvent.VK_DOWN)  handleMove(0, step);
        if (code == KeyEvent.VK_E)     pickPrize();
    }
    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}

    /** Attempt to move the player and update score/lives */
    private void handleMove(int dx, int dy)
    {
        int penalty = movePlayer(dx, dy);
        if (penalty == 0) {
            playerSteps++;
            score++; // +1 per successful move
            checkTrap();
        } else {
            score += penalty; // wall/off-grid penalties are negative
        }
        updateTitle();
    }

    /** Pick up prize at current location */
    private void pickPrize()
    {
        score += pickupPrize();
        updateTitle();
    }

    /** Check for trap collision */
    private void checkTrap()
    {
        for (Rectangle t : traps) {
            if (t.getWidth() > 0 && t.contains(playerLoc)) {
                t.setSize(0, 0);
                lives--;
                score -= trapPenalty;
                System.out.println("TRAP! Lives left: " + lives);
                if (lives <= 0) {
                    System.out.println("Game Over!");
                    endGame();
                }
            }
        }
    }

    /** Update window title */
    private void updateTitle()
    {
        frame.setTitle("Score: " + score + "   Lives: " + lives + "   Steps: " + playerSteps);
    }

    /** Actual movement logic with wall/off-grid detection */
    private int movePlayer(int incrx, int incry)
    {
        int newX = x + incrx;
        int newY = y + incry;

        // off grid?
        if (newX < 0 || newX > WIDTH - SPACE_SIZE || newY < 0 || newY > HEIGHT - SPACE_SIZE) {
            System.out.println("OFF THE GRID!");
            return -offGridPenalty;
        }

        // wall collision?
        for (Rectangle r : walls) {
            int startX = (int) r.getX();
            int endX   = startX + (int) r.getWidth();
            int startY = (int) r.getY();
            int endY   = startY + (int) r.getHeight();

            if ((incrx > 0) && (x <= startX) && (startX <= newX) && (y >= startY) && (y <= endY)) return -hitWallPenalty;
            if ((incrx < 0) && (x >= startX) && (startX >= newX) && (y >= startY) && (y <= endY)) return -hitWallPenalty;
            if ((incry > 0) && (y <= startY) && (startY <= newY) && (x >= startX) && (x <= endX)) return -hitWallPenalty;
            if ((incry < 0) && (y >= startY) && (startY >= newY) && (x >= startX) && (x <= endX)) return -hitWallPenalty;
        }

        x += incrx;
        y += incry;
        // immediately update player location so collision checks (which may run
        // before paintComponent finishes) have the correct coordinates
        playerLoc.setLocation(x, y);
        repaint();
        return 0;
    }

    /** Pick up prize if present */
    private int pickupPrize()
    {
        for (Rectangle p : prizes) {
            if (p.getWidth() > 0 && p.contains(playerLoc)) {
                System.out.println("YOU PICKED UP A PRIZE!");
                p.setSize(0, 0);
                repaint();
                return prizeVal;
            }
        }
        System.out.println("No prize here.");
        return -prizeVal;
    }

    /** End the game and close window */
    private void endGame()
    {
        int bonus = (x > (WIDTH - 2 * SPACE_SIZE)) ? endVal : -endVal;
        score += bonus;
        System.out.println("Final Score: " + score + "   Steps: " + playerSteps);
        frame.setVisible(false);
        frame.dispose();
    }

    /** Paint board */
    @Override
    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g.drawImage(bgImage, 0, 0, null);

        // draw walls
        g2.setPaint(Color.BLACK);
        for (Rectangle r : walls) g2.fill(r);

        // draw prizes
        for (Rectangle p : prizes) {
            if (p.getWidth() > 0)
                g.drawImage(prizeImage, (int) p.getX(), (int) p.getY(), null);
        }

        // player
        g.drawImage(player, x, y, 40, 40, null);
        playerLoc.setLocation(x, y);
    }
}
