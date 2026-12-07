package com.example.kiemtraandroid;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kiemtraandroid.model.TipCalculator;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;


public class TipActivity extends AppCompatActivity {

    private TipCalculator calculator;
    private EditText etBill, etDiscount, etTip, etPeople;
    private TextView tvError, tvDiscountAmount, tvSubtotal, tvTipAmount, tvTotal, tvPerPerson;
    private Button btnReset;
    private boolean isResetting = false;
    private DecimalFormat moneyFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tip);
        setTitle("TipCalculator");

        calculator = new TipCalculator();

        // Định dạng 2 chữ số thập phân (dấu phân cách nghìn và 2 số lẻ)
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        moneyFormat = new DecimalFormat("#,##0.00", symbols);

        bindViews();
        setupListeners();
        resetForm();
    }

    private void bindViews() {
        etBill = findViewById(R.id.etBill);
        etDiscount = findViewById(R.id.etDiscount);
        etTip = findViewById(R.id.etTip);
        etPeople = findViewById(R.id.etPeople);

        tvError = findViewById(R.id.tvError);
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvTipAmount = findViewById(R.id.tvTipAmount);
        tvTotal = findViewById(R.id.tvTotal);
        tvPerPerson = findViewById(R.id.tvPerPerson);

        btnReset = findViewById(R.id.btnReset);
    }

    private void setupListeners() {
        TextWatcher inputWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!isResetting) {
                    recalculateAndRender();
                }
            }
        };

        etBill.addTextChangedListener(inputWatcher);
        etDiscount.addTextChangedListener(inputWatcher);
        etTip.addTextChangedListener(inputWatcher);
        etPeople.addTextChangedListener(inputWatcher);

        btnReset.setOnClickListener(v -> resetForm());
    }

    /** Đặt lại toàn bộ về B = 0, d = 0, t = 10, k = 1 và kết quả bằng 0 */
    private void resetForm() {
        isResetting = true;
        calculator.reset();

        etBill.setError(null);
        etDiscount.setError(null);
        etTip.setError(null);
        etPeople.setError(null);

        etBill.setText("0");
        etDiscount.setText("0");
        etTip.setText("10");
        etPeople.setText("1");

        tvError.setVisibility(View.GONE);
        renderResults();
        isResetting = false;
    }

    /** Kiểm tra dữ liệu đầu vào, gọi Model tính toán và hiển thị */
    private void recalculateAndRender() {
        etBill.setError(null);
        etDiscount.setError(null);
        etTip.setError(null);
        etPeople.setError(null);

        String billStr = etBill.getText().toString().trim();
        String discountStr = etDiscount.getText().toString().trim();
        String tipStr = etTip.getText().toString().trim();
        String peopleStr = etPeople.getText().toString().trim();

        // 1. Kiểm tra tiền hóa đơn B
        if (billStr.isEmpty()) {
            showInvalidState(etBill, "Vui lòng nhập tiền hóa đơn B.");
            return;
        }
        double bill;
        try {
            bill = Double.parseDouble(billStr);
            if (!TipCalculator.isValidBill(bill)) {
                showInvalidState(etBill, "Tiền hóa đơn B phải là số thực ≥ 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etBill, "Tiền hóa đơn B không hợp lệ.");
            return;
        }

        // 2. Kiểm tra giảm giá d (%)
        if (discountStr.isEmpty()) {
            showInvalidState(etDiscount, "Vui lòng nhập tỷ lệ giảm giá d (%).");
            return;
        }
        double discount;
        try {
            discount = Double.parseDouble(discountStr);
            if (!TipCalculator.isValidPercent(discount)) {
                showInvalidState(etDiscount, "Giảm giá d phải nằm trong khoảng 0 đến 100%.");
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etDiscount, "Giảm giá d không hợp lệ.");
            return;
        }

        // 3. Kiểm tra tiền tip t (%)
        if (tipStr.isEmpty()) {
            showInvalidState(etTip, "Vui lòng nhập tỷ lệ tip t (%).");
            return;
        }
        double tip;
        try {
            tip = Double.parseDouble(tipStr);
            if (!TipCalculator.isValidPercent(tip)) {
                showInvalidState(etTip, "Tiền tip t phải nằm trong khoảng 0 đến 100%.");
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etTip, "Tiền tip t không hợp lệ.");
            return;
        }

        // 4. Kiểm tra số người k (số nguyên 1..20)
        if (peopleStr.isEmpty()) {
            showInvalidState(etPeople, "Vui lòng nhập số người k.");
            return;
        }
        int people;
        try {
            people = Integer.parseInt(peopleStr);
            if (!TipCalculator.isValidPeople(people)) {
                showInvalidState(etPeople, "Số người k phải là số nguyên từ 1 đến 20.");
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etPeople, "Số người k phải là số nguyên (1 - 20).");
            return;
        }

        // Tất cả hợp lệ -> cập nhật Model và hiển thị
        tvError.setVisibility(View.GONE);
        calculator.setBillAmount(bill);
        calculator.setDiscountPercent(discount);
        calculator.setTipPercent(tip);
        calculator.setNumberOfPeople(people);

        renderResults();
    }

    private void renderResults() {
        tvDiscountAmount.setText(moneyFormat.format(calculator.calculateDiscount()));
        tvSubtotal.setText(moneyFormat.format(calculator.calculateSubtotalAfterDiscount()));
        tvTipAmount.setText(moneyFormat.format(calculator.calculateTip()));
        tvTotal.setText(moneyFormat.format(calculator.calculateTotal()));
        tvPerPerson.setText(moneyFormat.format(calculator.calculatePerPerson()));
    }

    /** Báo lỗi và xóa kết quả cũ (đặt về "---") để tránh hiểu nhầm */
    private void showInvalidState(EditText targetField, String message) {
        targetField.setError(message);
        tvError.setText("Lỗi: " + message);
        tvError.setVisibility(View.VISIBLE);

        tvDiscountAmount.setText("---");
        tvSubtotal.setText("---");
        tvTipAmount.setText("---");
        tvTotal.setText("---");
        tvPerPerson.setText("---");
    }
}