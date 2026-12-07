package com.example.kiemtraandroid;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.kiemtraandroid.model.CaroGame;
import com.example.kiemtraandroid.view.CaroBoardView;

public class CaroActivity extends AppCompatActivity {

    private CaroGame caroGame;
    private CaroBoardView caroBoardView;
    private TextView tvStatus;
    private Button btnNewGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_caro);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainCaro), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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

        updateUI();
    }

    private void handleMove(int row, int col) {
        if (caroGame.isGameOver()) {
            return;
        }

        boolean moved = caroGame.makeMove(row, col);
        if (moved) {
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

        new AlertDialog.Builder(this)
                .setTitle("Kết quả ván đấu")
                .setMessage(message)
                .setPositiveButton("Ván mới", (dialog, which) -> resetGame())
                .setNegativeButton("Đóng", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }
}
