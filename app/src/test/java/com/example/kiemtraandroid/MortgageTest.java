package com.example.kiemtraandroid;

import com.example.kiemtraandroid.model.Mortgage;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Kiểm thử đơn vị (Unit Test) cho mô hình Mortgage.
 */
public class MortgageTest {

    private static final double DELTA = 0.05; // Độ lệch cho phép trong tính toán số thực

    @Test
    public void testDefaultMortgageCalculation() {
        // Mặc định: $100,000, 3.5%, 30 năm (360 tháng)
        Mortgage mortgage = new Mortgage();

        // 1. Tiền trả hằng tháng = 100000 * (0.0029166667 / (1 - (1+0.0029166667)^(-360))) ~ $449.04
        assertEquals(449.04, mortgage.calculateMonthlyPayment(), DELTA);

        // 2. Tổng tiền trả = 449.04 * 360 ~ $161,656.09
        assertEquals(161656.09, mortgage.calculateTotalPayment(), DELTA);

        // 3. Tổng tiền lãi = 161,656.09 - 100,000 ~ $61,656.09
        assertEquals(61656.09, mortgage.calculateTotalInterest(), DELTA);
    }

    @Test
    public void testStandardInterestRateCalculation() {
        // Tiền vay $100,000, Lãi suất 6.0%/năm, Kỳ hạn 15 năm (180 tháng)
        Mortgage mortgage = new Mortgage(100000.0, 6.0, 15);

        assertEquals(843.86, mortgage.calculateMonthlyPayment(), DELTA);
        assertEquals(151894.23, mortgage.calculateTotalPayment(), DELTA);
        assertEquals(51894.23, mortgage.calculateTotalInterest(), DELTA);
    }

    @Test
    public void testZeroPercentInterestRateCalculation() {
        // Lãi suất 0%: Tiền vay $120,000, Lãi suất 0.0%, Kỳ hạn 10 năm (120 tháng)
        Mortgage mortgage = new Mortgage(120000.0, 0.0, 10);

        // Tiền trả hằng tháng = $120,000 / 120 = $1,000.00
        assertEquals(1000.00, mortgage.calculateMonthlyPayment(), DELTA);
        assertEquals(120000.00, mortgage.calculateTotalPayment(), DELTA);
        assertEquals(0.00, mortgage.calculateTotalInterest(), DELTA);
    }

    @Test
    public void testCustomTerm7YearsCalculation() {
        // Kỳ hạn tùy chọn 7 năm (84 tháng): Tiền vay $240,000, Lãi suất 4.5%/năm
        Mortgage mortgage = new Mortgage(240000.0, 4.5, 7);

        assertEquals(3336.04, mortgage.calculateMonthlyPayment(), DELTA);
        assertEquals(280227.25, mortgage.calculateTotalPayment(), DELTA);
        assertEquals(40227.25, mortgage.calculateTotalInterest(), DELTA);
    }

    @Test
    public void testInputValidationRules() {
        // Kiểm tra Tiền vay P (P > 0)
        assertTrue(Mortgage.isValidPrincipal(100000.0));
        assertFalse(Mortgage.isValidPrincipal(0.0));
        assertFalse(Mortgage.isValidPrincipal(-500.0));

        // Kiểm tra Lãi suất a (0% đến 100%)
        assertTrue("Hỗ trợ lãi suất 0%", Mortgage.isValidInterestRate(0.0));
        assertTrue(Mortgage.isValidInterestRate(3.5));
        assertFalse(Mortgage.isValidInterestRate(-1.0));
        assertFalse(Mortgage.isValidInterestRate(105.0));

        // Kiểm tra Số năm kỳ hạn (1 đến 50 năm)
        assertTrue("Hỗ trợ 10 năm", Mortgage.isValidYears(10));
        assertTrue("Hỗ trợ 15 năm", Mortgage.isValidYears(15));
        assertTrue("Hỗ trợ 30 năm", Mortgage.isValidYears(30));
        assertTrue("Hỗ trợ kỳ hạn tùy chọn 7 năm", Mortgage.isValidYears(7));
        assertFalse(Mortgage.isValidYears(0));
        assertFalse(Mortgage.isValidYears(55));
    }

    @Test
    public void testFormattedOutputs() {
        Mortgage mortgage = new Mortgage(100000.0, 3.5, 30);
        assertEquals("$100,000.00", mortgage.getFormattedPrincipal());
        assertEquals("3.5%", mortgage.getFormattedInterestRate());
        assertEquals("$449.04", mortgage.getFormattedMonthlyPayment());
    }
}
