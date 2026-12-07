package com.example.kiemtraandroid.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.kiemtraandroid.model.Mortgage;

/**
 * Lớp quản lý lưu trữ và khôi phục bộ dữ liệu hợp lệ gần nhất của Mortgage qua SharedPreferences.
 */
public class MortgageStorage {
    private static final String PREF_NAME = "mortgage_prefs";
    private static final String KEY_PRINCIPAL = "key_principal";
    private static final String KEY_INTEREST_RATE = "key_interest_rate";
    private static final String KEY_YEARS = "key_years";

    /**
     * Lưu thông tin khoản vay hợp lệ gần nhất vào SharedPreferences.
     */
    public static void saveMortgage(Context context, Mortgage mortgage) {
        if (context == null || mortgage == null || !mortgage.isValid()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_PRINCIPAL, Double.toString(mortgage.getPrincipal()));
        editor.putString(KEY_INTEREST_RATE, Double.toString(mortgage.getAnnualInterestRate()));
        editor.putInt(KEY_YEARS, mortgage.getYears());
        editor.apply();
    }

    /**
     * Khôi phục thông tin khoản vay từ SharedPreferences.
     * Mặc định lần đầu dùng P = 100,000, a = 3.5%, y = 30 năm.
     */
    public static Mortgage loadMortgage(Context context) {
        Mortgage mortgage = new Mortgage();
        if (context == null) return mortgage;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        try {
            // Read legacy float values as well as the new lossless double strings.
            java.util.Map<String, ?> values = prefs.getAll();
            double principal = readDouble(values.get(KEY_PRINCIPAL), 100000.0);
            double rate = readDouble(values.get(KEY_INTEREST_RATE), 3.5);
            int years = prefs.getInt(KEY_YEARS, 30);
            if (Mortgage.validateInputs(principal, rate, years)) {
                return new Mortgage(principal, rate, years);
            }
        } catch (IllegalArgumentException | ClassCastException ignored) {
            // Corrupt or incompatible preferences: use safe defaults.
        }
        return mortgage;
    }

    private static double readDouble(Object value, double fallback) {
        if (value == null) return fallback;
        return Double.parseDouble(value.toString());
    }

    /**
     * Xóa toàn bộ dữ liệu đã lưu trong SharedPreferences.
     */
    public static void clearMortgage(Context context) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
