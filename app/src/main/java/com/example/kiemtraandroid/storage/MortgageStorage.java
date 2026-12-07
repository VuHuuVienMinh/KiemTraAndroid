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
        if (context == null || mortgage == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putFloat(KEY_PRINCIPAL, (float) mortgage.getPrincipal());
        editor.putFloat(KEY_INTEREST_RATE, (float) mortgage.getAnnualInterestRate());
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
        if (prefs.contains(KEY_PRINCIPAL)) {
            mortgage.setPrincipal(prefs.getFloat(KEY_PRINCIPAL, 100000.0f));
            mortgage.setAnnualInterestRate(prefs.getFloat(KEY_INTEREST_RATE, 3.5f));
            mortgage.setYears(prefs.getInt(KEY_YEARS, 30));
        }
        return mortgage;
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
