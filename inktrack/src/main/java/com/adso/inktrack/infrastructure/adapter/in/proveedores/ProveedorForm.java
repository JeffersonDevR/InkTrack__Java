package com.adso.inktrack.infrastructure.adapter.in.proveedores;

import com.adso.inktrack.domain.model.Proveedor;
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

    private TextField nombre = new TextField("Nombre");
    private TextField empresa = new TextField("Empresa");
    private EmailField email = new EmailField("Email");
    private TextField telefono = new TextField("Teléfono");
    private TextArea direccion = new TextArea("Dirección");
    private Checkbox activo = new Checkbox("Activo");

    private Button save = new Button("Guardar");
    private Button cancel = new Button("Cancelar");

    private Binder<Proveedor> binder = new BeanValidationBinder<>(Proveedor.class);

    public ProveedorForm() {
        addClassName("proveedor-form");

        // Configure fields
        nombre.setRequired(true);
        empresa.setRequired(true);
        email.setRequired(true);
        telefono.setRequired(true);
        activo.setValue(true);

        direccion.setMaxLength(500);
        direccion.setHeight("100px");

        // Bind fields
        binder.forField(nombre).asRequired("Nombre es requerido").bind(Proveedor::getNombre, Proveedor::setNombre);
        binder.forField(empresa).asRequired("Empresa es requerida").bind(Proveedor::getEmpresa,
                Proveedor::setEmpresa);
        binder.forField(email).asRequired("Email es requerido").bind(Proveedor::getEmail, Proveedor::setEmail);
        binder.forField(telefono).asRequired("Teléfono es requerido").bind(Proveedor::getTelefono,
                Proveedor::setTelefono);
        binder.bind(direccion, Proveedor::getDireccion, Proveedor::setDireccion);
        binder.bind(activo, Proveedor::getActivo, Proveedor::setActivo);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(nombre, empresa, email, telefono, direccion, activo, createButtonsLayout());
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setProveedor(Proveedor proveedor) {
        binder.setBean(proveedor);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class ProveedorFormEvent extends com.vaadin.flow.component.ComponentEvent<ProveedorForm> {
        private Proveedor proveedor;

        protected ProveedorFormEvent(ProveedorForm source, Proveedor proveedor) {
            super(source, false);
            this.proveedor = proveedor;
        }

        public Proveedor getProveedor() {
            return proveedor;
        }
    }

    public static class SaveEvent extends ProveedorFormEvent {
        SaveEvent(ProveedorForm source, Proveedor proveedor) {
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
