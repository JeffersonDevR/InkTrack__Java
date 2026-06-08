package com.adso.inktrack.infrastructure.adapter.in.suppliers;

import com.adso.inktrack.domain.model.Delivery;
import com.adso.inktrack.domain.model.Supplier;
import com.adso.inktrack.application.service.SupplierApplicationService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.shared.Registration;

import java.time.LocalDate;

public class DeliveryForm extends FormLayout {

    private ComboBox<Supplier> supplierField = new ComboBox<>("Supplier");
    private DatePicker expectedDateField = new DatePicker("Expected Date");
    private DatePicker receivedDateField = new DatePicker("Received Date");
    private TextArea descriptionField = new TextArea("Description");
    private ComboBox<Delivery.DeliveryStatus> statusField = new ComboBox<>("Status");

    private Button save = new Button("Save");
    private Button cancel = new Button("Cancel");

    private Binder<Delivery> binder = new BeanValidationBinder<>(Delivery.class);

    private SupplierApplicationService supplierService;

    public DeliveryForm(SupplierApplicationService supplierService) {
        this.supplierService = supplierService;

        addClassName("delivery-form");

        // Configure fields
        supplierField.setItems(supplierService.getAll());
        supplierField.setItemLabelGenerator(p -> p.getName() + " - " + p.getCompany());
        supplierField.setRequired(true);

        expectedDateField.setValue(LocalDate.now());
        expectedDateField.setRequired(true);

        descriptionField.setMaxLength(500);
        descriptionField.setHeight("100px");

        statusField.setItems(Delivery.DeliveryStatus.values());
        statusField.setItemLabelGenerator(e -> {
            switch (e) {
                case PENDING:
                    return "Pending";
                case RECEIVED:
                    return "Received";
                case CANCELLED:
                    return "Cancelled";
                default:
                    return e.name();
            }
        });
        statusField.setValue(Delivery.DeliveryStatus.PENDING);
        statusField.setRequired(true);

        // Bind fields
        binder.forField(supplierField).asRequired("Supplier is required").bind(Delivery::getSupplier,
                Delivery::setSupplier);
        binder.forField(expectedDateField).asRequired("Expected date is required").bind(Delivery::getExpectedDate,
                Delivery::setExpectedDate);
        binder.bind(receivedDateField, Delivery::getReceivedDate, Delivery::setReceivedDate);
        binder.bind(descriptionField, Delivery::getDescription, Delivery::setDescription);
        binder.forField(statusField).asRequired("Status is required").bind(Delivery::getStatus, Delivery::setStatus);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(supplierField, expectedDateField, receivedDateField, descriptionField, statusField, createButtonsLayout());
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setDelivery(Delivery delivery) {
        binder.setBean(delivery);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class DeliveryFormEvent extends com.vaadin.flow.component.ComponentEvent<DeliveryForm> {
        private Delivery delivery;

        protected DeliveryFormEvent(DeliveryForm source, Delivery delivery) {
            super(source, false);
            this.delivery = delivery;
        }

        public Delivery getDelivery() {
            return delivery;
        }
    }

    public static class SaveEvent extends DeliveryFormEvent {
        SaveEvent(DeliveryForm source, Delivery delivery) {
            super(source, delivery);
        }
    }

    public static class CancelEvent extends DeliveryFormEvent {
        CancelEvent(DeliveryForm source) {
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
