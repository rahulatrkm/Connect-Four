package entities;

import java.util.Stack;

public class Game {
    private final Player player1;
    private final Player player2;
    private final Board board;
    private GameStatus status;
    private Player winner;
    private Player currentPlayer;
    private final Stack<Move> moveHistory = new Stack<>();

    public Game(Player player1, Player player2, Board board, Player player) {
        this.player1 = player1;
        this.player2 = player2;
        this.board = board;
        this.currentPlayer = player;
        this.status = GameStatus.IN_PROGRESS;
    }

    public boolean makeMove(Player player, int col) {
        if (this.isGameOver()){
            throw new IllegalStateException("Game over!!");
        }

        if (player != currentPlayer) {
            throw new RuntimeException("Invalid player!!");
        }

        int row = this.board.placeDisc(player.getColor(), col);
        if (row != -1) {
            if (this.board.checkWin(player.getColor(), row, col)) {
                winner = player;
                status = GameStatus.WIN;
            }
            if (this.board.isFull()) {
                status = GameStatus.DRAW;
            }
            currentPlayer = (getCurrentPlayer() == player1) ? player2 : player1;
            moveHistory.add(new Move(player, col, row));
            return true;
        }
        return false;
    }

    public boolean undoMove() {
        if (moveHistory.isEmpty()) {
            return false;
        }
        Move lastMove = moveHistory.pop();
        Player player = lastMove.getPlayer();
        int col = lastMove.getColumn();
        int row = lastMove.getRow();
        this.board.removeDisc(row, col);
        this.currentPlayer = player;

        // reset status if we’re undoing after a terminal condition
        this.status = GameStatus.IN_PROGRESS;
        this.winner = null;
        return true;
    }

    public boolean isGameOver() {
        return status != GameStatus.IN_PROGRESS;
    }

    public GameStatus getGameState() {
        return status;
    }

    public Player getWinner() {
        return winner;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Board getBoard() {
        return board;
    }
}
