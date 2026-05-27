package com.adso.inktrack.infrastructure.adapter.in.ingresosgastos;

import java.math.BigDecimal;

import com.adso.inktrack.domain.model.Gasto;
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

    private TextField concepto = new TextField("Concepto");
    private NumberField monto = new NumberField("Monto");
    private DatePicker fecha = new DatePicker("Fecha");
    private ComboBox<Gasto.CategoriaGasto> categoria = new ComboBox<>("Categoría");

    private Button save = new Button("Guardar");
    private Button cancel = new Button("Cancelar");

    private Binder<Gasto> binder = new BeanValidationBinder<>(Gasto.class);

    public GastoForm() {
        addClassName("gasto-form");

        // Configure fields
        concepto.setRequired(true);
        concepto.setPlaceholder("Descripción del gasto");

        monto.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        monto.setMin(0);
        monto.setRequired(true);

        fecha.setValue(LocalDate.now());
        fecha.setRequired(true);

        categoria.setItems(Gasto.CategoriaGasto.values());
        categoria.setItemLabelGenerator(cat -> {
            switch (cat) {
                case OPERACIONAL:
                    return "Operacional";
                case INVENTARIO:
                    return "Inventario";
                case SERVICIOS:
                    return "Servicios";
                case OTROS:
                    return "Otros";
                default:
                    return cat.name();
            }
        });
        categoria.setRequired(true);

        // Bind fields
        binder.forField(concepto).asRequired("Concepto es requerido").bind(Gasto::getConcepto, Gasto::setConcepto);
        binder.forField(monto)
                .asRequired("Monto es requerido")
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO,
                        value -> value != null ? value.doubleValue() : 0.0)
                .bind(Gasto::getMonto, Gasto::setMonto);
        binder.forField(fecha).asRequired("Fecha es requerida").bind(Gasto::getFecha, Gasto::setFecha);
        binder.forField(categoria).asRequired("Categoría es requerida").bind(Gasto::getCategoria,
                Gasto::setCategoria);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(concepto, monto, fecha, categoria, createButtonsLayout());
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setGasto(Gasto gasto) {
        binder.setBean(gasto);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class GastoFormEvent extends com.vaadin.flow.component.ComponentEvent<GastoForm> {
        private Gasto gasto;

        protected GastoFormEvent(GastoForm source, Gasto gasto) {
            super(source, false);
            this.gasto = gasto;
        }

        public Gasto getGasto() {
            return gasto;
        }
    }

    public static class SaveEvent extends GastoFormEvent {
        SaveEvent(GastoForm source, Gasto gasto) {
            super(source, gasto);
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
