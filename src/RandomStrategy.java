import java.util.Random;

/**
 * Random strategy: picks "R", "P", or "S" randomly.
 */
public class RandomStrategy implements Strategy {

    private final Random rand = new Random();

    @Override
    public String getMove(String playerMove) {
        int n = rand.nextInt(3); // 0..2
        if (n == 0) return "R";
        if (n == 1) return "P";
        return "S";
    }
}