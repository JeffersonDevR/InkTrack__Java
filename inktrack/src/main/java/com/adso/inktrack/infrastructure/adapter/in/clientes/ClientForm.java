package com.adso.inktrack.infrastructure.adapter.in.clientes;

import com.adso.inktrack.domain.model.Client;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.data.binder.Binder;

public class ClientForm extends FormLayout {

    private TextField firstNameField = new TextField("Nombre");
    private TextField lastNameField = new TextField("Apellido");
    private EmailField emailField = new EmailField("Email");
    private TextField phoneField = new TextField("Telefono");
    private com.vaadin.flow.component.checkbox.Checkbox fiadoField = new com.vaadin.flow.component.checkbox.Checkbox(
            "Fiado");
    private com.vaadin.flow.component.textfield.BigDecimalField deudaField = new com.vaadin.flow.component.textfield.BigDecimalField(
            "Deuda");

    private Button saveButton = new Button("Guardar");
    private Button cancelButton = new Button("Cancelar");

    private Binder<Client> binder = new Binder<>(Client.class);
    private Client currentClient;

    public ClientForm() {
        setMaxWidth("500px");

        // Configure fields
        firstNameField.setRequired(true);
        lastNameField.setRequired(true);
        emailField.setRequired(true);
        phoneField.setPlaceholder("+57 12 345 6789");
        deudaField.setReadOnly(true);

        // Bind fields to Client entity
        binder.bind(firstNameField, Client::getNombre, Client::setNombre);
        binder.bind(lastNameField, Client::getApellido, Client::setApellido);
        binder.bind(emailField, Client::getEmail, Client::setEmail);
        binder.bind(phoneField, Client::getTelefono, Client::setTelefono);
        binder.bind(fiadoField, Client::getFiado, Client::setFiado);
        binder.bind(deudaField, Client::getDeuda, Client::setDeuda);

        // Button styling
        saveButton.getStyle().set("marginRight", "10px");

        // Add components to form
        add(
                firstNameField,
                lastNameField,
                emailField,
                phoneField,
                fiadoField,
                deudaField);

        // Add buttons at the bottom
        getElement().appendChild(
                new com.vaadin.flow.component.orderedlayout.HorizontalLayout(
                        saveButton,
                        cancelButton).getElement());

        setVisible(false); 
    }

    public void setClient(Client client) {
        this.currentClient = client;
        binder.setBean(client);
    }

    public Client getClient() {
        return currentClient;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getCancelButton() {
        return cancelButton;
    }
}