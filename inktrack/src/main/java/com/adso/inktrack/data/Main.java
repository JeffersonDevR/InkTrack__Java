package ModuloFinanzas;

import java.util.Scanner;

public class Main {

    public static void mostrarMenu() {
        System.out.println("\n==============================================");
        System.out.println("== SISTEMA DE FINANZAS (Ingresos y Egresos) ==");
        System.out.println("==============================================");
        System.out.println("1. Registrar INGRESO (Venta, Inversión, etc.)");
        System.out.println("2. Registrar EGRESO (Gasto, Pago, Compra)");
        System.out.println("3. Ver Historial de Movimientos");
        System.out.println("4. Ver Balance General");
        System.out.println("5. Salir del programa");
        System.out.println("----------------------------------------------");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GestionFinanciera sistemaFinanzas = new GestionFinanciera();

        System.out.println("¡Bienvenido al módulo de Finanzas!");

        boolean continuar = true;

        while (continuar) {
            mostrarMenu();
            System.out.print("Por favor, seleccione una opción (1-5): ");
            String opcion = scanner.nextLine();

            switch (opcion) {
                // --- OPCIÓN 1: REGISTRAR INGRESO ---
                case "1":
                    System.out.println("\n--- 1. Nuevo Ingreso ---");
                    double montoIngreso = 0;

                    // Validación Monto
                    while (true) {
                        System.out.print("Ingrese el Monto ($): ");
                        String entrada = scanner.nextLine();
                        try {
                            montoIngreso = Double.parseDouble(entrada);
                            if (montoIngreso > 0) break;
                            else System.out.println("Error: El monto debe ser mayor a 0.");
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Ingrese un número válido.");
                        }
                    }

                    String descIngreso;
                    while (true) {
                        System.out.print("Descripción (ej. Venta del día): ");
                        descIngreso = scanner.nextLine();
                        if (!descIngreso.trim().isEmpty()) break;
                        System.out.println("Error: La descripción no puede estar vacía.");
                    }

                    String origen;
                    while (true) {
                        System.out.print("Origen (ej. Ventas, Aporte Socio): ");
                        origen = scanner.nextLine();
                        if (!origen.trim().isEmpty()) break;
                        System.out.println("Error: El origen no puede estar vacío.");
                    }

                    System.out.print("Fecha (YYYY-MM-DD) o Enter para hoy: ");
                    String fechaIngreso = scanner.nextLine();

                    sistemaFinanzas.registrarIngreso(montoIngreso, descIngreso.trim(), origen.trim(), fechaIngreso.trim());
                    break;

                // --- OPCIÓN 2: REGISTRAR EGRESO ---
                case "2":
                    System.out.println("\n--- 2. Nuevo Egreso ---");
                    double montoEgreso = 0;

                    while (true) {
                        System.out.print("Ingrese el Monto ($): ");
                        String entrada = scanner.nextLine();
                        try {
                            montoEgreso = Double.parseDouble(entrada);
                            if (montoEgreso > 0) break;
                            else System.out.println("Error: El monto debe ser mayor a 0.");
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Ingrese un número válido.");
                        }
                    }

                    String descEgreso;
                    while (true) {
                        System.out.print("Descripción (ej. Pago Luz, Compra Papel): ");
                        descEgreso = scanner.nextLine();
                        if (!descEgreso.trim().isEmpty()) break;
                        System.out.println("Error: La descripción no puede estar vacía.");
                    }

                    String categoria;
                    while (true) {
                        System.out.print("Categoría (ej. Servicios, Proveedores): ");
                        categoria = scanner.nextLine();
                        if (!categoria.trim().isEmpty()) break;
                        System.out.println("Error: La categoría no puede estar vacía.");
                    }

                    System.out.print("Fecha (YYYY-MM-DD) o Enter para hoy: ");
                    String fechaEgreso = scanner.nextLine();

                    sistemaFinanzas.registrarEgreso(montoEgreso, descEgreso.trim(), categoria.trim(), fechaEgreso.trim());
                    break;

                // --- OPCIÓN 3: MOSTRAR TODOS ---
                case "3":
                    sistemaFinanzas.mostrarTodos();
                    break;

                // --- OPCIÓN 4: CALCULAR BALANCE ---
                case "4":
                    sistemaFinanzas.calcularBalance();
                    break;

                // --- OPCIÓN 5: SALIR ---
                case "5":
                    System.out.println("\nGuardando y saliendo... ¡Hasta luego!");
                    continuar = false;
                    break;

                default:
                    System.out.println("\n¡Error! Opción no válida. Por favor, intente de nuevo.");
                    break;
            }
        }
        scanner.close();
    }
}