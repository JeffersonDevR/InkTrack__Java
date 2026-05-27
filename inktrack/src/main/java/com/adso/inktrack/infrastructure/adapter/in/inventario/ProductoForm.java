package com.adso.inktrack.infrastructure.adapter.in.inventario;

import com.adso.inktrack.domain.model.Producto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.binder.Binder;
import java.math.BigDecimal;

public class ProductoForm extends FormLayout {

    private TextField nombreProductoField = new TextField("Nombre del producto");
    private TextField descripcionProductoField = new TextField("Descripcion del producto");
    private NumberField precioProductoField = new NumberField("Precio");
    private IntegerField stockProductoField = new IntegerField("Stock");

    private Button saveButton = new Button("Guardar");
    private Button cancelButton = new Button("Cancelar");

    private Binder<Producto> binder = new Binder<>(Producto.class);
    private Producto currentProducto;

    public ProductoForm() {
        setMaxWidth("500px");

        // Configure fields
        nombreProductoField.setRequired(true);
        descripcionProductoField.setRequired(true);
        precioProductoField.setRequired(true);
        stockProductoField.setPlaceholder("Stock");

        // Bind fields to Producto entity
        binder.bind(nombreProductoField, Producto::getNombre, Producto::setNombre);
        binder.bind(descripcionProductoField, Producto::getDescripcion, Producto::setDescripcion);

        // Bind precio with converter from Double to BigDecimal
        binder.forField(precioProductoField)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : null,
                        value -> value != null ? value.doubleValue() : null)
                .bind(Producto::getPrecio, Producto::setPrecio);

        binder.bind(stockProductoField, Producto::getStock, Producto::setStock);

        // Button styling
        saveButton.getStyle().set("marginRight", "10px");

        // Add components to form
        add(
                nombreProductoField,
                descripcionProductoField,
                precioProductoField,
                stockProductoField);

        // Add buttons at the bottom
        getElement().appendChild(
                new com.vaadin.flow.component.orderedlayout.HorizontalLayout(
                        saveButton,
                        cancelButton).getElement());

        setVisible(false); // Hidden by default
    }

    public void setProducto(Producto producto) {
        this.currentProducto = producto;
        binder.setBean(producto);
    }

    public Producto getProducto() {
        return currentProducto;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getCancelButton() {
        return cancelButton;
    }
}