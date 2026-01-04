package entities;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Placeholder test.
 *
 * NOTE: A full-board draw is best validated via deterministic move sequences or integration tests.
 * A previous backtracking-based generator was removed to keep the unit test suite fast and stable.
 */
class DrawGameTest {

    @Test
    void gameCanEndInDraw() {
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            Player p1 = new Player("1", DiscColor.RED);
            Player p2 = new Player("2", DiscColor.BLUE);
            Board board = new Board(6, 7);
            Game game = new Game(p1, p2, board, p1);

            List<Integer> moves = new ArrayList<>(42);
            boolean ok = buildDrawLine(game, moves, 0);
            assertTrue(ok, "Should be able to construct a draw game on 6x7 board");

            // Replay on a fresh game to verify GameStatus becomes DRAW.
            Board replayBoard = new Board(6, 7);
            Game replay = new Game(p1, p2, replayBoard, p1);
            for (int col : moves) {
                assertTrue(replay.makeMove(replay.getCurrentPlayer(), col));
                assertNotEquals(GameStatus.WIN, replay.getGameState(), "Should not win while building draw");
            }

            assertTrue(replayBoard.isFull());
            assertEquals(GameStatus.DRAW, replay.getGameState());
            assertNull(replay.getWinner());
        });
    }

    /**
     * DFS with pruning: try columns center-out; reject any move that would immediately win.
     * This is bounded by a timeout in the test, so it won't hang the build.
     */
    private boolean buildDrawLine(Game game, List<Integer> moves, int depth) {
        if (game.getBoard().isFull()) {
            return game.getGameState() == GameStatus.DRAW;
        }

        int[] order = {3, 2, 4, 1, 5, 0, 6};
        Player current = game.getCurrentPlayer();

        for (int col : order) {
            // Try the move using the underlying Board first, to see if it would win.
            int row = game.getBoard().placeDisc(current.getColor(), col);
            if (row == -1) {
                continue;
            }
            boolean wouldWin = game.getBoard().checkWin(current.getColor(), row, col);
            game.getBoard().removeDisc(row, col);

            if (wouldWin) {
                continue;
            }

            // Apply via game to keep turn/state consistent.
            boolean ok = game.makeMove(current, col);
            if (!ok) {
                continue;
            }
            moves.add(col);

            // If we accidentally reached WIN (shouldn't due to wouldWin check), backtrack.
            if (game.getGameState() != GameStatus.WIN && buildDrawLine(game, moves, depth + 1)) {
                return true;
            }

            // backtrack
            game.undoMove();
            moves.remove(moves.size() - 1);
        }

        return false;
    }
}
