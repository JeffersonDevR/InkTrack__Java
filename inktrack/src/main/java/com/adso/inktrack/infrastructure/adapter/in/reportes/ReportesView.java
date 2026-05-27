package com.adso.inktrack.infrastructure.adapter.in.reportes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.adso.inktrack.domain.model.Gasto;
import com.adso.inktrack.domain.model.Venta;
import com.adso.inktrack.application.service.GastoService;
import com.adso.inktrack.application.service.VentaService;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.FontSize;
import com.vaadin.flow.theme.lumo.LumoUtility.FontWeight;
import com.vaadin.flow.theme.lumo.LumoUtility.Margin;
import com.vaadin.flow.theme.lumo.LumoUtility.Padding;
import com.vaadin.flow.theme.lumo.LumoUtility.TextColor;

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Reportes")
@Route(value = "reportes", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 4, icon = LineAwesomeIconUrl.CHART_BAR_SOLID)
public class ReportesView extends Composite<VerticalLayout> {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private GastoService gastoService;

    private DatePicker fechaInicio;
    private DatePicker fechaFin;
    private Grid<Venta> ventasGrid;
    private Grid<Gasto> gastosGrid;
    private Div summaryCards;

    public ReportesView(@Autowired VentaService ventaService,
            @Autowired GastoService gastoService) {
        this.ventaService = ventaService;
        this.gastoService = gastoService;

        getContent().setWidthFull();
        getContent().setHeightFull();
        getContent().setPadding(true);
        getContent().setSpacing(true);

        H2 title = new H2("Reportes de Ventas y Gastos");

        // Date range selector
        HorizontalLayout dateRangeLayout = createDateRangeSelector();

        // Summary cards
        summaryCards = new Div();
        summaryCards.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fit, minmax(200px, 1fr))")
                .set("gap", "1rem")
                .set("width", "100%");

        // Sales section
        VerticalLayout ventasSection = createVentasSection();

        // Expenses section
        VerticalLayout gastosSection = createGastosSection();

        getContent().add(title, dateRangeLayout, summaryCards, ventasSection, gastosSection);

        // Load initial data (last 30 days)
        loadReportData();
    }

    private HorizontalLayout createDateRangeSelector() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.END);
        layout.setSpacing(true);

        fechaInicio = new DatePicker("Fecha Inicio");
        fechaInicio.setValue(LocalDate.now().minusDays(30));

        fechaFin = new DatePicker("Fecha Fin");
        fechaFin.setValue(LocalDate.now());

        Button generateButton = new Button("Generar Reporte");
        generateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generateButton.addClickListener(e -> loadReportData());

        layout.add(fechaInicio, fechaFin, generateButton);
        return layout;
    }

    private VerticalLayout createVentasSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H3 title = new H3("Detalle de Ventas");

        ventasGrid = new Grid<>(Venta.class, false);
        ventasGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        ventasGrid.setWidthFull();
        ventasGrid.setHeight("300px");

        ventasGrid.addColumn(v -> v.getProducto().getNombre()).setHeader("Producto").setSortable(true);
        ventasGrid.addColumn(Venta::getCantidad).setHeader("Cantidad").setSortable(true);
        ventasGrid.addColumn(v -> "$" + String.format("%,.2f", v.getPrecioUnitario())).setHeader("Precio Unit.")
                .setSortable(true);
        ventasGrid.addColumn(v -> "$" + String.format("%,.2f", v.getTotal())).setHeader("Total").setSortable(true);
        ventasGrid.addColumn(v -> v.getFechaVenta().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Fecha").setSortable(true);

        layout.add(title, ventasGrid);
        return layout;
    }

    private VerticalLayout createGastosSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H3 title = new H3("Detalle de Gastos");

        gastosGrid = new Grid<>(Gasto.class, false);
        gastosGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        gastosGrid.setWidthFull();
        gastosGrid.setHeight("300px");

        gastosGrid.addColumn(Gasto::getConcepto).setHeader("Concepto").setSortable(true).setFlexGrow(2);
        gastosGrid.addColumn(g -> "$" + String.format("%,.2f", g.getMonto())).setHeader("Monto").setSortable(true);
        gastosGrid.addColumn(g -> g.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Fecha")
                .setSortable(true);
        gastosGrid.addColumn(g -> getCategoriaLabel(g.getCategoria())).setHeader("Categoría").setSortable(true);

        layout.add(title, gastosGrid);
        return layout;
    }

    private void loadReportData() {
        LocalDate inicio = fechaInicio.getValue();
        LocalDate fin = fechaFin.getValue();

        if (inicio == null || fin == null) {
            return;
        }

        // Load sales
        LocalDateTime inicioDateTime = inicio.atStartOfDay();
        LocalDateTime finDateTime = fin.atTime(23, 59, 59);
        List<Venta> ventas = ventaService.getVentasPorRango(inicioDateTime, finDateTime);
        ventasGrid.setItems(ventas);

        // Load expenses
        List<Gasto> gastos = gastoService.getGastosPorRango(inicio, fin);
        gastosGrid.setItems(gastos);

        // Calculate totals
        BigDecimal totalVentas = ventas.stream()
                .map(Venta::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGastos = gastos.stream()
                .map(Gasto::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal ganancia = totalVentas.subtract(totalGastos);

        // Calculate expenses by category
        Map<Gasto.CategoriaGasto, BigDecimal> gastosPorCategoria = new HashMap<>();
        for (Gasto gasto : gastos) {
            gastosPorCategoria.merge(gasto.getCategoria(), gasto.getMonto(), BigDecimal::add);
        }

        // Update summary cards
        updateSummaryCards(totalVentas, totalGastos, ganancia, gastosPorCategoria);
    }

    private void updateSummaryCards(BigDecimal totalVentas, BigDecimal totalGastos,
            BigDecimal ganancia, Map<Gasto.CategoriaGasto, BigDecimal> gastosPorCategoria) {
        summaryCards.removeAll();

        summaryCards.add(
                createSummaryCard("Total Ventas", formatCurrency(totalVentas), "success"),
                createSummaryCard("Total Gastos", formatCurrency(totalGastos), "error"),
                createSummaryCard("Ganancia Neta",
                        formatCurrency(ganancia),
                        ganancia.compareTo(BigDecimal.ZERO) >= 0 ? "success" : "error"));

        // Add category breakdown
        for (Map.Entry<Gasto.CategoriaGasto, BigDecimal> entry : gastosPorCategoria.entrySet()) {
            summaryCards.add(
                    createSummaryCard(
                            "Gastos " + getCategoriaLabel(entry.getKey()),
                            formatCurrency(entry.getValue()),
                            "contrast"));
        }
    }

    private Div createSummaryCard(String title, String value, String theme) {
        Div card = new Div();
        card.addClassNames(Padding.LARGE);
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");

        H3 h3 = new H3(title);
        h3.addClassNames(FontWeight.NORMAL, Margin.NONE, TextColor.SECONDARY, FontSize.SMALL);

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(FontWeight.SEMIBOLD, FontSize.XXLARGE);
        valueSpan.getStyle().set("color", "var(--lumo-" + theme + "-color)");

        card.add(h3, valueSpan);
        return card;
    }

    private String formatCurrency(BigDecimal amount) {
        return "$" + String.format("%,.2f", amount);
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
