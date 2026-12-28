package com.vistula.expensify.expense;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ExpenseService {

    public record Expense(long id, String description, BigDecimal amount, long paidBy,
                          Map<Long, BigDecimal> shares) {}

    public record Balance(long memberId, String name, BigDecimal balance) {}

    private final JdbcTemplate jdbc;

    public ExpenseService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Expense> list(long groupId) {
        requireGroup(groupId);
        return jdbc.query(
                "select id, description, amount, paid_by from expenses where group_id = ? order by id",
                (rs, n) -> new Expense(rs.getLong("id"), rs.getString("description"),
                        rs.getBigDecimal("amount"), rs.getLong("paid_by"), shares(rs.getLong("id"))),
                groupId);
    }

    @Transactional
    public long create(long groupId, ExpenseController.ExpenseRequest r) {
        Map<Long, BigDecimal> shares = validShares(groupId, r);
        Long id = jdbc.queryForObject(
                "insert into expenses (group_id, paid_by, description, amount) values (?, ?, ?, ?) returning id",
                Long.class, groupId, r.paidBy(), r.description(), r.amount());
        saveShares(id, shares);
        return id;
    }

    @Transactional
    public void update(long groupId, long id, ExpenseController.ExpenseRequest r) {
        Map<Long, BigDecimal> shares = validShares(groupId, r);
        int rows = jdbc.update(
                "update expenses set paid_by = ?, description = ?, amount = ? where id = ? and group_id = ?",
                r.paidBy(), r.description(), r.amount(), id, groupId);
        if (rows == 0) throw new ResponseStatusException(NOT_FOUND, "Expense not found");
        jdbc.update("delete from expense_shares where expense_id = ?", id);
        saveShares(id, shares);
    }

    public void delete(long groupId, long id) {
        if (jdbc.update("delete from expenses where id = ? and group_id = ?", id, groupId) == 0) {
            throw new ResponseStatusException(NOT_FOUND, "Expense not found");
        }
    }

    // Balance = what the member paid minus their share of all expenses.
    public List<Balance> balances(long groupId) {
        requireGroup(groupId);
        return jdbc.query("""
                select m.id, m.name,
                  coalesce((select sum(amount) from expenses e where e.paid_by = m.id), 0)
                - coalesce((select sum(amount) from expense_shares s where s.member_id = m.id), 0) as balance
                from members m where m.group_id = ? order by m.id
                """,
                (rs, n) -> new Balance(rs.getLong("id"), rs.getString("name"), rs.getBigDecimal("balance")),
                groupId);
    }

    public List<SplitCalculator.Transfer> settlements(long groupId) {
        Map<Long, BigDecimal> map = new HashMap<>();
        balances(groupId).forEach(b -> map.put(b.memberId(), b.balance()));
        return SplitCalculator.settle(map);
    }

    private Map<Long, BigDecimal> validShares(long groupId, ExpenseController.ExpenseRequest r) {
        requireGroup(groupId);
        boolean equal = r.memberIds() != null && !r.memberIds().isEmpty();
        boolean custom = r.shares() != null && !r.shares().isEmpty();
        if (equal == custom) throw bad("Send either memberIds or shares");

        Map<Long, BigDecimal> shares = equal
                ? SplitCalculator.equalSplit(r.amount(), r.memberIds())
                : r.shares();

        Set<Long> members = new HashSet<>(
                jdbc.queryForList("select id from members where group_id = ?", Long.class, groupId));
        if (!members.contains(r.paidBy()) || !members.containsAll(shares.keySet())) {
            throw bad("Payer and participants must belong to the group");
        }
        if (shares.values().stream().anyMatch(v -> v == null || v.signum() < 0
                || v.stripTrailingZeros().scale() > 2)) {
            throw bad("Shares must be positive or zero, with at most 2 decimals");
        }
        BigDecimal total = shares.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(r.amount()) != 0) throw bad("Shares must add up to the amount");
        return shares;
    }

    private Map<Long, BigDecimal> shares(long expenseId) {
        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        jdbc.query("select member_id, amount from expense_shares where expense_id = ? order by member_id",
                rs -> { result.put(rs.getLong("member_id"), rs.getBigDecimal("amount")); },
                expenseId);
        return result;
    }

    private void saveShares(long expenseId, Map<Long, BigDecimal> shares) {
        shares.forEach((memberId, amount) -> jdbc.update(
                "insert into expense_shares (expense_id, member_id, amount) values (?, ?, ?)",
                expenseId, memberId, amount));
    }

    private void requireGroup(long groupId) {
        Integer count = jdbc.queryForObject(
                "select count(*) from expense_groups where id = ?", Integer.class, groupId);
        if (count == null || count == 0) throw new ResponseStatusException(NOT_FOUND, "Group not found");
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(BAD_REQUEST, message);
    }
}