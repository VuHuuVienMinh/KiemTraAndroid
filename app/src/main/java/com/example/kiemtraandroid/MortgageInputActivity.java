package com.example.kiemtraandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtraandroid.model.Mortgage;
import com.example.kiemtraandroid.storage.MortgageStorage;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Controller màn hình nhập/chỉnh sửa khoản vay (MortgageInputActivity).
 * Cho phép nhập số tiền vay P, lãi suất năm a (hỗ trợ 0%) và chọn kỳ hạn (10, 15, 30 năm hoặc "Khác" từ 1-50 năm).
 */
public class MortgageInputActivity extends AppCompatActivity {

    private EditText etPrincipal;
    private EditText etInterestRate;

    private RadioGroup rgYears;
    private RadioButton rb10Years;
    private RadioButton rb15Years;
    private RadioButton rb30Years;
    private RadioButton rbCustomYears;
    private EditText etCustomYears;

    private TextView tvError;
    private Button btnSave;
    private Button btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mortgage_input);
        ScreenInsets.apply(findViewById(R.id.mainMortgageInput));
        setTitle("Nhập thông tin Mortgage");

        bindViews();
        setupListeners();
        if (savedInstanceState == null) {
            populateExistingData();
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (etCustomYears != null && rbCustomYears != null) {
            etCustomYears.setEnabled(rbCustomYears.isChecked());
        }
    }

    private void bindViews() {
        etPrincipal = findViewById(R.id.etPrincipal);
        etInterestRate = findViewById(R.id.etInterestRate);

        rgYears = findViewById(R.id.rgYears);
        rb10Years = findViewById(R.id.rb10Years);
        rb15Years = findViewById(R.id.rb15Years);
        rb30Years = findViewById(R.id.rb30Years);
        rbCustomYears = findViewById(R.id.rbCustomYears);
        etCustomYears = findViewById(R.id.etCustomYears);

        tvError = findViewById(R.id.tvError);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupListeners() {
        if (rgYears != null) {
            rgYears.setOnCheckedChangeListener((group, checkedId) -> {
                boolean isCustom = (checkedId == R.id.rbCustomYears);
                if (etCustomYears != null) {
                    etCustomYears.setEnabled(isCustom);
                    if (isCustom) {
                        etCustomYears.requestFocus();
                    } else {
                        etCustomYears.setError(null);
                    }
                }
            });
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> saveAndCalculate());
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }
    }

    /**
     * Nạp bộ dữ liệu hợp lệ gần nhất từ SharedPreferences lên màn hình nhập liệu.
     */
    private void populateExistingData() {
        Mortgage mortgage = MortgageStorage.loadMortgage(this);

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat numberFormat = new DecimalFormat("0.##", symbols);

        if (etPrincipal != null) {
            etPrincipal.setText(numberFormat.format(mortgage.getPrincipal()));
        }

        if (etInterestRate != null) {
            etInterestRate.setText(numberFormat.format(mortgage.getAnnualInterestRate()));
        }

        int years = mortgage.getYears();
        if (years == 10) {
            if (rb10Years != null) rb10Years.setChecked(true);
            if (etCustomYears != null) etCustomYears.setEnabled(false);
        } else if (years == 15) {
            if (rb15Years != null) rb15Years.setChecked(true);
            if (etCustomYears != null) etCustomYears.setEnabled(false);
        } else if (years == 30) {
            if (rb30Years != null) rb30Years.setChecked(true);
            if (etCustomYears != null) etCustomYears.setEnabled(false);
        } else {
            if (rbCustomYears != null) rbCustomYears.setChecked(true);
            if (etCustomYears != null) {
                etCustomYears.setEnabled(true);
                etCustomYears.setText(String.valueOf(years));
            }
        }
    }

    /**
     * Kiểm tra tính hợp lệ dữ liệu đầu vào, cập nhật Model và lưu vào SharedPreferences.
     */
    private void saveAndCalculate() {
        clearErrors();

        // 1. Kiểm tra Số tiền vay P (Số thực hữu hạn > 0)
        String principalStr = etPrincipal.getText().toString().trim();
        if (principalStr.isEmpty()) {
            showError(etPrincipal, "Vui lòng nhập số tiền vay (P > 0).");
            return;
        }
        double principal;
        try {
            principal = Double.parseDouble(principalStr.replace(',', '.'));
            if (!Mortgage.isValidPrincipal(principal)) {
                showError(etPrincipal, "Số tiền vay P phải là số thực hữu hạn > 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showError(etPrincipal, "Số tiền vay không hợp lệ.");
            return;
        }

        // 2. Kiểm tra Lãi suất hằng năm a (%) (Số thực hữu hạn từ 0 đến 100)
        String rateStr = etInterestRate.getText().toString().trim();
        if (rateStr.isEmpty()) {
            showError(etInterestRate, "Vui lòng nhập lãi suất hằng năm (%).");
            return;
        }
        double annualRate;
        try {
            annualRate = Double.parseDouble(rateStr.replace(',', '.'));
            if (!Mortgage.isValidInterestRate(annualRate)) {
                showError(etInterestRate, "Lãi suất hằng năm a phải là số thực từ 0 đến 100%.");
                return;
            }
        } catch (NumberFormatException e) {
            showError(etInterestRate, "Lãi suất hằng năm không hợp lệ.");
            return;
        }

        // 3. Kiểm tra Kỳ hạn vay y (Năm)
        int checkedId = rgYears.getCheckedRadioButtonId();
        int years;

        if (checkedId == R.id.rb10Years) {
            years = 10;
        } else if (checkedId == R.id.rb15Years) {
            years = 15;
        } else if (checkedId == R.id.rb30Years) {
            years = 30;
        } else if (checkedId == R.id.rbCustomYears) {
            String customYearsStr = etCustomYears.getText().toString().trim();
            if (customYearsStr.isEmpty()) {
                showError(etCustomYears, "Vui lòng nhập số năm kỳ hạn tùy chọn.");
                return;
            }
            try {
                years = Integer.parseInt(customYearsStr);
                if (!Mortgage.isValidYears(years)) {
                    showError(etCustomYears, "Kỳ hạn tùy chọn phải là số nguyên từ 1 đến 50 năm.");
                    return;
                }
            } catch (NumberFormatException e) {
                showError(etCustomYears, "Số năm kỳ hạn phải là số nguyên hợp lệ.");
                return;
            }
        } else {
            showError(null, "Vui lòng chọn kỳ hạn vay.");
            return;
        }

        // Tạo model và lưu vào SharedPreferences
        Mortgage mortgage = new Mortgage(principal, annualRate, years);
        MortgageStorage.saveMortgage(this, mortgage);

        Toast.makeText(this, "Đã lưu và cập nhật thông tin khoản vay!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void clearErrors() {
        etPrincipal.setError(null);
        etInterestRate.setError(null);
        etCustomYears.setError(null);
        tvError.setVisibility(View.GONE);
    }

    private void showError(EditText targetField, String message) {
        if (targetField != null) {
            targetField.setError(message);
            targetField.requestFocus();
        }
        tvError.setText("Lỗi: " + message);
        tvError.setVisibility(View.VISIBLE);
    }
}
