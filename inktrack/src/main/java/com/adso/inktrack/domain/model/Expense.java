package com.adso.inktrack.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Expense extends AbstractEntity {

    private String concept;
    private BigDecimal amount;
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private ExpenseCategory category;

    public enum ExpenseCategory {
        OPERATIONAL,
        INVENTORY,
        SERVICES,
        OTHERS
    }

    public Expense() {
        this.date = LocalDate.now();
    }

    public String getConcept() { return concept; }
    public void setConcept(String concept) { this.concept = concept; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public ExpenseCategory getCategory() { return category; }
    public void setCategory(ExpenseCategory category) { this.category = category; }
}
