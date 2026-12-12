package com.example.electricitybill;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Semak formula dengan contoh dalam arahan tugasan. */
public class BillCalculatorTest {

    private static final double DELTA = 0.0001;   // toleransi perpuluhan

    @Test
    public void sample150() {   // 150 x 0.218 = 32.70 (PDF bundarkan ke RM 32)
        assertEquals(32.70, BillCalculator.calculateTotalCharges(150), DELTA);
    }

    @Test
    public void sample250() {
        assertEquals(60.30, BillCalculator.calculateTotalCharges(250), DELTA);
    }

    @Test
    public void sample467() {
        assertEquals(163.172, BillCalculator.calculateTotalCharges(467), DELTA);
    }

    @Test
    public void sample551() {
        assertEquals(206.516, BillCalculator.calculateTotalCharges(551), DELTA);
    }

    @Test
    public void sample115() {
        assertEquals(25.07, BillCalculator.calculateTotalCharges(115), DELTA);
    }

    @Test
    public void max1000() {     // 43.6 + 33.4 + 154.8 + 218.4 = 450.20
        assertEquals(450.20, BillCalculator.calculateTotalCharges(1000), DELTA);
    }

    @Test
    public void rebate5Percent() {   // RM32 - (32 x 0.05) = RM 30.40
        assertEquals(30.40, BillCalculator.calculateFinalCost(32, 5), DELTA);
    }

    @Test
    public void formatRM() {
        assertEquals("RM 163.17", BillCalculator.formatRM(163.172));
    }
}