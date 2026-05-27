package com.adso.inktrack.infrastructure.adapter.in.dashboard;
import com.adso.inktrack.domain.model.Proveedor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import com.adso.inktrack.domain.model.Entrega;
import com.adso.inktrack.domain.model.Venta;
import com.adso.inktrack.application.service.EntregaService;
import com.adso.inktrack.application.service.GastoService;
import com.adso.inktrack.application.service.VentaService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility.BoxSizing;
import com.vaadin.flow.theme.lumo.LumoUtility.FontSize;
import com.vaadin.flow.theme.lumo.LumoUtility.FontWeight;
import com.vaadin.flow.theme.lumo.LumoUtility.Margin;
import com.vaadin.flow.theme.lumo.LumoUtility.Padding;
import com.vaadin.flow.theme.lumo.LumoUtility.TextColor;

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Dashboard")
@Route(value = "/", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 0, icon = LineAwesomeIconUrl.PENCIL_RULER_SOLID)
public class DashboardView extends Composite<VerticalLayout> {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private GastoService gastoService;

    @Autowired
    private EntregaService entregaService;

    @Autowired
    private com.adso.inktrack.application.service.ClientService clientService;

    public DashboardView(@Autowired VentaService ventaService,
            @Autowired GastoService gastoService,
            @Autowired EntregaService entregaService,
            @Autowired com.adso.inktrack.application.service.ClientService clientService) {
        this.ventaService = ventaService;
        this.gastoService = gastoService;
        this.entregaService = entregaService;
        this.clientService = clientService;

        addClassName("dashboard-view");

        // Create responsive grid layout
        Div dashboardGrid = new Div();
        dashboardGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fit, minmax(250px, 1fr))")
                .set("gap", "1rem")
                .set("width", "100%");

        // Add metric cards with real data
        BigDecimal gananciaHoy = ventaService.getTotalVentasHoy();
        BigDecimal gastosHoy = gastoService.getTotalGastosHoy();
        BigDecimal gananciaTotal = gananciaHoy.subtract(gastosHoy);
        int ventasHoy = ventaService.getVentasHoy().size();

        dashboardGrid.add(
                createMetricCard("Ganancias de Hoy", formatCurrency(gananciaHoy), VaadinIcon.DOLLAR, "success"),
                createMetricCard("Gastos de Hoy", formatCurrency(gastosHoy), VaadinIcon.MONEY_WITHDRAW, "error"),
                createMetricCard("Balance", formatCurrency(gananciaTotal),
                        gananciaTotal.compareTo(BigDecimal.ZERO) >= 0 ? VaadinIcon.TRENDING_UP
                                : VaadinIcon.TRENDING_DOWN,
                        gananciaTotal.compareTo(BigDecimal.ZERO) >= 0 ? "success" : "error"),
                createMetricCard("Ventas Hoy", String.valueOf(ventasHoy), VaadinIcon.CART, "contrast"),
                createMetricCard("Por Cobrar", formatCurrency(clientService.getTotalDeuda()), VaadinIcon.INVOICE,
                        "warning"));

        // Create sales chart section
        Div chartSection = new Div(createSalesChart());
        chartSection.getStyle().set("grid-column", "1 / -1");

        // Create upcoming deliveries section
        Div deliveriesSection = new Div(createUpcomingDeliveries());
        deliveriesSection.getStyle().set("grid-column", "1 / -1");

