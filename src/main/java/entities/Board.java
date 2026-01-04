package entities;

public class Board {
    private final int row;
    private final int col;
    private final DiscColor[][] grid;

    public Board(int row, int col) {
        this.row = row;
        this.col = col;
        this.grid = new DiscColor[row][col];
    }

    public boolean canMakeMove(int col){
        for (int i = this.row-1; i >= 0; i--) {
            if (this.grid[i][col] == null) {
                return true;
            }
        }
        return false;
    }

    public int placeDisc(DiscColor color, int col) {
        if (col < 0 || col >= this.col || !canMakeMove(col) || isFull()) {
            return -1;
        }
        for (int i = row-1; i >= 0; i--) {
            if (grid[i][col] == null) {
                this.grid[i][col] = color;
                return i;
            }
        }
        return -1;
    }

    public boolean removeDisc(int row, int col) {
        if (col < 0 || col >= this.col || row < 0 || row >= this.row) {
            throw new IllegalStateException("Invalid index for undo");
        }
        if (grid[row][col] != null) {
            grid[row][col] = null;
            return true;
        }
        return false;
    }

    public boolean isFull() {
        for (int j = 0; j < this.col; j++) {
            if (grid[0][j] == null) {
                return false;
            }
        }
        return true;
    }

    public boolean checkWin(DiscColor color, int row, int col) {
        int[][] directions = {
                {0, 1},
                {1, 0},
                {1, 1},
                {1, -1}
        };

        for (int[] direction : directions) {
            int r = direction[0], c = direction[1];
            int cnt = 1;
            cnt += countInDirection(row, col, r, c, color);
            cnt += countInDirection(row, col, -r, -c, color);
            if (cnt >= 4) {
                return true;
            }
        }
        return false;
    }

    private int countInDirection(int row, int col, int dr, int dc, DiscColor color) {
        int cnt = 0;
        row += dr;
        col += dc;
        while (row >= 0 && row < this.row && col >= 0 && col < this.col) {
            if (grid[row][col] == color) {
                cnt += 1;
            }
            else {
                break;
            }
            row += dr;
            col += dc;
        }
        return cnt;
    }

    public DiscColor getCell(int row, int col) {
        if (row < 0 || row >= this.row || col < 0 || col >= this.col) {
            throw new IndexOutOfBoundsException("not valid index");
        }
        return grid[row][col];
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void printBoard() {
        for (int i = 0; i < this.row; i++) {
            for (int j = 0; j < this.col; j++) {
                if (grid[i][j] != null) {
                    System.out.print(grid[i][j] + " ".repeat(4 - grid[i][j].name().length()));
                }
                else {
                    System.out.print("....");
                }
                System.out.print(" ");
            }
            System.out.println();
        }
    }
}
