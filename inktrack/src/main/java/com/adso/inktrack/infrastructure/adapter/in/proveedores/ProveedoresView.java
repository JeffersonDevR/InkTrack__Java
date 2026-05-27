package com.adso.inktrack.infrastructure.adapter.in.proveedores;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;

import com.adso.inktrack.domain.model.Entrega;
import com.adso.inktrack.domain.model.Proveedor;
import com.adso.inktrack.application.service.EntregaService;
import com.adso.inktrack.application.service.ProveedorService;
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
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Proveedores")
@Route(value = "proveedores", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 3, icon = LineAwesomeIconUrl.TRUCK_SOLID)
public class ProveedoresView extends Composite<VerticalLayout> {

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private EntregaService entregaService;

    private Grid<Proveedor> proveedoresGrid;
    private Grid<Entrega> entregasGrid;

    public ProveedoresView(@Autowired ProveedorService proveedorService,
            @Autowired EntregaService entregaService) {
        this.proveedorService = proveedorService;
        this.entregaService = entregaService;

        getContent().setWidthFull();
        getContent().setHeightFull();
        getContent().setPadding(true);
        getContent().setSpacing(true);

        // Proveedores section
        VerticalLayout proveedoresSection = createProveedoresSection();

        // Entregas section
        VerticalLayout entregasSection = createEntregasSection();

        getContent().add(proveedoresSection, entregasSection);
    }

    private VerticalLayout createProveedoresSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H2 title = new H2("Proveedores");

        Button addButton = new Button("Nuevo Proveedor", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openProveedorDialog(new Proveedor()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        proveedoresGrid = new Grid<>(Proveedor.class, false);
        proveedoresGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        proveedoresGrid.setWidthFull();
        proveedoresGrid.setHeight("300px");

        proveedoresGrid.addColumn(Proveedor::getNombre).setHeader("Nombre").setSortable(true);
        proveedoresGrid.addColumn(Proveedor::getEmpresa).setHeader("Empresa").setSortable(true);
        proveedoresGrid.addColumn(Proveedor::getEmail).setHeader("Email").setSortable(true);
        proveedoresGrid.addColumn(Proveedor::getTelefono).setHeader("Teléfono").setSortable(true);
        proveedoresGrid.addColumn(p -> p.getActivo() ? "Activo" : "Inactivo").setHeader("Estado").setSortable(true);

        proveedoresGrid.addComponentColumn(proveedor -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openProveedorDialog(proveedor));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteProveedor(proveedor));

            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Acciones");

        updateProveedoresGrid();

        layout.add(toolbar, proveedoresGrid);
        return layout;
    }

    private VerticalLayout createEntregasSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H3 title = new H3("Entregas Programadas");

        Button addButton = new Button("Nueva Entrega", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openEntregaDialog(new Entrega()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        entregasGrid = new Grid<>(Entrega.class, false);
        entregasGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        entregasGrid.setWidthFull();
        entregasGrid.setHeight("300px");

        entregasGrid.addColumn(e -> e.getProveedor().getNombre()).setHeader("Proveedor").setSortable(true);
        entregasGrid.addColumn(e -> e.getProveedor().getEmpresa()).setHeader("Empresa").setSortable(true);
        entregasGrid.addColumn(e -> e.getFechaEsperada().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .setHeader("Fecha Esperada").setSortable(true);
        entregasGrid.addColumn(e -> e.getFechaRecibida() != null
                ? e.getFechaRecibida().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "-")
                .setHeader("Fecha Recibida");
        entregasGrid.addColumn(e -> getEstadoLabel(e.getEstado())).setHeader("Estado").setSortable(true);
        entregasGrid.addColumn(Entrega::getDescripcion).setHeader("Descripción").setFlexGrow(2);

        entregasGrid.addComponentColumn(entrega -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openEntregaDialog(entrega));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteEntrega(entrega));

            actions.add(editButton, deleteButton);
            return actions;
        }).setHeader("Acciones");

        updateEntregasGrid();

        layout.add(toolbar, entregasGrid);
        return layout;
    }

    private void openProveedorDialog(Proveedor proveedor) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(proveedor.getId() == null ? "Nuevo Proveedor" : "Editar Proveedor");

        ProveedorForm form = new ProveedorForm();
        form.setProveedor(proveedor);

        form.addSaveListener(e -> {
            proveedorService.update(e.getProveedor());
            updateProveedoresGrid();
            dialog.close();
            Notification.show("Proveedor guardado exitosamente")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        form.addCancelListener(e -> dialog.close());

        dialog.add(form);
        dialog.open();
    }

    private void openEntregaDialog(Entrega entrega) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(entrega.getId() == null ? "Nueva Entrega" : "Editar Entrega");

        EntregaForm form = new EntregaForm(proveedorService);
        form.setEntrega(entrega);

        form.addSaveListener(e -> {
            entregaService.update(e.getEntrega());
            updateEntregasGrid();
            dialog.close();
            Notification.show("Entrega guardada exitosamente")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        form.addCancelListener(e -> dialog.close());

        dialog.add(form);
        dialog.open();
    }

    private void deleteProveedor(Proveedor proveedor) {
        proveedorService.delete(proveedor.getId());
        updateProveedoresGrid();
        Notification.show("Proveedor eliminado").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void deleteEntrega(Entrega entrega) {
        entregaService.delete(entrega.getId());
        updateEntregasGrid();
        Notification.show("Entrega eliminada").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void updateProveedoresGrid() {
        proveedoresGrid
                .setItems(query -> proveedorService.list(VaadinSpringDataHelpers.toSpringPageRequest(query)).stream());
    }

    private void updateEntregasGrid() {
        entregasGrid
                .setItems(query -> entregaService.list(VaadinSpringDataHelpers.toSpringPageRequest(query)).stream());
    }

    private String getEstadoLabel(Entrega.EstadoEntrega estado) {
        switch (estado) {
            case PENDIENTE:
                return "Pendiente";
            case RECIBIDA:
                return "Recibida";
            case CANCELADA:
                return "Cancelada";
            default:
                return estado.name();
        }
    }
}
