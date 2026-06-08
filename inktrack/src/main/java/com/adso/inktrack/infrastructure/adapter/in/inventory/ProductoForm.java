package com.adso.inktrack.infrastructure.adapter.in.inventory;

import com.adso.inktrack.domain.model.Product;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.binder.Binder;
import java.math.BigDecimal;

public class ProductoForm extends FormLayout {

    private TextField nameField = new TextField("Product Name");
    private TextField descriptionField = new TextField("Description");
    private NumberField priceField = new NumberField("Price");
    private IntegerField stockField = new IntegerField("Stock");

    private Button saveButton = new Button("Save");
    private Button cancelButton = new Button("Cancel");

    private Binder<Product> binder = new Binder<>(Product.class);
    private Product currentProduct;

    public ProductoForm() {
        setMaxWidth("500px");

        // Configure fields
        nameField.setRequired(true);
        descriptionField.setRequired(true);
        priceField.setRequired(true);
        stockField.setPlaceholder("Stock");

        // Bind fields to Product entity
        binder.bind(nameField, Product::getName, Product::setName);
        binder.bind(descriptionField, Product::getDescription, Product::setDescription);

        // Bind price with converter from Double to BigDecimal
        binder.forField(priceField)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : null,
                        value -> value != null ? value.doubleValue() : null)
                .bind(Product::getPrice, Product::setPrice);

        binder.bind(stockField, Product::getStock, Product::setStock);

        // Button styling
        saveButton.getStyle().set("marginRight", "10px");

        // Add components to form
        add(
                nameField,
                descriptionField,
                priceField,
                stockField);

        // Add buttons at the bottom
        getElement().appendChild(
                new com.vaadin.flow.component.orderedlayout.HorizontalLayout(
                        saveButton,
                        cancelButton).getElement());

        setVisible(false); // Hidden by default
    }

    public void setProducto(Product product) {
        this.currentProduct = product;
        binder.setBean(product);
    }

    public Product getProducto() {
        return currentProduct;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getCancelButton() {
        return cancelButton;
    }
}
