package com.vistula.expensify.expense;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SplitCalculatorTest {

    @Test
    void equalSplitKeepsEveryCent() {
        var shares = SplitCalculator.equalSplit(new BigDecimal("10.00"), List.of(1L, 2L, 3L));
        assertEquals(new BigDecimal("3.34"), shares.get(1L));
        assertEquals(new BigDecimal("3.33"), shares.get(3L));
    }

    @Test
    void settleUpPaysTheCreditor() {
        var transfers = SplitCalculator.settle(Map.of(
                1L, new BigDecimal("20.00"),
                2L, new BigDecimal("-15.00"),
                3L, new BigDecimal("-5.00")));
        assertEquals(List.of(
                new SplitCalculator.Transfer(2L, 1L, new BigDecimal("15.00")),
                new SplitCalculator.Transfer(3L, 1L, new BigDecimal("5.00"))), transfers);
    }
}