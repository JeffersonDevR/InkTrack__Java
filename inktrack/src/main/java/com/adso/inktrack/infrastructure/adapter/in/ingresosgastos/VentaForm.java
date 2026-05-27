package com.adso.inktrack.infrastructure.adapter.in.ingresosgastos;
import com.adso.inktrack.domain.model.MetodoPago;

import java.math.BigDecimal;

import com.adso.inktrack.domain.model.Client;
import com.adso.inktrack.domain.model.Producto;
import com.adso.inktrack.domain.model.Venta;
import com.adso.inktrack.application.service.ClientService;
import com.adso.inktrack.application.service.ProductoService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.shared.Registration;

import java.time.LocalDate;
import java.time.LocalTime;

public class VentaForm extends FormLayout {

    private ComboBox<Producto> producto = new ComboBox<>("Producto");
    private IntegerField cantidad = new IntegerField("Cantidad");
    private NumberField precioUnitario = new NumberField("Precio Unitario");
    private NumberField total = new NumberField("Total");
    private DatePicker fechaVenta = new DatePicker("Fecha de Venta");
    private ComboBox<Client> cliente = new ComboBox<>("Cliente (Opcional)");
    private ComboBox<com.adso.inktrack.domain.model.MetodoPago> metodoPago = new ComboBox<>("Método de Pago");

    private Button save = new Button("Guardar");
    private Button cancel = new Button("Cancelar");

    private Binder<Venta> binder = new BeanValidationBinder<>(Venta.class);

    private ProductoService productoService;
    private ClientService clientService;

    public VentaForm(ProductoService productoService, ClientService clientService) {
        this.productoService = productoService;
        this.clientService = clientService;

        addClassName("venta-form");

        // Configure fields
        producto.setItems(productoService.list(org.springframework.data.domain.Pageable.unpaged()).getContent());
        producto.setItemLabelGenerator(Producto::getNombre);
        producto.setRequired(true);

        cliente.setItems(clientService.list(org.springframework.data.domain.Pageable.unpaged()).getContent());
        cliente.setItemLabelGenerator(c -> c.getNombre() + " " + c.getApellido());

        metodoPago.setItems(com.adso.inktrack.domain.model.MetodoPago.values());
        metodoPago.setRequired(true);
        metodoPago.addValueChangeListener(e -> {
            if (e.getValue() == com.adso.inktrack.domain.model.MetodoPago.FIADO) {
                cliente.setRequired(true);
                cliente.setLabel("Cliente (Requerido para Fiado)");
            } else {
                cliente.setRequired(false);
                cliente.setLabel("Cliente (Opcional)");
            }
        });

        cantidad.setMin(1);
        cantidad.setValue(1);
        cantidad.setRequired(true);

        precioUnitario.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        precioUnitario.setReadOnly(true);

        total.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        total.setReadOnly(true);

        fechaVenta.setValue(LocalDate.now());
        fechaVenta.setRequired(true);

        // Auto-calculate total when producto or cantidad changes
        producto.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                precioUnitario.setValue(e.getValue().getPrecio().doubleValue());
                calculateTotal();
            }
        });

        cantidad.addValueChangeListener(e -> calculateTotal());

        // Bind fields
        binder.forField(producto).asRequired("Producto es requerido").bind(Venta::getProducto, Venta::setProducto);
        binder.forField(cantidad).asRequired("Cantidad es requerida").bind(Venta::getCantidad, Venta::setCantidad);
        binder.forField(precioUnitario)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO,
                        value -> value != null ? value.doubleValue() : 0.0)
                .bind(Venta::getPrecioUnitario, Venta::setPrecioUnitario);
        binder.forField(total)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO,
                        value -> value != null ? value.doubleValue() : 0.0)
                .bind(Venta::getTotal, Venta::setTotal);
        binder.forField(fechaVenta)
                .withConverter(
                        date -> date != null ? date.atTime(LocalTime.now()) : null,
                        dateTime -> dateTime != null ? dateTime.toLocalDate() : null)
                .bind(Venta::getFechaVenta, Venta::setFechaVenta);
        binder.bind(cliente, Venta::getCliente, Venta::setCliente);
        binder.forField(metodoPago).asRequired("Método de pago es requerido").bind(Venta::getMetodoPago,
                Venta::setMetodoPago);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(producto, cantidad, precioUnitario, total, fechaVenta, cliente, metodoPago, createButtonsLayout());
    }

    private void calculateTotal() {
        if (cantidad.getValue() != null && precioUnitario.getValue() != null) {
            double totalValue = cantidad.getValue() * precioUnitario.getValue();
            total.setValue(totalValue);
        }
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setVenta(Venta venta) {
        binder.setBean(venta);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class VentaFormEvent extends com.vaadin.flow.component.ComponentEvent<VentaForm> {
        private Venta venta;

        protected VentaFormEvent(VentaForm source, Venta venta) {
            super(source, false);
            this.venta = venta;
        }

        public Venta getVenta() {
            return venta;
        }
    }

    public static class SaveEvent extends VentaFormEvent {
        SaveEvent(VentaForm source, Venta venta) {
            super(source, venta);
        }
    }

    public static class CancelEvent extends VentaFormEvent {
        CancelEvent(VentaForm source) {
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
