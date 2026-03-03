/**
 * Cheat strategy: always picks the winning move against the player's move.
 * Player move is "R", "P", or "S".
 */
public class CheatStrategy implements Strategy {

    @Override
    public String getMove(String playerMove) {
        if (playerMove == null) return "R";

        switch (playerMove) {
            case "R": return "P"; // paper beats rock
            case "P": return "S"; // scissors beats paper
            case "S": return "R"; // rock beats scissors
            default:  return "R";
        }
    }
}
