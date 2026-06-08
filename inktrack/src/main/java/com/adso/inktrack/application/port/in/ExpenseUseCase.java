package com.adso.inktrack.application.port.in;

import com.adso.inktrack.domain.model.Expense;
import java.util.List;
import java.util.Optional;

public interface ExpenseUseCase {
    Optional<Expense> getById(Long id);
    List<Expense> getAll();
    Expense save(Expense expense);
    void delete(Long id);
}
