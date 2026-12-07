package com.example.kiemtraandroid.model;

public class TipCalculator {
    private double billAmount;       // B >= 0
    private double discountPercent;  // 0 <= d <= 100 (mặc định 0)
    private double tipPercent;       // 0 <= t <= 100 (mặc định 10)
    private int numberOfPeople;      // 1 <= k <= 20 (mặc định 1)

    public TipCalculator() {
        reset();
    }

    /** Đặt lại các tham số về giá trị mặc định theo quy ước */
    public void reset() {
        this.billAmount = 0.0;
        this.discountPercent = 0.0;
        this.tipPercent = 10.0;
        this.numberOfPeople = 1;
    }

    // Kiểm tra tính hợp lệ từng đầu vào
    public static boolean isValidBill(double bill) {
        return !Double.isNaN(bill) && !Double.isInfinite(bill) && bill >= 0.0;
    }

    public static boolean isValidPercent(double percent) {
        return !Double.isNaN(percent) && !Double.isInfinite(percent)
                && percent >= 0.0 && percent <= 100.0;
    }

    public static boolean isValidPeople(int people) {
        return people >= 1 && people <= 20;
    }

    public static boolean validateInputs(double bill, double discount, double tip, int people) {
        if (!isValidBill(bill) || !isValidPercent(discount)
                || !isValidPercent(tip) || !isValidPeople(people)) return false;
        double subtotal = bill - bill * (discount / 100.0);
        return Double.isFinite(subtotal + subtotal * (tip / 100.0));
    }

    // Các hàm tính toán nghiệp vụ (không làm tròn trung gian)
    /** Tiền giảm G = B * d / 100 */
    public double calculateDiscount() {
        return billAmount * (discountPercent / 100.0);
    }

    /** Tiền sau giảm S = B - G */
    public double calculateSubtotalAfterDiscount() {
        return billAmount - calculateDiscount();
    }

    /** Tiền tip T = S * t / 100 */
    public double calculateTip() {
        return calculateSubtotalAfterDiscount() * (tipPercent / 100.0);
    }

    /** Tổng thanh toán H = S + T */
    public double calculateTotal() {
        return calculateSubtotalAfterDiscount() + calculateTip();
    }

    /** Tiền mỗi người C = H / k */
    public double calculatePerPerson() {
        if (!isValidPeople(numberOfPeople)) {
            return 0.0;
        }
        return calculateTotal() / numberOfPeople;
    }

    // Getter & Setter
    public double getBillAmount() { return billAmount; }
    public void setBillAmount(double billAmount) {
        if (isValidBill(billAmount)) this.billAmount = billAmount;
    }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) {
        if (isValidPercent(discountPercent)) this.discountPercent = discountPercent;
    }

    public double getTipPercent() { return tipPercent; }
    public void setTipPercent(double tipPercent) {
        if (isValidPercent(tipPercent)) this.tipPercent = tipPercent;
    }

    public int getNumberOfPeople() { return numberOfPeople; }
    public void setNumberOfPeople(int numberOfPeople) {
        if (isValidPeople(numberOfPeople)) this.numberOfPeople = numberOfPeople;
    }
}