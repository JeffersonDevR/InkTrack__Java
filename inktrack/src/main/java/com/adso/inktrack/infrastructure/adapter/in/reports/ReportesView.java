package com.adso.inktrack.infrastructure.adapter.in.reports;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.adso.inktrack.domain.model.Expense;
import com.adso.inktrack.domain.model.Sale;
import com.adso.inktrack.application.service.ExpenseApplicationService;
import com.adso.inktrack.application.service.SaleApplicationService;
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

    private final SaleApplicationService saleService;
    private final ExpenseApplicationService expenseService;

    private DatePicker startDateField;
    private DatePicker endDateField;
    private Grid<Sale> salesGrid;
    private Grid<Expense> expensesGrid;
    private Div summaryCards;

    public ReportesView(SaleApplicationService saleService,
                        ExpenseApplicationService expenseService) {
        this.saleService = saleService;
        this.expenseService = expenseService;

        getContent().setWidthFull();
        getContent().setHeightFull();
        getContent().setPadding(true);
        getContent().setSpacing(true);

        H2 title = new H2("Sales and Expenses Reports");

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
        VerticalLayout salesSection = createSalesSection();

        // Expenses section
        VerticalLayout expensesSection = createExpensesSection();

        getContent().add(title, dateRangeLayout, summaryCards, salesSection, expensesSection);

        // Load initial data (last 30 days)
        loadReportData();
    }

    private HorizontalLayout createDateRangeSelector() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setAlignItems(Alignment.END);
        layout.setSpacing(true);

        startDateField = new DatePicker("Start Date");
        startDateField.setValue(LocalDate.now().minusDays(30));

        endDateField = new DatePicker("End Date");
        endDateField.setValue(LocalDate.now());

        Button generateButton = new Button("Generate Report");
        generateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generateButton.addClickListener(e -> loadReportData());

        layout.add(startDateField, endDateField, generateButton);
        return layout;
    }

    private VerticalLayout createSalesSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H3 title = new H3("Sales Details");

        salesGrid = new Grid<>(Sale.class, false);
        salesGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        salesGrid.setWidthFull();
        salesGrid.setHeight("300px");

        salesGrid.addColumn(v -> v.getProduct().getName()).setHeader("Product").setSortable(true);
        salesGrid.addColumn(Sale::getQuantity).setHeader("Quantity").setSortable(true);
        salesGrid.addColumn(v -> "$" + String.format("%,.2f", v.getUnitPrice())).setHeader("Unit Price")
                .setSortable(true);
        salesGrid.addColumn(v -> "$" + String.format("%,.2f", v.getTotal())).setHeader("Total").setSortable(true);
        salesGrid.addColumn(v -> v.getSaleDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Date").setSortable(true);

        layout.add(title, salesGrid);
        return layout;
    }

    private VerticalLayout createExpensesSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setPadding(false);

        H3 title = new H3("Expenses Details");

        expensesGrid = new Grid<>(Expense.class, false);
        expensesGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        expensesGrid.setWidthFull();
        expensesGrid.setHeight("300px");

        expensesGrid.addColumn(Expense::getConcept).setHeader("Concept").setSortable(true).setFlexGrow(2);
        expensesGrid.addColumn(g -> "$" + String.format("%,.2f", g.getAmount())).setHeader("Amount").setSortable(true);
        expensesGrid.addColumn(g -> g.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Date")
                .setSortable(true);
        expensesGrid.addColumn(g -> getCategoryLabel(g.getCategory())).setHeader("Category").setSortable(true);

        layout.add(title, expensesGrid);
        return layout;
    }

    private void loadReportData() {
        LocalDate start = startDateField.getValue();
        LocalDate end = endDateField.getValue();

        if (start == null || end == null) {
            return;
        }

        // Load sales
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(23, 59, 59);
        List<Sale> sales = saleService.getSalesByRange(startDateTime, endDateTime);
        salesGrid.setItems(sales);

        // Load expenses
        List<Expense> expenses = expenseService.getExpensesByRange(start, end);
        expensesGrid.setItems(expenses);

        // Calculate totals
        BigDecimal totalSales = sales.stream()
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netProfit = totalSales.subtract(totalExpenses);

        // Calculate expenses by category
        Map<Expense.ExpenseCategory, BigDecimal> expensesByCategory = new HashMap<>();
        for (Expense expense : expenses) {
            expensesByCategory.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
        }

        // Update summary cards
        updateSummaryCards(totalSales, totalExpenses, netProfit, expensesByCategory);
    }

    private void updateSummaryCards(BigDecimal totalSales, BigDecimal totalExpenses,
            BigDecimal netProfit, Map<Expense.ExpenseCategory, BigDecimal> expensesByCategory) {
        summaryCards.removeAll();

        summaryCards.add(
                createSummaryCard("Total Sales", formatCurrency(totalSales), "success"),
                createSummaryCard("Total Expenses", formatCurrency(totalExpenses), "error"),
                createSummaryCard("Net Profit",
                        formatCurrency(netProfit),
                        netProfit.compareTo(BigDecimal.ZERO) >= 0 ? "success" : "error"));

        // Add category breakdown
        for (Map.Entry<Expense.ExpenseCategory, BigDecimal> entry : expensesByCategory.entrySet()) {
            summaryCards.add(
                    createSummaryCard(
                            "Expenses " + getCategoryLabel(entry.getKey()),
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

    private String getCategoryLabel(Expense.ExpenseCategory category) {
        if (category == null) return "Unknown";
        switch (category) {
            case OPERATIONAL:
                return "Operational";
            case INVENTORY:
                return "Inventory";
            case SERVICES:
                return "Services";
            case OTHERS:
                return "Others";
            default:
                return category.name();
        }
    }
}
