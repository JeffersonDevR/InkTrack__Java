package com.adso.inktrack.infrastructure.adapter.in.clients;

import com.adso.inktrack.domain.model.Client;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.data.binder.Binder;

public class ClientForm extends FormLayout {

    private TextField firstNameField = new TextField("First Name");
    private TextField lastNameField = new TextField("Last Name");
    private EmailField emailField = new EmailField("Email");
    private TextField phoneField = new TextField("Phone");
    private Checkbox onCreditField = new Checkbox("On Credit");
    private BigDecimalField debtField = new BigDecimalField("Debt");

    private Button saveButton = new Button("Save");
    private Button cancelButton = new Button("Cancel");

    private Binder<Client> binder = new Binder<>(Client.class);
    private Client currentClient;

    public ClientForm() {
        setMaxWidth("500px");

        // Configure fields
        firstNameField.setRequired(true);
        lastNameField.setRequired(true);
        emailField.setRequired(true);
        phoneField.setPlaceholder("+57 12 345 6789");
        debtField.setReadOnly(true);

        // Bind fields to Client entity
        binder.bind(firstNameField, Client::getFirstName, Client::setFirstName);
        binder.bind(lastNameField, Client::getLastName, Client::setLastName);
        binder.bind(emailField, Client::getEmail, Client::setEmail);
        binder.bind(phoneField, Client::getPhone, Client::setPhone);
        binder.bind(onCreditField, Client::getOnCredit, Client::setOnCredit);
        binder.bind(debtField, Client::getDebt, Client::setDebt);

        // Button styling
        saveButton.getStyle().set("marginRight", "10px");

        // Add components to form
        add(
                firstNameField,
                lastNameField,
                emailField,
                phoneField,
                onCreditField,
                debtField);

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
