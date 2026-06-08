package com.adso.inktrack.infrastructure.adapter.in.suppliers;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.adso.inktrack.domain.model.Delivery;
import com.adso.inktrack.domain.model.Supplier;
import com.adso.inktrack.application.service.DeliveryApplicationService;
import com.adso.inktrack.application.service.SupplierApplicationService;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Proveedores")
@Route(value = "proveedores", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 3, icon = LineAwesomeIconUrl.TRUCK_SOLID)
public class ProveedoresView extends Composite<VerticalLayout> {

    private final SupplierApplicationService supplierService;
    private final DeliveryApplicationService deliveryService;

    private Grid<Supplier> suppliersGrid;
    private Grid<Delivery> deliveriesGrid;

    public ProveedoresView(SupplierApplicationService supplierService,
                        DeliveryApplicationService deliveryService) {
        this.supplierService = supplierService;
        this.deliveryService = deliveryService;

        getContent().setWidthFull();
        getContent().setHeightFull();
        getContent().setPadding(true);
        getContent().setSpacing(true);

        // Suppliers section
        VerticalLayout suppliersSection = createSuppliersSection();

        // Deliveries section
        VerticalLayout deliveriesSection = createDeliveriesSection();

        getContent().add(suppliersSection, deliveriesSection);
    }

    private VerticalLayout createSuppliersSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H2 title = new H2("Suppliers");

        Button addButton = new Button("New Supplier", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openSupplierDialog(new Supplier()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        suppliersGrid = new Grid<>(Supplier.class, false);
        suppliersGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        suppliersGrid.setWidthFull();
        suppliersGrid.setHeight("300px");

        suppliersGrid.addColumn(Supplier::getName).setHeader("Name").setSortable(true);
        suppliersGrid.addColumn(Supplier::getCompany).setHeader("Company").setSortable(true);
        suppliersGrid.addColumn(Supplier::getEmail).setHeader("Email").setSortable(true);
        suppliersGrid.addColumn(Supplier::getPhone).setHeader("Phone").setSortable(true);
        suppliersGrid.addColumn(p -> Boolean.TRUE.equals(p.getActive()) ? "Active" : "Inactive").setHeader("Status").setSortable(true);

        suppliersGrid.addComponentColumn(supplier -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openSupplierDialog(supplier));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteSupplier(supplier));

            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Actions");

        updateSuppliersGrid();

        layout.add(toolbar, suppliersGrid);
        return layout;
    }

    private VerticalLayout createDeliveriesSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H3 title = new H3("Scheduled Deliveries");

        Button addButton = new Button("New Delivery", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openDeliveryDialog(new Delivery()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        deliveriesGrid = new Grid<>(Delivery.class, false);
        deliveriesGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        deliveriesGrid.setWidthFull();
        deliveriesGrid.setHeight("300px");

        deliveriesGrid.addColumn(e -> e.getSupplier().getName()).setHeader("Supplier").setSortable(true);
        deliveriesGrid.addColumn(e -> e.getSupplier().getCompany()).setHeader("Company").setSortable(true);
        deliveriesGrid.addColumn(e -> e.getExpectedDate() != null ? e.getExpectedDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-")
                .setHeader("Expected Date").setSortable(true);
        deliveriesGrid.addColumn(e -> e.getReceivedDate() != null
                ? e.getReceivedDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "-")
                .setHeader("Received Date");
        deliveriesGrid.addColumn(e -> getStatusLabel(e.getStatus())).setHeader("Status").setSortable(true);
        deliveriesGrid.addColumn(Delivery::getDescription).setHeader("Description").setFlexGrow(2);

        deliveriesGrid.addComponentColumn(delivery -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openDeliveryDialog(delivery));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteDelivery(delivery));

            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Actions");

        updateDeliveriesGrid();

        layout.add(toolbar, deliveriesGrid);
        return layout;
    }

    private void openSupplierDialog(Supplier supplier) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(supplier.getId() == null ? "New Supplier" : "Edit Supplier");

        ProveedorForm form = new ProveedorForm();
        form.setProveedor(supplier);

        form.addSaveListener(e -> {
            supplierService.save(e.getProveedor());
            updateSuppliersGrid();
            dialog.close();
            Notification.show("Supplier saved successfully")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        form.addCancelListener(e -> dialog.close());

        dialog.add(form);
        dialog.open();
    }

    private void openDeliveryDialog(Delivery delivery) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(delivery.getId() == null ? "New Delivery" : "Edit Delivery");

        DeliveryForm form = new DeliveryForm(supplierService);
        form.setDelivery(delivery);

        form.addSaveListener(e -> {
            deliveryService.save(e.getDelivery());
            updateDeliveriesGrid();
            dialog.close();
            Notification.show("Delivery saved successfully")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        form.addCancelListener(e -> dialog.close());

        dialog.add(form);
        dialog.open();
    }

    private void deleteSupplier(Supplier supplier) {
        supplierService.delete(supplier.getId());
        updateSuppliersGrid();
        Notification.show("Supplier deleted").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void deleteDelivery(Delivery delivery) {
        deliveryService.delete(delivery.getId());
        updateDeliveriesGrid();
        Notification.show("Delivery deleted").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void updateSuppliersGrid() {
        suppliersGrid.setItems(supplierService.getAll());
    }

    private void updateDeliveriesGrid() {
        deliveriesGrid.setItems(deliveryService.getAll());
    }

    private String getStatusLabel(Delivery.DeliveryStatus status) {
        if (status == null) return "Unknown";
        switch (status) {
            case PENDING:
                return "Pending";
            case RECEIVED:
                return "Received";
            case CANCELLED:
                return "Cancelled";
            default:
                return status.name();
        }
    }
}
