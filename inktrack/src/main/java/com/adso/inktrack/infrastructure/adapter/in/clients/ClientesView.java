package com.adso.inktrack.infrastructure.adapter.in.clients;

import com.adso.inktrack.domain.model.Client;
import com.adso.inktrack.application.service.ClientApplicationService;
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
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Clientes")
@Route(value = "clientes", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 2, icon = LineAwesomeIconUrl.PENCIL_RULER_SOLID)
@Uses(Icon.class)

public class ClientesView extends Composite<VerticalLayout> {

    private final ClientApplicationService clientService;
    private Grid<Client> grid;
    private ClientForm form;

    public ClientesView(ClientApplicationService clientService) {
        this.clientService = clientService;

        Grid<Client> basicGrid = new Grid<>(Client.class, false);
        basicGrid.addColumn(Client::getFirstName).setHeader("First Name");
        basicGrid.addColumn(Client::getLastName).setHeader("Last Name");
        basicGrid.addColumn(Client::getEmail).setHeader("Email");
        basicGrid.addColumn(Client::getPhone).setHeader("Phone");
        basicGrid.addComponentColumn(client -> {
            com.vaadin.flow.component.icon.Icon icon;
            if (Boolean.TRUE.equals(client.getOnCredit())) {
                icon = com.vaadin.flow.component.icon.VaadinIcon.CHECK.create();
                icon.setColor("green");
            } else {
                icon = com.vaadin.flow.component.icon.VaadinIcon.CLOSE.create();
                icon.setColor("red");
            }
            return icon;
        }).setHeader("On Credit");
        basicGrid.addColumn(client -> "$" + String.format("%,.2f", client.getDebt())).setHeader("Debt");

        form = new ClientForm();

        Dialog dialog = new Dialog();
        dialog.add(form);
        
        basicGrid.setItems(clientService.getAll());
        
        Button addBtn = new Button("Add Client", e -> {
            form.setClient(new Client());
            form.setVisible(true);
            dialog.open();
        });

        // Save button
        form.getSaveButton().addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        form.getSaveButton().addClickListener(e -> {
            clientService.save(form.getClient());
            dialog.close();
            basicGrid.setItems(clientService.getAll());
        });

        // Cancel button
        form.getCancelButton().addClickListener(e -> {
            dialog.close();
        });

        // Delete button
        basicGrid.addComponentColumn(client -> {
            Button deleteButton = new Button("Delete", e -> {
                clientService.delete(client.getId());
                basicGrid.setItems(clientService.getAll());
            });
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
            return deleteButton;
        });

        // Edit button
        basicGrid.addComponentColumn(client -> {
            Button editButton = new Button("Edit", e -> {
                form.setClient(client);
                form.setVisible(true);
                dialog.open();
            });
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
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
