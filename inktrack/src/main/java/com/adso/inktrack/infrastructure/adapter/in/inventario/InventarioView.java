package com.adso.inktrack.infrastructure.adapter.in.inventario;

import com.adso.inktrack.domain.model.Producto;
import com.adso.inktrack.application.service.ProductoService;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Inventario")
@Route(value = "Inventario", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 5, icon = LineAwesomeIconUrl.PENCIL_RULER_SOLID)

public class InventarioView extends Composite<VerticalLayout> {

    private final ProductoService productoService;
    private Grid<Producto> grid;
    private ProductoForm form;

    public InventarioView(ProductoService productoService) {
        this.productoService = productoService;
        getContent().setHeightFull();
        getContent().setWidthFull();

        // Initialize the form
        form = new ProductoForm();

        grid = new Grid<>(Producto.class);
        grid.setSizeFull();
        grid.setColumns("nombre", "descripcion", "precio", "stock");
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        grid.asSingleSelect().addValueChangeListener(event -> form.setProducto(event.getValue()));
        grid.setItems(productoService.findAll());

        Dialog dialog = new Dialog();
        dialog.add(form);

        Button addBtn = new Button("Agregar Producto", e -> {
            form.setProducto(new Producto());
            form.setVisible(true);
            dialog.open();
        });

        // Save button
        form.getSaveButton().addClickListener(e -> {
            productoService.save(form.getProducto());
            dialog.close();
            grid.setItems(productoService.findAll());
        });

        // Cancel button
        form.getCancelButton().addClickListener(e -> {
            dialog.close();
        });

        getContent().add(addBtn, grid);

    }
}
