package com.example.electricitybill;

import java.util.Locale;

/**
 * Formula kiraan bil elektrik.
 * Digunakan oleh MainActivity (kira terus) dan DetailActivity (Update).
 */
public class BillCalculator {

    public static final int MIN_UNIT = 1;
    public static final int MAX_UNIT = 1000;

    // Kadar blok dalam RM per kWh (21.8 sen = RM 0.218)
    private static final double RATE_BLOCK_1 = 0.218; // 1 - 200 kWh
    private static final double RATE_BLOCK_2 = 0.334; // 201 - 300 kWh
    private static final double RATE_BLOCK_3 = 0.516; // 301 - 600 kWh
    private static final double RATE_BLOCK_4 = 0.546; // 601 - 1000 kWh

    /** Kira jumlah caj (RM) mengikut blok penggunaan. */
    public static double calculateTotalCharges(int unit) {
        double total = 0;
        int remaining = unit;

        int block1 = Math.min(remaining, 200);   // 200 kWh pertama
        total += block1 * RATE_BLOCK_1;
        remaining -= block1;

        int block2 = Math.min(remaining, 100);   // 100 kWh seterusnya
        total += block2 * RATE_BLOCK_2;
        remaining -= block2;

        int block3 = Math.min(remaining, 300);   // 300 kWh seterusnya
        total += block3 * RATE_BLOCK_3;
        remaining -= block3;

        total += remaining * RATE_BLOCK_4;       // baki (601 kWh ke atas)

        return total;
    }

    /** Final cost = total charges - (total charges x rebate %) */
    public static double calculateFinalCost(double totalCharges, int rebatePercent) {
        return totalCharges - (totalCharges * rebatePercent / 100.0);
    }

    /** Format nombor kepada "RM 0.00". */
    public static String formatRM(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }
}