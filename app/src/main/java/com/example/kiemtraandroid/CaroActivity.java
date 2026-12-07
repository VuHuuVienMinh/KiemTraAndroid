package com.example.kiemtraandroid;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

import com.example.kiemtraandroid.model.CaroGame;
import com.example.kiemtraandroid.view.CaroBoardView;

public class CaroActivity extends AppCompatActivity {

    private CaroGame caroGame;
    private CaroBoardView caroBoardView;
    private TextView tvStatus;
    private Button btnNewGame;
    private final ArrayList<Integer> moves = new ArrayList<>();
    private AlertDialog resultDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_caro);

        ScreenInsets.apply(findViewById(R.id.mainCaro));

        caroGame = new CaroGame();
        caroBoardView = findViewById(R.id.caroBoardView);
        tvStatus = findViewById(R.id.tvStatus);
        btnNewGame = findViewById(R.id.btnNewGame);
        Button btnBack = findViewById(R.id.btnBack);

        if (caroBoardView != null) {
            caroBoardView.setOnCellClickListener(this::handleMove);
        }

        if (btnNewGame != null) {
            btnNewGame.setOnClickListener(v -> resetGame());
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (savedInstanceState != null) {
            ArrayList<Integer> saved = savedInstanceState.getIntegerArrayList("caro_moves");
            if (saved != null) {
                for (int move : saved) {
                    if (caroGame.makeMove(move / CaroGame.BOARD_SIZE, move % CaroGame.BOARD_SIZE)) {
                        moves.add(move);
                    }
                }
            }
        }
        updateUI();
        if (savedInstanceState != null && caroGame.isGameOver()
                && savedInstanceState.getBoolean("caro_dialog")) showGameOverDialog();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putIntegerArrayList("caro_moves", new ArrayList<>(moves));
        outState.putBoolean("caro_dialog", resultDialog != null && resultDialog.isShowing());
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (resultDialog != null) resultDialog.dismiss();
        super.onDestroy();
    }

    private void handleMove(int row, int col) {
        if (caroGame.isGameOver()) {
            return;
        }

        boolean moved = caroGame.makeMove(row, col);
        if (moved) {
            moves.add(row * CaroGame.BOARD_SIZE + col);
            updateUI();
            if (caroGame.isGameOver()) {
                caroBoardView.setBoardEnabled(false);
                showGameOverDialog();
            }
        }
    }

    private void updateUI() {
        if (caroBoardView != null) {
            caroBoardView.updateView(caroGame);
            caroBoardView.setBoardEnabled(!caroGame.isGameOver());
        }

        if (tvStatus != null) {
            if (caroGame.isGameOver()) {
                CaroGame.GameState state = caroGame.getGameState();
                if (state == CaroGame.GameState.X_WINS) {
                    tvStatus.setText("Kết quả: X THẮNG!");
                } else if (state == CaroGame.GameState.O_WINS) {
                    tvStatus.setText("Kết quả: O THẮNG!");
                } else if (state == CaroGame.GameState.DRAW) {
                    tvStatus.setText("Kết quả: HÒA!");
                }
            } else {
                String turn = (caroGame.getCurrentPlayer() == CaroGame.PLAYER_X) ? "X" : "O";
                tvStatus.setText("Lượt chơi: " + turn);
            }
        }
    }

    private void resetGame() {
        caroGame.resetGame();
        moves.clear();
        if (caroBoardView != null) {
            caroBoardView.setBoardEnabled(true);
        }
        updateUI();
    }

    private void showGameOverDialog() {
        String message;
        CaroGame.GameState state = caroGame.getGameState();
        if (state == CaroGame.GameState.X_WINS) {
            message = "Người chơi X đã thắng ván này!";
        } else if (state == CaroGame.GameState.O_WINS) {
            message = "Người chơi O đã thắng ván này!";
        } else {
            message = "Ván đấu kết thúc với kết quả HÒA!";
        }

        resultDialog = new AlertDialog.Builder(this)
                .setTitle("Kết quả ván đấu")
                .setMessage(message)
                .setPositiveButton("Ván mới", (dialog, which) -> resetGame())
                .setNegativeButton("Đóng", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }
}
