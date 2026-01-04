package engine;

import entities.Board;
import entities.Player;

public class BotEngine {
    private final Player bot;

    public BotEngine(Player bot) {
        this.bot = bot;
    }

    public int nextSuggestedMove(Board board) {
        // default move
        for (int j = 0; j < board.getCol(); j++) {
            if (board.canMakeMove(j)) {
                return j;
            }
        }
        return -1;
    }
}
