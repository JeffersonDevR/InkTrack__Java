package com.adso.inktrack.application.service;

import com.adso.inktrack.application.port.in.ExpenseUseCase;
import com.adso.inktrack.application.port.out.ExpensePersistencePort;
import com.adso.inktrack.domain.model.Expense;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
public class ExpenseApplicationService implements ExpenseUseCase {

    private final ExpensePersistencePort persistencePort;

    public ExpenseApplicationService(ExpensePersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Optional<Expense> getById(Long id) {
        return persistencePort.findById(id);
    }

    @Override
    public List<Expense> getAll() {
        return persistencePort.findAll();
    }

    @Override
    @Transactional
    public Expense save(Expense expense) {
        return persistencePort.save(expense);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        persistencePort.delete(id);
    }

    public List<Expense> getExpensesByRange(LocalDate start, LocalDate end) {
        return persistencePort.findAll().stream()
                .filter(e -> !e.getDate().isBefore(start) && !e.getDate().isAfter(end))
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalExpensesToday() {
        LocalDate today = LocalDate.now();
        BigDecimal total = persistencePort.sumTotalByDateRange(today, today);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalExpensesMonth() {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
        BigDecimal total = persistencePort.sumTotalByDateRange(start, end);
        return total != null ? total : BigDecimal.ZERO;
    }
}
