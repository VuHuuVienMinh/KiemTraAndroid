package com.example.kiemtraandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtraandroid.model.Mortgage;
import com.example.kiemtraandroid.storage.MortgageStorage;

/**
 * Activity hiển thị kết quả tính toán khoản vay thế chấp (Mortgage).
 */
public class MortgageActivity extends AppCompatActivity {

    private TextView tvPrincipal;
    private TextView tvInterestRate;
    private TextView tvYears;

    private TextView tvMonthlyPayment;
    private TextView tvTotalPayment;
    private TextView tvTotalInterest;

    private Button btnEdit;
    private Button btnReset;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mortgage);
        ScreenInsets.apply(findViewById(R.id.mainMortgage));
        setTitle("Vay thế chấp (Mortgage)");

        bindViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAndRenderData();
    }

    private void bindViews() {
        tvPrincipal = findViewById(R.id.tvPrincipal);
        tvInterestRate = findViewById(R.id.tvInterestRate);
        tvYears = findViewById(R.id.tvYears);

        tvMonthlyPayment = findViewById(R.id.tvMonthlyPayment);
        tvTotalPayment = findViewById(R.id.tvTotalPayment);
        tvTotalInterest = findViewById(R.id.tvTotalInterest);

        btnEdit = findViewById(R.id.btnEdit);
        btnReset = findViewById(R.id.btnReset);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        if (btnEdit != null) {
            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(MortgageActivity.this, MortgageInputActivity.class);
                startActivity(intent);
            });
        }

        if (btnReset != null) {
            btnReset.setOnClickListener(v -> resetToDefault());
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    /**
     * Nạp dữ liệu từ SharedPreferences qua MortgageStorage và hiển thị lên giao diện.
     */
    private void loadAndRenderData() {
        Mortgage mortgage = MortgageStorage.loadMortgage(this);

        if (tvPrincipal != null) {
            tvPrincipal.setText(mortgage.getFormattedPrincipal());
        }
        if (tvInterestRate != null) {
            tvInterestRate.setText(mortgage.getFormattedInterestRate());
        }
        if (tvYears != null) {
            tvYears.setText(mortgage.getYears() + " năm");
        }

        if (tvMonthlyPayment != null) {
            tvMonthlyPayment.setText(mortgage.getFormattedMonthlyPayment());
        }
        if (tvTotalPayment != null) {
            tvTotalPayment.setText(mortgage.getFormattedTotalPayment());
        }
        if (tvTotalInterest != null) {
            tvTotalInterest.setText(mortgage.getFormattedTotalInterest());
        }
    }

    /**
     * Đặt lại các giá trị về mặc định: $100,000, 3.5% lãi suất, 30 năm.
     */
    private void resetToDefault() {
        Mortgage defaultMortgage = new Mortgage();
        MortgageStorage.saveMortgage(this, defaultMortgage);
        loadAndRenderData();
        Toast.makeText(this, "Đã khôi phục dữ liệu mặc định!", Toast.LENGTH_SHORT).show();
    }
}
