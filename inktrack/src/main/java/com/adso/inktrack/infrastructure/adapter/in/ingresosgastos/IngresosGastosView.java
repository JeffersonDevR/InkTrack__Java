package com.adso.inktrack.infrastructure.adapter.in.ingresosgastos;
import com.adso.inktrack.domain.model.Producto;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;

import com.adso.inktrack.domain.model.Gasto;
import com.adso.inktrack.domain.model.Venta;
import com.adso.inktrack.application.service.ClientService;
import com.adso.inktrack.application.service.GastoService;
import com.adso.inktrack.application.service.ProductoService;
import com.adso.inktrack.application.service.VentaService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Ingresos/Gastos")
@Route(value = "ingresos-gastos", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 1, icon = LineAwesomeIconUrl.MONEY_BILL_SOLID)

public class IngresosGastosView extends Composite<VerticalLayout> {

    private VentaService ventaService;
    private GastoService gastoService;
    private ProductoService productoService;
    private ClientService clientService;

    private Grid<Venta> ventasGrid;
    private Grid<Gasto> gastosGrid;

    private VerticalLayout ventasLayout;
    private VerticalLayout gastosLayout;

    public IngresosGastosView(@Autowired VentaService ventaService,
            @Autowired GastoService gastoService,
            @Autowired ProductoService productoService,
            @Autowired ClientService clientService) {
        this.ventaService = ventaService;
        this.gastoService = gastoService;
        this.productoService = productoService;
        this.clientService = clientService;

        getContent().setWidthFull();
        getContent().setHeightFull();
        getContent().setPadding(true);
        getContent().setSpacing(true);

        // Create tabs
        Tab ventasTab = new Tab("Ventas");
        Tab gastosTab = new Tab("Gastos");
        Tabs tabs = new Tabs(ventasTab, gastosTab);

        // Create layouts for each tab
        ventasLayout = createVentasLayout();
        gastosLayout = createGastosLayout();
        gastosLayout.setVisible(false);

        // Tab selection listener
        tabs.addSelectedChangeListener(event -> {
            ventasLayout.setVisible(event.getSelectedTab() == ventasTab);
            gastosLayout.setVisible(event.getSelectedTab() == gastosTab);
        });

        getContent().add(tabs, ventasLayout, gastosLayout);
    }

    private VerticalLayout createVentasLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setHeightFull();
        layout.setPadding(false);

        H2 title = new H2("Ventas");

        Button addButton = new Button("Nueva Venta", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openVentaDialog(new Venta()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        ventasGrid = new Grid<>(Venta.class, false);
        ventasGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        ventasGrid.setWidthFull();
        ventasGrid.setHeight("100%");

        ventasGrid.addColumn(v -> v.getProducto().getNombre()).setHeader("Producto").setSortable(true);
        ventasGrid.addColumn(Venta::getCantidad).setHeader("Cantidad").setSortable(true);
        ventasGrid.addColumn(v -> "$" + String.format("%,.2f", v.getPrecioUnitario())).setHeader("Precio Unitario")
                .setSortable(true);
        ventasGrid.addColumn(v -> "$" + String.format("%,.2f", v.getTotal())).setHeader("Total").setSortable(true);
        ventasGrid.addColumn(v -> v.getFechaVenta().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Fecha").setSortable(true);
        ventasGrid.addColumn(
                v -> v.getCliente() != null ? v.getCliente().getNombre() + " " + v.getCliente().getApellido() : "-")
                .setHeader("Cliente");

        ventasGrid.addComponentColumn(venta -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openVentaDialog(venta));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteVenta(venta));

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Acciones");

        updateVentasGrid();

        layout.add(toolbar, ventasGrid);
        return layout;
    }

    private VerticalLayout createGastosLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setHeightFull();
        layout.setPadding(false);

        H2 title = new H2("Gastos");

        Button addButton = new Button("Nuevo Gasto", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openGastoDialog(new Gasto()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        gastosGrid = new Grid<>(Gasto.class, false);
        gastosGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        gastosGrid.setWidthFull();
        gastosGrid.setHeight("100%");

        gastosGrid.addColumn(Gasto::getConcepto).setHeader("Concepto").setSortable(true).setFlexGrow(2);
        gastosGrid.addColumn(g -> "$" + String.format("%,.2f", g.getMonto())).setHeader("Monto").setSortable(true);
        gastosGrid.addColumn(g -> g.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Fecha")
                .setSortable(true);
        gastosGrid.addColumn(g -> getCategoriaLabel(g.getCategoria())).setHeader("Categoría").setSortable(true);

        gastosGrid.addComponentColumn(gasto -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openGastoDialog(gasto));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteGasto(gasto));

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Acciones");

        updateGastosGrid();

        layout.add(toolbar, gastosGrid);
        return layout;
    }

    private void openVentaDialog(Venta venta) {
        try {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Nueva Venta");

            VentaForm form = new VentaForm(productoService, clientService);
            form.setVenta(venta);

            form.addSaveListener(e -> {
                try {
                    ventaService.update(e.getVenta());
                    updateVentasGrid();
                    dialog.close();
                    Notification.show("Venta guardada exitosamente")
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                } catch (Exception ex) {
                    Notification.show("Error al guardar venta: " + ex.getMessage())
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    ex.printStackTrace();
                }
            });

            form.addCancelListener(e -> dialog.close());

            dialog.add(form);
            dialog.open();
        } catch (Exception e) {
            Notification.show("Error al abrir diálogo de venta: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            e.printStackTrace();
        }
    }

    private void openGastoDialog(Gasto gasto) {
        try {
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Nuevo Gasto");

            GastoForm form = new GastoForm();
            form.setGasto(gasto);

            form.addSaveListener(e -> {
                try {
                    gastoService.update(e.getGasto());
                    updateGastosGrid();
                    dialog.close();
                    Notification.show("Gasto guardado exitosamente")
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                } catch (Exception ex) {
                    Notification.show("Error al guardar gasto: " + ex.getMessage())
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    ex.printStackTrace();
                }
            });

            form.addCancelListener(e -> dialog.close());

            dialog.add(form);
            dialog.open();
        } catch (Exception e) {
            Notification.show("Error al abrir diálogo de gasto: " + e.getMessage())
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            e.printStackTrace();
        }
    }

    private void deleteVenta(Venta venta) {
        ventaService.delete(venta.getId());
        updateVentasGrid();
        Notification.show("Venta eliminada").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void deleteGasto(Gasto gasto) {
        gastoService.delete(gasto.getId());
        updateGastosGrid();
        Notification.show("Gasto eliminado").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void updateVentasGrid() {
        ventasGrid.setItems(query -> ventaService.list(VaadinSpringDataHelpers.toSpringPageRequest(query)).stream());
    }

    private void updateGastosGrid() {
        gastosGrid.setItems(query -> gastoService.list(VaadinSpringDataHelpers.toSpringPageRequest(query)).stream());
    }

    private String getCategoriaLabel(Gasto.CategoriaGasto categoria) {
        switch (categoria) {
            case OPERACIONAL:
                return "Operacional";
            case INVENTARIO:
                return "Inventario";
            case SERVICIOS:
                return "Servicios";
            case OTROS:
                return "Otros";
            default:
                return categoria.name();
        }
    }
}
