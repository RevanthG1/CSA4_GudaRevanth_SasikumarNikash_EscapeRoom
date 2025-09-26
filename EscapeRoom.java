/*
 * Problem 1: Escape Room
 *
 * Updated: Arrow-key movement, prize pickup (E key),
 * invisible traps with 5 lives, scoring, and Shift-jump.
 */
public class EscapeRoom
{
    public static void main(String[] args)
    {
        System.out.println("Welcome to EscapeRoom!");
        System.out.println("Controls:");
        System.out.println("  Arrow Keys = Move");
        System.out.println("  Shift + Arrow = Jump 2 spaces (unique feature)");
        System.out.println("  E = Pick up prize on current square");
        System.out.println("Reach the far right to win. Avoid invisible traps!");
        System.out.println();

        GameGUI game = new GameGUI();
        game.createBoard();   // game now runs entirely with keyboard input
    }
}
