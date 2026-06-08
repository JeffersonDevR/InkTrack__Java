package com.adso.inktrack.infrastructure.adapter.in.salesExpenses;

import java.math.BigDecimal;

import com.adso.inktrack.domain.model.Expense;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.shared.Registration;

import java.time.LocalDate;

public class GastoForm extends FormLayout {

    private TextField conceptField = new TextField("Concept");
    private NumberField amountField = new NumberField("Amount");
    private DatePicker dateField = new DatePicker("Date");
    private ComboBox<Expense.ExpenseCategory> categoryField = new ComboBox<>("Category");

    private Button save = new Button("Save");
    private Button cancel = new Button("Cancel");

    private Binder<Expense> binder = new BeanValidationBinder<>(Expense.class);

    public GastoForm() {
        addClassName("gasto-form");

        // Configure fields
        conceptField.setRequired(true);
        conceptField.setPlaceholder("Expense description");

        amountField.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        amountField.setMin(0);
        amountField.setRequired(true);

        dateField.setValue(LocalDate.now());
        dateField.setRequired(true);

        categoryField.setItems(Expense.ExpenseCategory.values());
        categoryField.setItemLabelGenerator(cat -> {
            switch (cat) {
                case OPERATIONAL:
                    return "Operational";
                case INVENTORY:
                    return "Inventory";
                case SERVICES:
                    return "Services";
                case OTHERS:
                    return "Others";
                default:
                    return cat.name();
            }
        });
        categoryField.setRequired(true);

        // Bind fields
        binder.forField(conceptField).asRequired("Concept is required").bind(Expense::getConcept, Expense::setConcept);
        binder.forField(amountField)
                .asRequired("Amount is required")
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO,
                        value -> value != null ? value.doubleValue() : 0.0)
                .bind(Expense::getAmount, Expense::setAmount);
        binder.forField(dateField).asRequired("Date is required").bind(Expense::getDate, Expense::setDate);
        binder.forField(categoryField).asRequired("Category is required").bind(Expense::getCategory,
                Expense::setCategory);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(conceptField, amountField, dateField, categoryField, createButtonsLayout());
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setExpense(Expense expense) {
        binder.setBean(expense);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class GastoFormEvent extends com.vaadin.flow.component.ComponentEvent<GastoForm> {
        private Expense expense;

        protected GastoFormEvent(GastoForm source, Expense expense) {
            super(source, false);
            this.expense = expense;
        }

        public Expense getExpense() {
            return expense;
        }
    }

    public static class SaveEvent extends GastoFormEvent {
        SaveEvent(GastoForm source, Expense expense) {
            super(source, expense);
        }
    }

    public static class CancelEvent extends GastoFormEvent {
        CancelEvent(GastoForm source) {
            super(source, null);
        }
    }

    public Registration addSaveListener(com.vaadin.flow.component.ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }

    public Registration addCancelListener(com.vaadin.flow.component.ComponentEventListener<CancelEvent> listener) {
        return addListener(CancelEvent.class, listener);
    }
}
