package com.adso.inktrack.infrastructure.adapter.in.suppliers;

import com.adso.inktrack.domain.model.Supplier;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.shared.Registration;

public class ProveedorForm extends FormLayout {

    private TextField nameField = new TextField("Name");
    private TextField companyField = new TextField("Company");
    private EmailField emailField = new EmailField("Email");
    private TextField phoneField = new TextField("Phone");
    private TextArea addressField = new TextArea("Address");
    private Checkbox activeField = new Checkbox("Active");

    private Button save = new Button("Save");
    private Button cancel = new Button("Cancel");

    private Binder<Supplier> binder = new BeanValidationBinder<>(Supplier.class);

    public ProveedorForm() {
        addClassName("proveedor-form");

        // Configure fields
        nameField.setRequired(true);
        companyField.setRequired(true);
        emailField.setRequired(true);
        phoneField.setRequired(true);
        activeField.setValue(true);

        addressField.setMaxLength(500);
        addressField.setHeight("100px");

        // Bind fields
        binder.forField(nameField).asRequired("Name is required").bind(Supplier::getName, Supplier::setName);
        binder.forField(companyField).asRequired("Company is required").bind(Supplier::getCompany,
                Supplier::setCompany);
        binder.forField(emailField).asRequired("Email is required").bind(Supplier::getEmail, Supplier::setEmail);
        binder.forField(phoneField).asRequired("Phone is required").bind(Supplier::getPhone,
                Supplier::setPhone);
        binder.bind(addressField, Supplier::getAddress, Supplier::setAddress);
        binder.bind(activeField, Supplier::getActive, Supplier::setActive);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(nameField, companyField, emailField, phoneField, addressField, activeField, createButtonsLayout());
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setProveedor(Supplier proveedor) {
        binder.setBean(proveedor);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class ProveedorFormEvent extends com.vaadin.flow.component.ComponentEvent<ProveedorForm> {
        private Supplier proveedor;

        protected ProveedorFormEvent(ProveedorForm source, Supplier proveedor) {
            super(source, false);
            this.proveedor = proveedor;
        }

        public Supplier getProveedor() {
            return proveedor;
        }
    }

    public static class SaveEvent extends ProveedorFormEvent {
        SaveEvent(ProveedorForm source, Supplier proveedor) {
            super(source, proveedor);
        }
    }

    public static class CancelEvent extends ProveedorFormEvent {
        CancelEvent(ProveedorForm source) {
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
