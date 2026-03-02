package com.document.documentparse;

public class ClaimStatusRecord {
    private final String expectedClaimStatus;
    private final String expectedDisposition;
    private final String expectedEdits;

    public ClaimStatusRecord(String expectedClaimStatus, String expectedDisposition, String expectedEdits) {
        this.expectedClaimStatus = expectedClaimStatus;
        this.expectedDisposition = expectedDisposition;
        this.expectedEdits = expectedEdits;
    }

    public String getExpectedClaimStatus() {
        return expectedClaimStatus;
    }

    public String getExpectedDisposition() {
        return expectedDisposition;
    }

    public String getExpectedEdits() {
        return expectedEdits;
    }

    @Override
    public String toString() {
        return "ClaimStatusRecord{" +
                "expectedClaimStatus='" + expectedClaimStatus + '\'' +
                ", expectedDisposition='" + expectedDisposition + '\'' +
                ", expectedEdits='" + expectedEdits + '\'' +
                '}';
    }
}

