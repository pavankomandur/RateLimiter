package com.document.mortgageprocess.model;

/**
 * Model class to represent a mortgage record
 */
public class MortgageRecord {
    private String mortgageNumber;

    public MortgageRecord(String mortgageNumber) {
        this.mortgageNumber = mortgageNumber;
    }

    public String getMortgageNumber() {
        return mortgageNumber;
    }

    public void setMortgageNumber(String mortgageNumber) {
        this.mortgageNumber = mortgageNumber;
    }

    @Override
    public String toString() {
        return "MortgageRecord{" +
                "mortgageNumber='" + mortgageNumber + '\'' +
                '}';
    }
}