        getContent().add(dashboardGrid, chartSection, deliveriesSection);
        getContent().setPadding(true);
        getContent().setSpacing(true);
    }

    private Component createMetricCard(String title, String value, VaadinIcon icon, String theme) {
        H3 h3 = new H3(title);
        h3.addClassNames(FontWeight.NORMAL, Margin.NONE, TextColor.SECONDARY, FontSize.SMALL);

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(FontWeight.SEMIBOLD, FontSize.XXXLARGE);

        Icon i = icon.create();
        i.addClassNames(BoxSizing.BORDER);
        i.getStyle()
                .set("color", "var(--lumo-" + theme + "-color)")
                .set("font-size", "2rem");

        HorizontalLayout header = new HorizontalLayout(h3, i);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        VerticalLayout layout = new VerticalLayout(header, valueSpan);
        layout.addClassName(Padding.LARGE);
        layout.setPadding(true);
        layout.setSpacing(false);
        layout.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");
        return layout;
    }

    private Component createSalesChart() {
        H2 h2 = new H2("Ventas de los Últimos 30 Días");
        h2.addClassNames(FontSize.XLARGE, Margin.NONE);

        // Get sales data for the last 30 days
        List<Venta> ventas = ventaService.getVentasUltimos30Dias();

        // Group sales by date
        Map<LocalDate, BigDecimal> ventasPorDia = new HashMap<>();
        for (Venta venta : ventas) {
            LocalDate fecha = venta.getFechaVenta().toLocalDate();
            ventasPorDia.merge(fecha, venta.getTotal(), BigDecimal::add);
        }

        // Create a simple HTML canvas-based chart
        Div chartContainer = new Div();
        chartContainer.setWidthFull();
        chartContainer.getStyle()
                .set("height", "300px")
                .set("position", "relative");

        // Create simple bar chart using divs
        if (ventasPorDia.isEmpty()) {
            Span emptyMessage = new Span("No hay datos de ventas en los últimos 30 días");
            emptyMessage.addClassNames(TextColor.SECONDARY);
            chartContainer.add(emptyMessage);
        } else {
            // Find max value for scaling
            BigDecimal maxVenta = ventasPorDia.values().stream()
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ONE);

            // Create bars container
            HorizontalLayout barsContainer = new HorizontalLayout();
            barsContainer.setWidthFull();
            barsContainer.setHeight("250px");
            barsContainer.setAlignItems(FlexComponent.Alignment.END);
            barsContainer.setSpacing(true);

            // Get last 30 days
            List<LocalDate> last30Days = new ArrayList<>();
            for (int i = 29; i >= 0; i--) {
                last30Days.add(LocalDate.now().minusDays(i));
            }

            // Create bars for each day
            for (LocalDate date : last30Days) {
                BigDecimal value = ventasPorDia.getOrDefault(date, BigDecimal.ZERO);
                double heightPercent = maxVenta.compareTo(BigDecimal.ZERO) > 0
                        ? value.divide(maxVenta, 4, BigDecimal.ROUND_HALF_UP).doubleValue() * 100
                        : 0;

                Div bar = new Div();
                bar.getStyle()
                        .set("background", "var(--lumo-primary-color)")
                        .set("width", "100%")
                        .set("height", heightPercent + "%")
                        .set("min-height", value.compareTo(BigDecimal.ZERO) > 0 ? "5px" : "0px")
                        .set("border-radius", "4px 4px 0 0")
                        .set("transition", "height 0.3s ease");

                bar.setTitle(date.format(DateTimeFormatter.ofPattern("dd/MM")) + ": " + formatCurrency(value));

                barsContainer.add(bar);
            }

            chartContainer.add(barsContainer);
        }

        VerticalLayout chartLayout = new VerticalLayout(h2, chartContainer);
        chartLayout.addClassName(Padding.LARGE);
        chartLayout.setPadding(true);
        chartLayout.setSpacing(true);
        chartLayout.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");
        return chartLayout;
    }

    private Component createUpcomingDeliveries() {
        H2 h2 = new H2("Próximas Entregas (7 días)");
        h2.addClassNames(FontSize.XLARGE, Margin.NONE);

        List<Entrega> entregas = entregaService.getProximasEntregas();

        Grid<Entrega> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
        grid.setAllRowsVisible(true);

        grid.addColumn(e -> e.getProveedor().getNombre()).setHeader("Proveedor").setFlexGrow(1);
        grid.addColumn(e -> e.getProveedor().getEmpresa()).setHeader("Empresa").setFlexGrow(1);
        grid.addColumn(e -> e.getFechaEsperada().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .setHeader("Fecha Esperada");
        grid.addColumn(Entrega::getDescripcion).setHeader("Descripción").setFlexGrow(2);

        if (entregas.isEmpty()) {
            Span emptyMessage = new Span("No hay entregas programadas para los próximos 7 días");
            emptyMessage.addClassNames(TextColor.SECONDARY);
            VerticalLayout emptyLayout = new VerticalLayout(h2, emptyMessage);
            emptyLayout.addClassName(Padding.LARGE);
            emptyLayout.setPadding(true);
            emptyLayout.setSpacing(true);
            emptyLayout.getStyle()
                    .set("border", "1px solid var(--lumo-contrast-10pct)")
                    .set("border-radius", "var(--lumo-border-radius-m)")
                    .set("background", "var(--lumo-base-color)");
            return emptyLayout;
        }

        grid.setItems(entregas);

        VerticalLayout deliveriesLayout = new VerticalLayout(h2, grid);
        deliveriesLayout.addClassName(Padding.LARGE);
        deliveriesLayout.setPadding(true);
        deliveriesLayout.setSpacing(true);
        deliveriesLayout.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");
        return deliveriesLayout;
    }

    private String formatCurrency(BigDecimal amount) {
        return "$" + String.format("%,.2f", amount);
    }
}
