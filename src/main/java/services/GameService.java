package services;

import engine.BotEngine;
import entities.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.Scanner;

public class GameService {
    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Choose mode: 0 = auto-draw demo, 1 = vs Bot, 2 = local multiplayer:");
            int numberOfPlayers = readInt(sc);

            if (numberOfPlayers == 0) {
                playAutoDrawDemo();
                return;
            }

            if (numberOfPlayers != 1 && numberOfPlayers != 2) {
                System.out.println("Invalid choice. Defaulting to 2 players.");
                numberOfPlayers = 2;
            }

            Player player1 = new Player("1", DiscColor.RED);
            Player player2 = (numberOfPlayers == 1)
                    ? new Player("Bot", DiscColor.BLUE)
                    : new Player("2", DiscColor.BLUE);

            boolean vsBot = numberOfPlayers == 1;
            BotEngine botEngine = vsBot ? new BotEngine(player2) : null;

            Board board = new Board(6, 7);
            Game game = new Game(player1, player2, board, player1);

            while (!game.isGameOver()) {
                System.out.println("Game state: " + game.getGameState());
                game.getBoard().printBoard();

                // Bot turn (only in 1-player mode)
                if (vsBot && game.getCurrentPlayer() == player2) {
                    int col = botEngine.nextSuggestedMove(game.getBoard());
                    if (col < 0) {
                        // No legal moves: board full (should end as DRAW on previous move), break defensively.
                        break;
                    }
                    game.makeMove(player2, col);
                    continue;
                }

                // Human turn
                System.out.println("Current player: " + game.getCurrentPlayer().getPlayerId());
                System.out.println("Enter move as: <playerId> <column>");

                String id = readToken(sc);
                int col = readInt(sc);

                Player movePlayer;
                if (Objects.equals(id, player1.getPlayerId())) {
                    movePlayer = player1;
                } else if (Objects.equals(id, player2.getPlayerId())) {
                    movePlayer = player2;
                } else {
                    System.out.println("Unknown player id. Valid ids: " + player1.getPlayerId() + ", " + player2.getPlayerId());
                    continue;
                }

                if (movePlayer != game.getCurrentPlayer()) {
                    System.out.println("Not your turn. Current player is: " + game.getCurrentPlayer().getPlayerId());
                    continue;
                }

                try {
                    if (game.makeMove(movePlayer, col)) {
                        System.out.println("Move accepted.");
                    } else {
                        System.out.println("Invalid move (column is full or out of range).");
                    }
                } catch (Exception e) {
                    System.out.println("Invalid move: " + e.getMessage());
                    log.error("Invalid move", e);
                }
            }

            System.out.println("Game over with " + game.getGameState());
            if (game.getGameState() == GameStatus.WIN) {
                System.out.println("Game Winner - " + game.getWinner().getPlayerId());
            }
            game.getBoard().printBoard();
        }
    }

    private static void playAutoDrawDemo() {
        Player p1 = new Player("1", DiscColor.RED);
        Player p2 = new Player("2", DiscColor.BLUE);
        Board board = new Board(6, 7);
        Game game = new Game(p1, p2, board, p1);

        // A deterministic sequence that fills the board in a way that is intended to avoid
        // creating a 4-in-a-row. If a WIN is detected, we stop and print diagnostics.
        int[] cols = {
                3, 2, 4, 1, 5, 0, 6,
                3, 2, 4, 1, 5, 0, 6,
                3, 2, 4, 1, 5, 0, 6,
                3, 2, 4, 1, 5, 0, 6,
                3, 2, 4, 1, 5, 0, 6,
                3, 2, 4, 1, 5, 0, 6
        };

        System.out.println("Auto-draw demo starting...");
        for (int i = 0; i < cols.length && !game.isGameOver(); i++) {
            Player current = game.getCurrentPlayer();
            int col = cols[i];
            boolean ok = game.makeMove(current, col);
            if (!ok) {
                // Column full (shouldn't happen with this sequence), skip.
                continue;
            }
            if (game.getGameState() == GameStatus.WIN) {
                System.out.println("Unexpected WIN during auto-draw demo at move " + i + ".");
                System.out.println("Winner: " + game.getWinner().getPlayerId());
                break;
            }
        }

        System.out.println("Auto-draw demo finished with " + game.getGameState());
        board.printBoard();
    }

    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            String bad = sc.next();
            System.out.println("Expected a number, got: " + bad);
        }
        return sc.nextInt();
    }

    private static String readToken(Scanner sc) {
        while (!sc.hasNext()) {
            sc.nextLine();
        }
        return sc.next();
    }
}
