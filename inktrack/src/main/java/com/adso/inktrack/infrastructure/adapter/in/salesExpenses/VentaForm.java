package com.adso.inktrack.infrastructure.adapter.in.salesExpenses;

import com.adso.inktrack.domain.model.PaymentMethod;
import java.math.BigDecimal;

import com.adso.inktrack.domain.model.Client;
import com.adso.inktrack.domain.model.Product;
import com.adso.inktrack.domain.model.Sale;
import com.adso.inktrack.application.service.ClientApplicationService;
import com.adso.inktrack.application.service.ProductApplicationService;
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

    private ComboBox<Product> productField = new ComboBox<>("Product");
    private IntegerField quantityField = new IntegerField("Quantity");
    private NumberField unitPriceField = new NumberField("Unit Price");
    private NumberField totalField = new NumberField("Total");
    private DatePicker saleDateField = new DatePicker("Sale Date");
    private ComboBox<Client> clientField = new ComboBox<>("Client (Optional)");
    private ComboBox<PaymentMethod> paymentMethodField = new ComboBox<>("Payment Method");

    private Button save = new Button("Save");
    private Button cancel = new Button("Cancel");

    private Binder<Sale> binder = new BeanValidationBinder<>(Sale.class);

    private ProductApplicationService productService;
    private ClientApplicationService clientService;

    public VentaForm(ProductApplicationService productService, ClientApplicationService clientService) {
        this.productService = productService;
        this.clientService = clientService;

        addClassName("venta-form");

        // Configure fields
        productField.setItems(productService.getAll());
        productField.setItemLabelGenerator(Product::getName);
        productField.setRequired(true);

        clientField.setItems(clientService.getAll());
        clientField.setItemLabelGenerator(c -> c.getFirstName() + " " + c.getLastName());

        paymentMethodField.setItems(PaymentMethod.values());
        paymentMethodField.setRequired(true);
        paymentMethodField.addValueChangeListener(e -> {
            if (e.getValue() == PaymentMethod.FIADO) {
                clientField.setRequired(true);
                clientField.setLabel("Client (Required for Credit)");
            } else {
                clientField.setRequired(false);
                clientField.setLabel("Client (Optional)");
            }
        });

        quantityField.setMin(1);
        quantityField.setValue(1);
        quantityField.setRequired(true);

        unitPriceField.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        unitPriceField.setReadOnly(true);

        totalField.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        totalField.setReadOnly(true);

        saleDateField.setValue(LocalDate.now());
        saleDateField.setRequired(true);

        // Auto-calculate total when product or quantity changes
        productField.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                unitPriceField.setValue(e.getValue().getPrice().doubleValue());
                calculateTotal();
            }
        });

        quantityField.addValueChangeListener(e -> calculateTotal());

        // Bind fields
        binder.forField(productField).asRequired("Product is required").bind(Sale::getProduct, Sale::setProduct);
        binder.forField(quantityField).asRequired("Quantity is required").bind(Sale::getQuantity, Sale::setQuantity);
        binder.forField(unitPriceField)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO,
                        value -> value != null ? value.doubleValue() : 0.0)
                .bind(Sale::getUnitPrice, Sale::setUnitPrice);
        binder.forField(totalField)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO,
                        value -> value != null ? value.doubleValue() : 0.0)
                .bind(Sale::getTotal, Sale::setTotal);
        binder.forField(saleDateField)
                .withConverter(
                        date -> date != null ? date.atTime(LocalTime.now()) : null,
                        dateTime -> dateTime != null ? dateTime.toLocalDate() : null)
                .bind(Sale::getSaleDate, Sale::setSaleDate);
        binder.bind(clientField, Sale::getClient, Sale::setClient);
        binder.forField(paymentMethodField).asRequired("Payment method is required").bind(Sale::getPaymentMethod,
                Sale::setPaymentMethod);

        // Configure buttons
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        cancel.addClickListener(event -> fireEvent(new CancelEvent(this)));

        // Layout
        add(productField, quantityField, unitPriceField, totalField, saleDateField, clientField, paymentMethodField, createButtonsLayout());
    }

    private void calculateTotal() {
        if (quantityField.getValue() != null && unitPriceField.getValue() != null) {
            double totalValue = quantityField.getValue() * unitPriceField.getValue();
            totalField.setValue(totalValue);
        }
    }

    private Component createButtonsLayout() {
        HorizontalLayout buttonsLayout = new HorizontalLayout(save, cancel);
        buttonsLayout.setWidthFull();
        buttonsLayout.setJustifyContentMode(JustifyContentMode.END);
        return buttonsLayout;
    }

    public void setVenta(Sale venta) {
        binder.setBean(venta);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // Events
    public static abstract class VentaFormEvent extends com.vaadin.flow.component.ComponentEvent<VentaForm> {
        private Sale venta;

        protected VentaFormEvent(VentaForm source, Sale venta) {
            super(source, false);
            this.venta = venta;
        }

        public Sale getVenta() {
            return venta;
        }
    }

    public static class SaveEvent extends VentaFormEvent {
        SaveEvent(VentaForm source, Sale venta) {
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
