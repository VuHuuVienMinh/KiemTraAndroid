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
        setPrincipal(principal);
        setAnnualInterestRate(annualInterestRate);
        setYears(years);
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

    // --- Business Calculations ---

    /**
     * Tính tiền trả hằng tháng (M).
     * Gọi y là số năm; N = 12 * y là số tháng; r = a / 1200 là lãi suất tháng.
     * Nếu r > 0: M = P * r / [1 - (1 + r)^(-N)]
     * Nếu r = 0: M = P / N
     */
    public double calculateMonthlyPayment() {
        if (!isValidPrincipal(principal) || !isValidYears(years)) {
            return 0.0;
        }
        int totalMonths = years * 12;
        if (totalMonths <= 0) {
            return 0.0;
        }

        if (annualInterestRate <= 0.0) {
            return principal / totalMonths;
        }

        double monthlyRate = annualInterestRate / 1200.0; // r = a / 1200
        return (principal * monthlyRate) / (1.0 - Math.pow(1.0 + monthlyRate, -totalMonths));
    }

    /**
     * Tổng số tiền phải trả A = M * N.
     */
    public double calculateTotalPayment() {
        int totalMonths = years * 12;
        return calculateMonthlyPayment() * totalMonths;
    }

    /**
     * Tổng tiền lãi I = A - P.
     * Nếu r = 0: I = 0.
     */
    public double calculateTotalInterest() {
        if (annualInterestRate <= 0.0) {
            return 0.0;
        }
        double totalPayment = calculateTotalPayment();
        double interest = totalPayment - principal;
        return interest < 0 ? 0.0 : interest;
    }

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
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat formatter = new DecimalFormat("0.##", symbols);
        return formatter.format(annualInterestRate) + "%";
    }

    // --- Getters & Setters ---
    public double getPrincipal() {
        return principal;
    }

    public void setPrincipal(double principal) {
        if (isValidPrincipal(principal)) {
            this.principal = principal;
        }
    }

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(double annualInterestRate) {
        if (isValidInterestRate(annualInterestRate)) {
            this.annualInterestRate = annualInterestRate;
        }
    }

    public int getYears() {
        return years;
    }

    public void setYears(int years) {
        if (isValidYears(years)) {
            this.years = years;
        }
    }
}
