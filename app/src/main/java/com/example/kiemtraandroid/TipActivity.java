package com.example.kiemtraandroid;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;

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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tip);
        ScreenInsets.apply(findViewById(R.id.tipRoot));
        setTitle(R.string.tip_activity_title);

        calculator = new TipCalculator();

        // Định dạng 2 chữ số thập phân (dấu phân cách nghìn và 2 số lẻ)
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("vi", "VN"));
        moneyFormat = new DecimalFormat("#,##0.00", symbols);

        bindViews();
        setupListeners();
        resetForm();
    }

    @Override
    protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        recalculateAndRender();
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

        etBill.setText(R.string.tip_default_zero);
        etDiscount.setText(R.string.tip_default_zero);
        etTip.setText(R.string.tip_default_tip);
        etPeople.setText(R.string.tip_default_people);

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
            showInvalidState(etBill, getString(R.string.tip_error_bill_empty));
            return;
        }
        double bill;
        try {
            bill = Double.parseDouble(billStr.replace(',', '.'));
            if (!TipCalculator.isValidBill(bill)) {
                showInvalidState(etBill, getString(R.string.tip_error_bill_range));
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etBill, getString(R.string.tip_error_bill_invalid));
            return;
        }

        // 2. Kiểm tra giảm giá d (%)
        if (discountStr.isEmpty()) {
            showInvalidState(etDiscount, getString(R.string.tip_error_discount_empty));
            return;
        }
        double discount;
        try {
            discount = Double.parseDouble(discountStr.replace(',', '.'));
            if (!TipCalculator.isValidPercent(discount)) {
                showInvalidState(etDiscount, getString(R.string.tip_error_discount_range));
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etDiscount, getString(R.string.tip_error_discount_invalid));
            return;
        }

        // 3. Kiểm tra tiền tip t (%)
        if (tipStr.isEmpty()) {
            showInvalidState(etTip, getString(R.string.tip_error_tip_empty));
            return;
        }
        double tip;
        try {
            tip = Double.parseDouble(tipStr.replace(',', '.'));
            if (!TipCalculator.isValidPercent(tip)) {
                showInvalidState(etTip, getString(R.string.tip_error_tip_range));
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etTip, getString(R.string.tip_error_tip_invalid));
            return;
        }

        // 4. Kiểm tra số người k (số nguyên 1..20)
        if (peopleStr.isEmpty()) {
            showInvalidState(etPeople, getString(R.string.tip_error_people_empty));
            return;
        }
        int people;
        try {
            people = Integer.parseInt(peopleStr);
            if (!TipCalculator.isValidPeople(people)) {
                showInvalidState(etPeople, getString(R.string.tip_error_people_range));
                return;
            }
        } catch (NumberFormatException e) {
            showInvalidState(etPeople, getString(R.string.tip_error_people_invalid));
            return;
        }

        if (!TipCalculator.validateInputs(bill, discount, tip, people)) {
            showInvalidState(etBill, getString(R.string.tip_error_overflow));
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
        tvError.setText(getString(R.string.tip_error_prefix, message));
        tvError.setVisibility(View.VISIBLE);

        tvDiscountAmount.setText(R.string.tip_placeholder_invalid);
        tvSubtotal.setText(R.string.tip_placeholder_invalid);
        tvTipAmount.setText(R.string.tip_placeholder_invalid);
        tvTotal.setText(R.string.tip_placeholder_invalid);
        tvPerPerson.setText(R.string.tip_placeholder_invalid);
    }
}