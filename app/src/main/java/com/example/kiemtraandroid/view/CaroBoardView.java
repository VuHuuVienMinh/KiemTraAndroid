package com.example.kiemtraandroid.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;

import com.example.kiemtraandroid.model.CaroGame;

public class CaroBoardView extends GridLayout {

    public interface OnCellClickListener {
        void onCellClick(int row, int col);
    }

    private Button[][] buttons;
    private OnCellClickListener cellClickListener;

    public CaroBoardView(Context context) {
        super(context);
        init(context);
    }

    public CaroBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CaroBoardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setColumnCount(CaroGame.BOARD_SIZE);
        setRowCount(CaroGame.BOARD_SIZE);

        buttons = new Button[CaroGame.BOARD_SIZE][CaroGame.BOARD_SIZE];
        float density = context.getResources().getDisplayMetrics().density;
        int cellSize = Math.round(density * 36);
        int margin = Math.max(1, Math.round(density));

        for (int i = 0; i < CaroGame.BOARD_SIZE; i++) {
            for (int j = 0; j < CaroGame.BOARD_SIZE; j++) {
                final int row = i;
                final int col = j;
                Button button = new Button(context);
                LayoutParams params = new LayoutParams(
                        GridLayout.spec(i),
                        GridLayout.spec(j)
                );
                params.width = cellSize;
                params.height = cellSize;
                params.setMargins(margin, margin, margin, margin);
                button.setLayoutParams(params);
                button.setMinWidth(0);
                button.setMinHeight(0);
                button.setMinimumWidth(0);
                button.setMinimumHeight(0);
                button.setTextSize(14);
                button.setTypeface(null, Typeface.BOLD);
                button.setPadding(0, 0, 0, 0);
                button.setGravity(Gravity.CENTER);
                button.setBackgroundColor(Color.WHITE);
                button.setOnClickListener(v -> {
                    if (cellClickListener != null) {
                        cellClickListener.onCellClick(row, col);
                    }
                });

                buttons[i][j] = button;
                addView(button);
            }
        }
    }

    public void setOnCellClickListener(OnCellClickListener listener) {
        this.cellClickListener = listener;
    }

    public void updateView(CaroGame game) {
        for (int i = 0; i < CaroGame.BOARD_SIZE; i++) {
            for (int j = 0; j < CaroGame.BOARD_SIZE; j++) {
                int cellValue = game.getCell(i, j);
                if (cellValue == CaroGame.PLAYER_X) {
                    buttons[i][j].setText("X");
                    buttons[i][j].setTextColor(Color.RED);
                } else if (cellValue == CaroGame.PLAYER_O) {
                    buttons[i][j].setText("O");
                    buttons[i][j].setTextColor(Color.BLUE);
                } else {
                    buttons[i][j].setText("");
                    buttons[i][j].setTextColor(Color.BLACK);
                }
            }
        }
    }

    public void setBoardEnabled(boolean enabled) {
        for (int i = 0; i < CaroGame.BOARD_SIZE; i++) {
            for (int j = 0; j < CaroGame.BOARD_SIZE; j++) {
                buttons[i][j].setEnabled(enabled);
            }
        }
    }
}
