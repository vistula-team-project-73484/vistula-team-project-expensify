package com.vistula.expensify.expense;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups/{groupId}")
public class ExpenseController {

    public record ExpenseRequest(
            @NotBlank @Size(max = 200) String description,
            @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal amount,
            @NotNull Long paidBy,
            List<@NotNull Long> memberIds,      // equal split
            Map<Long, BigDecimal> shares) {}    // custom split

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    @GetMapping("/expenses")
    public List<ExpenseService.Expense> list(@PathVariable long groupId) {
        return service.list(groupId);
    }

    @PostMapping("/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> create(@PathVariable long groupId, @Valid @RequestBody ExpenseRequest request) {
        return Map.of("id", service.create(groupId, request));
    }

    @PutMapping("/expenses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable long groupId, @PathVariable long id,
                       @Valid @RequestBody ExpenseRequest request) {
        service.update(groupId, id, request);
    }

    @DeleteMapping("/expenses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long groupId, @PathVariable long id) {
        service.delete(groupId, id);
    }

    @GetMapping("/balances")
    public List<ExpenseService.Balance> balances(@PathVariable long groupId) {
        return service.balances(groupId);
    }

    @GetMapping("/settlements")
    public List<SplitCalculator.Transfer> settlements(@PathVariable long groupId) {
        return service.settlements(groupId);
    }
}