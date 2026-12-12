package com.example.electricitybill;

/** Satu rekod bil = satu baris dalam jadual "bill". */
public class Bill {
    public long id;
    public String month;
    public int unit;
    public double totalCharges;
    public int rebate;        // peratus 0 - 5
    public double finalCost;

    public Bill(long id, String month, int unit, double totalCharges, int rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.unit = unit;
        this.totalCharges = totalCharges;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }
}