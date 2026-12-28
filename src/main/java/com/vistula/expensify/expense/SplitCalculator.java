package com.vistula.expensify.expense;

import java.math.BigDecimal;
import java.util.*;

public final class SplitCalculator {

    public record Transfer(long fromMemberId, long toMemberId, BigDecimal amount) {}

    private SplitCalculator() {}

    // Works in cents so no money is lost; leftover cents go to the first members.
    public static Map<Long, BigDecimal> equalSplit(BigDecimal amount, List<Long> memberIds) {
        List<Long> ids = memberIds.stream().distinct().toList();
        long cents = amount.movePointRight(2).longValueExact();
        long base = cents / ids.size();
        long extra = cents % ids.size();
        Map<Long, BigDecimal> shares = new LinkedHashMap<>();
        for (int i = 0; i < ids.size(); i++) {
            shares.put(ids.get(i), BigDecimal.valueOf(base + (i < extra ? 1 : 0), 2));
        }
        return shares;
    }

    // Positive balance = is owed money, negative = owes money.
    // Repeatedly lets the biggest debtor pay the biggest creditor.
    public static List<Transfer> settle(Map<Long, BigDecimal> balances) {
        Map<Long, BigDecimal> left = new TreeMap<>(balances);
        List<Transfer> transfers = new ArrayList<>();
        while (!left.isEmpty()) {
            var debtor = Collections.min(left.entrySet(), Map.Entry.comparingByValue());
            var creditor = Collections.max(left.entrySet(), Map.Entry.comparingByValue());
            if (debtor.getValue().signum() >= 0 || creditor.getValue().signum() <= 0) break;

            long from = debtor.getKey();
            long to = creditor.getKey();
            BigDecimal pay = debtor.getValue().negate().min(creditor.getValue());
            transfers.add(new Transfer(from, to, pay));
            left.merge(from, pay, BigDecimal::add);
            left.merge(to, pay.negate(), BigDecimal::add);
        }
        return transfers;
    }
}