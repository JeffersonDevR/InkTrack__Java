package com.adso.inktrack.infrastructure.adapter.in.clientes;

import com.adso.inktrack.domain.model.Client;
import com.adso.inktrack.infrastructure.adapter.out.ClientRepository;
import com.adso.inktrack.application.service.ClientService;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.Uses;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import org.springframework.beans.factory.annotation.Autowired;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Clientes")
@Route(value = "clientes", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 2, icon = LineAwesomeIconUrl.PENCIL_RULER_SOLID)
@Uses(Icon.class)

public class ClientesView extends Composite<VerticalLayout> {

    private ClientService clientService;
    private ClientRepository clientRepository;
    private Grid<Client> grid;
    private ClientForm form;

    public ClientesView(ClientService clientService) {
        // Here we create the ui of the view
        this.clientService = clientService;

        // Create the button and grid

        Grid<Client> basicGrid = new Grid<>(Client.class, false);
        basicGrid.addColumn(Client::getNombre).setHeader("Nombre");
        basicGrid.addColumn(Client::getApellido).setHeader("Apellido");
        basicGrid.addColumn(Client::getEmail).setHeader("Email");
        basicGrid.addColumn(Client::getTelefono).setHeader("Teléfono");
        basicGrid.addComponentColumn(client -> {
            com.vaadin.flow.component.icon.Icon icon;
            if (Boolean.TRUE.equals(client.getFiado())) {
                icon = com.vaadin.flow.component.icon.VaadinIcon.CHECK.create();
                icon.setColor("green");
            } else {
                icon = com.vaadin.flow.component.icon.VaadinIcon.CLOSE.create();
                icon.setColor("red");
            }
            return icon;
        }).setHeader("Fiado");
        basicGrid.addColumn(client -> "$" + String.format("%,.2f", client.getDeuda())).setHeader("Deuda");

        ClientForm form = new ClientForm();

        Dialog dialog = new Dialog();
        dialog.add(form);
        // grid.setItems(productoService.findAll());
        basicGrid.setItems(clientService.findAll()); // ftech all the clients from the db
        Button addBtn = new Button("Agregar Cliente", e -> {
            form.setClient(new Client());
            form.setVisible(true);
            dialog.open();
        });

        // Save button
        form.getSaveButton().addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        form.getSaveButton().addClickListener(e -> {
            clientService.save(form.getClient());
            dialog.close();
            basicGrid.setItems(clientService.findAll());
        });

        // Cancel button
        form.getCancelButton().addClickListener(e -> {
            dialog.close();
        });

        // Delete button
        basicGrid.addComponentColumn(client -> {
            Button deleteButton = new Button("Borrar", e -> {
                clientService.delete(client.getId());
                basicGrid.setItems(clientService.findAll());
            });
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR); // Add a theme variant for delete button
            return deleteButton;
        });

        // Edit button (assuming you want to add an edit functionality)
        basicGrid.addComponentColumn(client -> {
            Button editButton = new Button("Editar", e -> {
                form.setClient(client); // Populate the form with the selected client's data
                form.setVisible(true);
                dialog.open();
            });
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY); // Add a theme variant for edit button
            return editButton;
        });

        getContent().setWidth("100%");
        getContent().getStyle().set("flex-grow", "1");

        addBtn.setWidth("min-content");
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        getContent().setAlignSelf(FlexComponent.Alignment.CENTER, basicGrid);
        basicGrid.setWidth("100%");
        basicGrid.getStyle().set("flex-grow", "0");

        getContent().add(addBtn, basicGrid);

    }

}
