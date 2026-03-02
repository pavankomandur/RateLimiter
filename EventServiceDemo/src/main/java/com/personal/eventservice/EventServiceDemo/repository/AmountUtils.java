package com.personal.eventservice.EventServiceDemo.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AmountUtils {

    /**
     * Splits a total amount into smaller amounts based on a cutoff value,
     * ensuring there are no duplicate amounts in the result, and prioritizing
     * amounts close to the minimum cutoff.
     *
     * @param totalAmount The total amount to be split.
     * @param minCutoff   The minimum amount for each split.
     * @return A list of amounts that sum up to the totalAmount, with each amount >= minCutoff and no duplicates.
     * @throws IllegalArgumentException if totalAmount or minCutoff is <= 0 or if totalAmount < minCutoff.
     */
    public static List<BigDecimal> splitAmountWithMinCutoff(BigDecimal totalAmount, BigDecimal minCutoff) {
        // Validate input parameters
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero");
        }

        if (minCutoff.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cutoff amount must be greater than zero");
        }

        if (totalAmount.compareTo(minCutoff) < 0) {
            throw new IllegalArgumentException("Total amount must be greater than or equal to cutoff amount");
        }

        List<BigDecimal> result = new ArrayList<>();
        BigDecimal remainingAmount = totalAmount;
        Set<BigDecimal> uniqueAmounts = new HashSet<>();

        while (remainingAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal currentAmount;

            // If the remaining amount is close to the minCutoff, use it directly
            if (remainingAmount.compareTo(minCutoff.multiply(new BigDecimal("1.1"))) <= 0) {
                currentAmount = remainingAmount;
            } else {
                // Start with the minimum cutoff and add a small adjustment
                currentAmount = minCutoff.add(new BigDecimal("0.01")); // Small adjustment
            }

            // Ensure currentAmount does not exceed remainingAmount
            if (currentAmount.compareTo(remainingAmount) > 0) {
                currentAmount = remainingAmount;
            }

            // Check for duplicates and adjust if necessary
            if (uniqueAmounts.contains(currentAmount)) {
                // Try a slightly different amount
                BigDecimal adjustedAmount = currentAmount.add(new BigDecimal("0.02"));
                if (adjustedAmount.compareTo(remainingAmount) <= 0 && !uniqueAmounts.contains(adjustedAmount)) {
                    currentAmount = adjustedAmount;
                } else {
                    // If adjustment doesn't work, use remaining amount
                    currentAmount = remainingAmount;
                }
            }

            result.add(currentAmount);
            uniqueAmounts.add(currentAmount);
            remainingAmount = remainingAmount.subtract(currentAmount);
        }

        return result;
    }

    public static void main(String[] args) {
        // Define the total amount and minimum cutoff
        BigDecimal totalAmount = new BigDecimal("150");
        BigDecimal minCutoff = new BigDecimal("50");

        // Call the splitAmountWithMinCutoff method
        List<BigDecimal> splitAmounts = AmountUtils.splitAmountWithMinCutoff(totalAmount, minCutoff);

        // Print the results
        System.out.println("Split amounts:");
        for (BigDecimal amount : splitAmounts) {
            System.out.println(amount);
        }
    }
}