package com.adso.inktrack.infrastructure.adapter.in.proveedores;

import com.adso.inktrack.domain.model.Entrega;
import com.adso.inktrack.domain.model.Proveedor;
import com.adso.inktrack.application.service.ProveedorService;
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

public class EntregaForm extends FormLayout {

    private ComboBox<Proveedor> proveedor = new ComboBox<>("Proveedor");
    private DatePicker fechaEsperada = new DatePicker("Fecha Esperada");
    private DatePicker fechaRecibida = new DatePicker("Fecha Recibida");
    private TextArea descripcion = new TextArea("Descripción");
    private ComboBox<Entrega.EstadoEntrega> estado = new ComboBox<>("Estado");

    private Button save = new Button("Guardar");
    private Button cancel = new Button("Cancelar");

    private Binder<Entrega> binder = new BeanValidationBinder<>(Entrega.class);

    private ProveedorService proveedorService;

    public EntregaForm(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;

        addClassName("entrega-form");

        // Configure fields
        proveedor.setItems(proveedorService.getProveedoresActivos());
        proveedor.setItemLabelGenerator(p -> p.getNombre() + " - " + p.getEmpresa());
        proveedor.setRequired(true);

        fechaEsperada.setValue(LocalDate.now());
        fechaEsperada.setRequired(true);

        descripcion.setMaxLength(500);
        descripcion.setHeight("100px");

        estado.setItems(Entrega.EstadoEntrega.values());
        estado.setItemLabelGenerator(e -> {
            switch (e) {
                case PENDIENTE:
                    return "Pendiente";
                case RECIBIDA:
                    return "Recibida";
                case CANCELADA:
                    return "Cancelada";
                default:
                    return e.name();
            }
        });
        estado.setValue(Entrega.EstadoEntrega.PENDIENTE);
        estado.setRequired(true);

        // Bind fields
        binder.forField(proveedor).asRequired("Proveedor es requerido").bind(Entrega::getProveedor,
                Entrega::setProveedor);
        binder.forField(fechaEsperada).asRequired("Fecha esperada es requerida").bind(Entrega::getFechaEsperada,
                Entrega::setFechaEsperada);
        binder.bind(fechaRecibida, Entrega::getFechaRecibida, Entrega::setFechaRecibida);
        binder.bind(descripcion, Entrega::getDescripcion, Entrega::setDescripcion);
        binder.forField(estado).asRequired("Estado es requerido").bind(Entrega::getEstado, Entrega::setEstado);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(proveedor, fechaEsperada, fechaRecibida, descripcion, estado, createButtonsLayout());
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setEntrega(Entrega entrega) {
        binder.setBean(entrega);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class EntregaFormEvent extends com.vaadin.flow.component.ComponentEvent<EntregaForm> {
        private Entrega entrega;

        protected EntregaFormEvent(EntregaForm source, Entrega entrega) {
            super(source, false);
            this.entrega = entrega;
        }

        public Entrega getEntrega() {
            return entrega;
        }
    }

    public static class SaveEvent extends EntregaFormEvent {
        SaveEvent(EntregaForm source, Entrega entrega) {
            super(source, entrega);
        }
    }

    public static class CancelEvent extends EntregaFormEvent {
        CancelEvent(EntregaForm source) {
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
