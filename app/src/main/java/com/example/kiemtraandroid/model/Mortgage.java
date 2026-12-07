package com.example.kiemtraandroid.model;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Model class đại diện cho thông tin Vay thế chấp (Mortgage) và công thức tính toán theo MVC.
 */
public class Mortgage {
    private double principal;          // Tiền vay gốc P ($) (P > 0)
    private double annualInterestRate;   // Lãi suất hàng năm a (%) (0 <= a <= 100, hỗ trợ 0%)
    private int years;                 // Kỳ hạn vay y (năm) (1 <= y <= 50)

    /** Lần đầu dùng P = 100,000, a = 3.5%, y = 30 năm */
    public Mortgage() {
        this.principal = 100000.0;
        this.annualInterestRate = 3.5;
        this.years = 30;
    }

    public Mortgage(double principal, double annualInterestRate, int years) {
        if (!validateInputs(principal, annualInterestRate, years)) {
            throw new IllegalArgumentException("Invalid mortgage inputs or non-finite result");
        }
        this.principal = principal;
        this.annualInterestRate = annualInterestRate;
        this.years = years;
    }

    // --- Validation static methods ---
    public static boolean isValidPrincipal(double principal) {
        return !Double.isNaN(principal) && !Double.isInfinite(principal) && principal > 0.0;
    }

    public static boolean isValidInterestRate(double rate) {
        return !Double.isNaN(rate) && !Double.isInfinite(rate) && rate >= 0.0 && rate <= 100.0;
    }

    public static boolean isValidYears(int years) {
        return years >= 1 && years <= 50;
    }

    public static boolean validateInputs(double principal, double rate, int years) {
        return isValidPrincipal(principal) && isValidInterestRate(rate) && isValidYears(years)
                && Double.isFinite(monthlyPayment(principal, rate, years) * (12 * years));
    }

    public boolean isValid() { return validateInputs(principal, annualInterestRate, years); }

    // Stable for rates close to zero: 1 - (1 + r)^(-N) = -expm1(-N*log1p(r)).
    private static double monthlyPayment(double principal, double annualRate, int years) {
        int n = 12 * years;
        double r = annualRate / 1200.0;
        if (r == 0.0) return principal / n;
        double denominator = -Math.expm1(-n * Math.log1p(r));
        if (denominator == 0.0) return principal / n;
        return principal * (r / denominator);
    }

    public double calculateMonthlyPayment() {
        return monthlyPayment(principal, annualInterestRate, years);
    }
    public double calculateTotalPayment() {
        return annualInterestRate / 1200.0 == 0.0 ? principal : calculateMonthlyPayment() * (12 * years);
    }
    public double calculateTotalInterest() {
        return Math.max(0.0, calculateTotalPayment() - principal);
    }
    public double getMonthlyPayment() { return calculateMonthlyPayment(); }
    public double getTotalPayment() { return calculateTotalPayment(); }
    public double getTotalInterest() { return calculateTotalInterest(); }

    // --- Formatter Helpers ---
    public String formatCurrency(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat formatter = new DecimalFormat("$#,##0.00", symbols);
        return formatter.format(amount);
    }

    public String getFormattedMonthlyPayment() {
        return formatCurrency(calculateMonthlyPayment());
    }

    public String getFormattedTotalPayment() {
        return formatCurrency(calculateTotalPayment());
    }

    public String getFormattedTotalInterest() {
        return formatCurrency(calculateTotalInterest());
    }

    public String getFormattedPrincipal() {
        return formatCurrency(principal);
    }

    public String getFormattedInterestRate() {
        return java.math.BigDecimal.valueOf(annualInterestRate).stripTrailingZeros().toPlainString() + "%";
    }

    // --- Getters & Setters ---
    public double getPrincipal() {
        return principal;
    }

    public void setPrincipal(double principal) {
        if (validateInputs(principal, annualInterestRate, years)) {
            this.principal = principal;
        }
    }

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(double annualInterestRate) {
        if (validateInputs(principal, annualInterestRate, years)) {
            this.annualInterestRate = annualInterestRate;
        }
    }

    public int getYears() {
        return years;
    }

    public void setYears(int years) {
        if (validateInputs(principal, annualInterestRate, years)) {
            this.years = years;
        }
    }
}
