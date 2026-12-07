package com.example.kiemtraandroid.model;


public class CaroGame {
    public static final int BOARD_SIZE = 10;
    public static final int WIN_LENGTH = 5;

    public static final int EMPTY = 0;
    public static final int PLAYER_X = 1;
    public static final int PLAYER_O = 2;

    public enum GameState {
        PLAYING,
        X_WINS,
        O_WINS,
        DRAW
    }

    private final int[][] board;
    private int currentPlayer;
    private int moveCount;
    private GameState gameState;

    // 4 hướng kiểm tra: ngang, dọc, chéo chính, chéo phụ
    private static final int[][] DIRECTIONS = {
            {0, 1},
            {1, 0},
            {1, 1},
            {1, -1}
    };

    public CaroGame() {
        board = new int[BOARD_SIZE][BOARD_SIZE];
        resetGame();
    }

    /** Khởi tạo lại ván mới: bàn cờ rỗng, X đi trước, trạng thái đang chơi */
    public void resetGame() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                board[r][c] = EMPTY;
            }
        }
        currentPlayer = PLAYER_X;
        moveCount = 0;
        gameState = GameState.PLAYING;
    }

    /**
     * Thực hiện nước đi tại (row, col).
     * Trả về true nếu nước đi hợp lệ và được ghi nhận; false nếu không thể đánh.
     */
    public boolean makeMove(int row, int col) {
        if (gameState != GameState.PLAYING) {
            return false;
        }
        if (!isInsideBoard(row, col) || board[row][col] != EMPTY) {
            return false;
        }

        int mover = currentPlayer;
        board[row][col] = mover;
        moveCount++;

        // 1. Kiểm tra thắng trước
        if (checkWinFrom(row, col, mover)) {
            gameState = (mover == PLAYER_X) ? GameState.X_WINS : GameState.O_WINS;
            return true;
        }

        // 2. Nếu chưa thắng và bàn cờ đã đầy -> Hòa
        if (isBoardFull()) {
            gameState = GameState.DRAW;
            return true;
        }

        // 3. Đổi lượt cho người chơi tiếp theo
        currentPlayer = (mover == PLAYER_X) ? PLAYER_O : PLAYER_X;
        return true;
    }

    /** Kiểm tra có ít nhất WIN_LENGTH (5) quân liên tiếp đi qua (row, col) theo 1 trong 4 hướng */
    private boolean checkWinFrom(int row, int col, int player) {
        for (int[] dir : DIRECTIONS) {
            int dRow = dir[0];
            int dCol = dir[1];

            int count = 1; // tính chính ô (row, col) vừa đánh
            count += countInDirection(row, col, dRow, dCol, player);
            count += countInDirection(row, col, -dRow, -dCol, player);

            if (count >= WIN_LENGTH) {
                return true;
            }
        }
        return false;
    }

    /** Đếm số quân liên tiếp cùng loại theo hướng (dRow, dCol); dừng ngay khi gặp ô trống hoặc quân khác */
    private int countInDirection(int startRow, int startCol, int dRow, int dCol, int player) {
        int r = startRow + dRow;
        int c = startCol + dCol;
        int consecutive = 0;

        while (isInsideBoard(r, c) && board[r][c] == player) {
            consecutive++;
            r += dRow;
            c += dCol;
        }
        return consecutive;
    }

    public boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    public boolean isBoardFull() {
        return moveCount >= BOARD_SIZE * BOARD_SIZE;
    }

    public boolean isGameOver() {
        return gameState != GameState.PLAYING;
    }

    public int getCell(int row, int col) {
        if (!isInsideBoard(row, col)) return EMPTY;
        return board[row][col];
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public GameState getGameState() {
        return gameState;
    }
}