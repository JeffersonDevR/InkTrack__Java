package com.adso.inktrack.infrastructure.adapter.in.salesExpenses;

import com.adso.inktrack.domain.model.Product;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.adso.inktrack.domain.model.Expense;
import com.adso.inktrack.domain.model.Sale;
import com.adso.inktrack.application.service.ClientApplicationService;
import com.adso.inktrack.application.service.ExpenseApplicationService;
import com.adso.inktrack.application.service.ProductApplicationService;
import com.adso.inktrack.application.service.SaleApplicationService;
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

import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Ingresos/Gastos")
@Route(value = "ingresos-gastos", layout = com.adso.inktrack.infrastructure.adapter.in.MainLayout.class)
@Menu(order = 1, icon = LineAwesomeIconUrl.MONEY_BILL_SOLID)

public class IngresosGastosView extends Composite<VerticalLayout> {

    private final SaleApplicationService saleService;
    private final ExpenseApplicationService expenseService;
    private final ProductApplicationService productService;
    private final ClientApplicationService clientService;

    private Grid<Sale> salesGrid;
    private Grid<Expense> expensesGrid;

    private VerticalLayout salesLayout;
    private VerticalLayout expensesLayout;

    public IngresosGastosView(SaleApplicationService saleService,
                            ExpenseApplicationService expenseService,
                            ProductApplicationService productService,
                            ClientApplicationService clientService) {
        this.saleService = saleService;
        this.expenseService = expenseService;
        this.productService = productService;
        this.clientService = clientService;

        getContent().setWidthFull();
        getContent().setHeightFull();
        getContent().setPadding(true);
        getContent().setSpacing(true);

        // Create tabs
        Tab salesTab = new Tab("Sales");
        Tab expensesTab = new Tab("Expenses");
        Tabs tabs = new Tabs(salesTab, expensesTab);

        // Create layouts for each tab
        salesLayout = createSalesLayout();
        expensesLayout = createExpensesLayout();
        expensesLayout.setVisible(false);

        // Tab selection listener
        tabs.addSelectedChangeListener(event -> {
            salesLayout.setVisible(event.getSelectedTab() == salesTab);
            expensesLayout.setVisible(event.getSelectedTab() == expensesTab);
        });

        getContent().add(tabs, salesLayout, expensesLayout);
    }

    private VerticalLayout createSalesLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setHeightFull();
        layout.setPadding(false);

        H2 title = new H2("Sales");

        Button addButton = new Button("New Sale", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openSaleDialog(new Sale()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        salesGrid = new Grid<>(Sale.class, false);
        salesGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        salesGrid.setWidthFull();
        salesGrid.setHeight("100%");

        salesGrid.addColumn(v -> v.getProduct().getName()).setHeader("Product").setSortable(true);
        salesGrid.addColumn(Sale::getQuantity).setHeader("Quantity").setSortable(true);
        salesGrid.addColumn(v -> "$" + String.format("%,.2f", v.getUnitPrice())).setHeader("Unit Price")
                .setSortable(true);
        salesGrid.addColumn(v -> "$" + String.format("%,.2f", v.getTotal())).setHeader("Total").setSortable(true);
        salesGrid.addColumn(v -> v.getSaleDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Date").setSortable(true);
        salesGrid.addColumn(
                v -> v.getClient() != null ? v.getClient().getFirstName() + " " + v.getClient().getLastName() : "-")
                .setHeader("Client");

        salesGrid.addComponentColumn(sale -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openSaleDialog(sale));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteSale(sale));

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Actions");

        updateSalesGrid();

        layout.add(toolbar, salesGrid);
        return layout;
    }

    private VerticalLayout createExpensesLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setHeightFull();
        layout.setPadding(false);

        H2 title = new H2("Expenses");

        Button addButton = new Button("New Expense", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openExpenseDialog(new Expense()));

        HorizontalLayout toolbar = new HorizontalLayout(title, addButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(Alignment.CENTER);

        expensesGrid = new Grid<>(Expense.class, false);
        expensesGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        expensesGrid.setWidthFull();
        expensesGrid.setHeight("100%");

        expensesGrid.addColumn(Expense::getConcept).setHeader("Concept").setSortable(true).setFlexGrow(2);
        expensesGrid.addColumn(g -> "$" + String.format("%,.2f", g.getAmount())).setHeader("Amount").setSortable(true);
        expensesGrid.addColumn(g -> g.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Date")
                .setSortable(true);
        expensesGrid.addColumn(g -> getCategoryLabel(g.getCategory())).setHeader("Category").setSortable(true);

        expensesGrid.addComponentColumn(expense -> {
            Button editButton = new Button(VaadinIcon.EDIT.create());
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> openExpenseDialog(expense));

            Button deleteButton = new Button(VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deleteExpense(expense));

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Actions");

        updateExpensesGrid();

        layout.add(toolbar, expensesGrid);
        return layout;
    }

    private void openSaleDialog(Sale sale) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("New Sale");

        VentaForm form = new VentaForm(productService, clientService);
        form.setVenta(sale);

        form.addSaveListener(e -> {
            try {
                saleService.registerSale(e.getVenta());
                updateSalesGrid();
                dialog.close();
                Notification.show("Sale saved successfully")
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show("Error saving sale: " + ex.getMessage())
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        form.addCancelListener(e -> dialog.close());

        dialog.add(form);
        dialog.open();
    }

    private void openExpenseDialog(Expense expense) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("New Expense");

        GastoForm form = new GastoForm();
        form.setExpense(expense);

        form.addSaveListener(e -> {
            expenseService.save(e.getExpense());
            updateExpensesGrid();
            dialog.close();
            Notification.show("Expense saved successfully")
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });

        form.addCancelListener(e -> dialog.close());

        dialog.add(form);
        dialog.open();
    }

    private void deleteSale(Sale sale) {
        saleService.delete(sale.getId());
        updateSalesGrid();
        Notification.show("Sale deleted").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void deleteExpense(Expense expense) {
        expenseService.delete(expense.getId());
        updateExpensesGrid();
        Notification.show("Expense deleted").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void updateSalesGrid() {
        salesGrid.setItems(saleService.getAll());
    }

    private void updateExpensesGrid() {
        expensesGrid.setItems(expenseService.getAll());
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
