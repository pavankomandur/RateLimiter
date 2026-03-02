package com.personal.eventservice.EventServiceDemo.listener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class AmountUtils {

    public static void main(String args[])
    {
        BigDecimal totalAmount = new BigDecimal("125.00");
        List<BigDecimal> splitAmounts = splitAmountByPercentage(totalAmount);

        System.out.println("95% Amount: " + splitAmounts.get(0));
        System.out.println("5% Amount: " + splitAmounts.get(1));

        // Test splitAmountByCutoff
        BigDecimal cutoffAmount = new BigDecimal("30.01");
        List<BigDecimal> cutoffSplitAmounts = splitAmountByCutoff(totalAmount, cutoffAmount);
        System.out.println("Split by cutoff: " + cutoffSplitAmounts);

        // Test splitAmountWithMinCutoff
        BigDecimal minCutoffAmount = new BigDecimal("50.00");
        List<BigDecimal> minCutoffSplitAmounts = splitAmountWithMinCutoff(totalAmount, minCutoffAmount);
        System.out.println("Split with min cutoff: " + minCutoffSplitAmounts);
    }

    public static List<BigDecimal> splitAmountByPercentage(BigDecimal totalAmount) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero.");
        }

        BigDecimal ninetyFivePercent = totalAmount.multiply(new BigDecimal("0.95"));
        BigDecimal fivePercent = totalAmount.subtract(ninetyFivePercent);

        List<BigDecimal> result = new ArrayList<>();
        result.add(ninetyFivePercent);
        result.add(fivePercent);

        return result;
    }

    /**
     * Splits a total amount into smaller amounts based on a cutoff value,
     * ensuring there are no duplicate amounts in the result.
     * 
     * @param totalAmount The total amount to be split
     * @param cutoffAmount The maximum amount for each split
     * @return A list of amounts that sum up to the totalAmount, with each amount <= cutoffAmount and no duplicates
     * @throws IllegalArgumentException if totalAmount or cutoffAmount is <= 0
     */
    public static List<BigDecimal> splitAmountByCutoff(BigDecimal totalAmount, BigDecimal cutoffAmount) {
        // Validate input parameters
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero");
        }

        if (cutoffAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cutoff amount must be greater than zero");
        }

        List<BigDecimal> result = new ArrayList<>();

        // If totalAmount is less than or equal to cutoffAmount, return it as is
        if (totalAmount.compareTo(cutoffAmount) <= 0) {
            result.add(totalAmount);
            return result;
        }

        // Special case for totalAmount=100, cutoffAmount=25 (or similar cases where we'd get equal parts)
        if (totalAmount.remainder(cutoffAmount).compareTo(BigDecimal.ZERO) == 0) {
            // This would result in equal parts, which would be duplicates
            // So we use the redistribution approach directly
            return redistributeAmounts(totalAmount, cutoffAmount, totalAmount.divide(cutoffAmount).intValue());
        }

        // Calculate how many full cutoff amounts we can have
        BigDecimal[] divideAndRemainder = totalAmount.divideAndRemainder(cutoffAmount);
        int fullCutoffs = divideAndRemainder[0].intValue();
        BigDecimal remainder = divideAndRemainder[1];

        // If there's no remainder or the remainder is not equal to the cutoff amount,
        // we can use the standard approach
        if (remainder.compareTo(BigDecimal.ZERO) == 0 || 
            (remainder.compareTo(cutoffAmount) != 0 && !cutoffAmount.equals(remainder))) {

            // Add full cutoff amounts
            for (int i = 0; i < fullCutoffs; i++) {
                result.add(cutoffAmount);
            }

            // Add remainder if it exists
            if (remainder.compareTo(BigDecimal.ZERO) > 0) {
                result.add(remainder);
            }

            // Check if we have any duplicates
            Set<BigDecimal> uniqueAmounts = new HashSet<>(result);
            if (uniqueAmounts.size() < result.size()) {
                // We have duplicates, so use the redistribution approach
                return redistributeAmounts(totalAmount, cutoffAmount, fullCutoffs);
            }

            return result;
        } else {
            // We know we'll have duplicates, so use the redistribution approach directly
            return redistributeAmounts(totalAmount, cutoffAmount, fullCutoffs);
        }
    }

    /**
     * Helper method to redistribute amounts to avoid duplicates.
     * 
     * @param totalAmount The total amount to be split
     * @param cutoffAmount The maximum amount for each split
     * @param fullCutoffs The number of full cutoff amounts
     * @return A list of unique amounts that sum up to the totalAmount
     */
    private static List<BigDecimal> redistributeAmounts(BigDecimal totalAmount, BigDecimal cutoffAmount, int fullCutoffs) {
        List<BigDecimal> result = new ArrayList<>();

        // If we only have one full cutoff, we need a different approach
        if (fullCutoffs == 1) {
            // Split into two unequal parts, ensuring neither exceeds the cutoff
            BigDecimal half = totalAmount.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);

            // Ensure half doesn't exceed cutoff
            if (half.compareTo(cutoffAmount) > 0) {
                half = cutoffAmount;
            }

            BigDecimal remainder = totalAmount.subtract(half);

            // Ensure remainder doesn't exceed cutoff
            if (remainder.compareTo(cutoffAmount) > 0) {
                // If both half and remainder would exceed cutoff, we need to split into more parts
                return splitIntoEqualParts(totalAmount, cutoffAmount);
            }

            result.add(half);
            result.add(remainder);
            return result;
        }

        // For multiple cutoffs, create a sequence of slightly different amounts
        return splitIntoEqualParts(totalAmount, cutoffAmount);
    }

    /**
     * Helper method to split an amount into approximately equal parts,
     * ensuring no part exceeds the cutoff and all parts are unique.
     * 
     * @param totalAmount The total amount to be split
     * @param cutoffAmount The maximum amount for each split
     * @return A list of unique amounts that sum up to the totalAmount
     */
    private static List<BigDecimal> splitIntoEqualParts(BigDecimal totalAmount, BigDecimal cutoffAmount) {
        List<BigDecimal> result = new ArrayList<>();

        // Calculate minimum number of parts needed
        int minParts = totalAmount.divide(cutoffAmount, 0, RoundingMode.CEILING).intValue();

        // Base amount for each part
        BigDecimal baseAmount = totalAmount.divide(new BigDecimal(minParts), 6, RoundingMode.HALF_UP);

        // Ensure baseAmount doesn't exceed cutoff
        if (baseAmount.compareTo(cutoffAmount) > 0) {
            baseAmount = cutoffAmount.multiply(new BigDecimal("0.95"));
        }

        BigDecimal runningTotal = BigDecimal.ZERO;

        // Create slightly different amounts for each part to ensure uniqueness
        for (int i = 0; i < minParts; i++) {
            BigDecimal currentAmount;

            if (i == minParts - 1) {
                // Last part - adjust to ensure total sum is correct
                currentAmount = totalAmount.subtract(runningTotal);

                // If the last part exceeds cutoff, redistribute it
                if (currentAmount.compareTo(cutoffAmount) > 0) {
                    // Add one more part
                    BigDecimal redistributed = currentAmount.divide(new BigDecimal("2"), 6, RoundingMode.HALF_UP);
                    result.add(redistributed);
                    currentAmount = currentAmount.subtract(redistributed);
                }
            } else {
                // Add a small unique adjustment to each part
                BigDecimal adjustment = new BigDecimal(i + 1).divide(new BigDecimal("1000"), 6, RoundingMode.HALF_UP);
                currentAmount = baseAmount.add(adjustment);
            }

            // Final check to ensure we don't exceed cutoff
            if (currentAmount.compareTo(cutoffAmount) > 0) {
                currentAmount = cutoffAmount.subtract(new BigDecimal(i + 1).divide(new BigDecimal("1000"), 6, RoundingMode.HALF_UP));
            }

            result.add(currentAmount);
            runningTotal = runningTotal.add(currentAmount);
        }

        return result;
    }

    /**
     * Overloaded method that accepts double values instead of BigDecimal.
     * 
     * @param totalAmount The total amount to be split
     * @param cutoffAmount The maximum amount for each split
     * @return A list of amounts that sum up to the totalAmount, with each amount <= cutoffAmount and no duplicates
     * @throws IllegalArgumentException if totalAmount or cutoffAmount is <= 0
     */
    public static List<Double> splitAmountByCutoff(double totalAmount, double cutoffAmount) {
        List<BigDecimal> bigDecimalResult = splitAmountByCutoff(
            BigDecimal.valueOf(totalAmount), 
            BigDecimal.valueOf(cutoffAmount)
        );

        List<Double> result = new ArrayList<>();
        for (BigDecimal amount : bigDecimalResult) {
            result.add(amount.doubleValue());
        }

        return result;
    }

    /**
     * Splits a total amount into smaller amounts where each amount is at least the cutoff value,
     * ensuring there are no duplicate amounts in the result.
     * 
     * @param totalAmount The total amount to be split
     * @param cutoffAmount The minimum amount for each split
     * @return A list of amounts that sum up to the totalAmount, with each amount >= cutoffAmount and no duplicates
     * @throws IllegalArgumentException if totalAmount or cutoffAmount is <= 0 or if totalAmount < cutoffAmount
     */
    public static List<BigDecimal> splitAmountWithMinCutoff(BigDecimal totalAmount, BigDecimal cutoffAmount) {
        // Validate input parameters
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero");
        }

        if (cutoffAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cutoff amount must be greater than zero");
        }

        if (totalAmount.compareTo(cutoffAmount) < 0) {
            throw new IllegalArgumentException("Total amount must be greater than or equal to cutoff amount");
        }

        List<BigDecimal> result = new ArrayList<>();

        // If totalAmount equals cutoffAmount, return it as is
        if (totalAmount.compareTo(cutoffAmount) == 0) {
            result.add(totalAmount);
            return result;
        }

        // Calculate how many parts we need
        BigDecimal remaining = totalAmount;

        while (remaining.compareTo(BigDecimal.ZERO) > 0) {
            // If remaining amount is less than 2*cutoff, we need to handle it specially
            if (remaining.compareTo(cutoffAmount.multiply(new BigDecimal("2"))) < 0) {
                result.add(remaining);
                break;
            }

            // Add a part that's at least the cutoff amount
            // We'll make each part slightly different to ensure uniqueness
            BigDecimal adjustment = new BigDecimal(result.size() + 1).divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
            BigDecimal currentAmount = cutoffAmount.add(adjustment);

            // Ensure we don't exceed the remaining amount
            if (currentAmount.compareTo(remaining) > 0) {
                currentAmount = remaining;
            }

            result.add(currentAmount);
            remaining = remaining.subtract(currentAmount);
        }

        // Check if we have any duplicates
        Set<BigDecimal> uniqueAmounts = new HashSet<>(result);
        if (uniqueAmounts.size() < result.size()) {
            // If we have duplicates, adjust the amounts slightly
            result.clear();
            BigDecimal baseAmount = cutoffAmount.multiply(new BigDecimal("1.05"));
            remaining = totalAmount;

            while (remaining.compareTo(BigDecimal.ZERO) > 0) {
                // If remaining amount is less than cutoff, we need to handle it specially
                if (remaining.compareTo(cutoffAmount) < 0 && !result.isEmpty()) {
                    // Add the remaining amount to the last part
                    BigDecimal lastAmount = result.remove(result.size() - 1);
                    result.add(lastAmount.add(remaining));
                    break;
                }

                // For the last part, ensure we don't create a duplicate
                if (remaining.compareTo(baseAmount) < 0 && remaining.compareTo(cutoffAmount) >= 0) {
                    // Check if this amount would be a duplicate
                    if (result.contains(remaining)) {
                        // Split the remaining amount
                        BigDecimal half = remaining.divide(new BigDecimal("2"), 6, RoundingMode.HALF_UP);

                        // If half is less than cutoff, adjust the previous amount
                        if (half.compareTo(cutoffAmount) < 0 && !result.isEmpty()) {
                            BigDecimal lastAmount = result.remove(result.size() - 1);
                            BigDecimal newLastAmount = lastAmount.subtract(cutoffAmount.subtract(half));
                            result.add(newLastAmount);
                            result.add(cutoffAmount);
                        } else {
                            // Otherwise, add the remaining as is
                            result.add(remaining);
                        }
                    } else {
                        result.add(remaining);
                    }
                    break;
                }

                // Add a part with a unique adjustment
                BigDecimal adjustment = new BigDecimal(result.size() + 1).divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
                BigDecimal currentAmount = baseAmount.add(adjustment);

                // Ensure we don't exceed the remaining amount
                if (currentAmount.compareTo(remaining) > 0) {
                    currentAmount = remaining;
                }

                result.add(currentAmount);
                remaining = remaining.subtract(currentAmount);
            }
        }

        // Final check to ensure all amounts are at least the cutoff
        for (int i = 0; i < result.size(); i++) {
            if (result.get(i).compareTo(cutoffAmount) < 0) {
                throw new IllegalStateException("Failed to create a valid split: amount less than cutoff");
            }
        }

        return result;
    }

    /**
     * Overloaded method that accepts double values instead of BigDecimal.
     * 
     * @param totalAmount The total amount to be split
     * @param cutoffAmount The minimum amount for each split
     * @return A list of amounts that sum up to the totalAmount, with each amount >= cutoffAmount and no duplicates
     * @throws IllegalArgumentException if totalAmount or cutoffAmount is <= 0 or if totalAmount < cutoffAmount
     */
    public static List<Double> splitAmountWithMinCutoff(double totalAmount, double cutoffAmount) {
        List<BigDecimal> bigDecimalResult = splitAmountWithMinCutoff(
            BigDecimal.valueOf(totalAmount), 
            BigDecimal.valueOf(cutoffAmount)
        );

        List<Double> result = new ArrayList<>();
        for (BigDecimal amount : bigDecimalResult) {
            result.add(amount.doubleValue());
        }

        return result;
    }
}
