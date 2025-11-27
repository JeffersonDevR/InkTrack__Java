package ModuloProveedores;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void mostrarMenu() {
        System.out.println("\n==============================================");
        System.out.println("== SISTEMA DE GESTIÓN DE PROVEEDORES 'InkTrack' ==");
        System.out.println("==============================================");
        System.out.println("1. Agregar un nuevo proveedor");
        System.out.println("2. Buscar un proveedor por nombre");
        System.out.println("3. Modificar datos de un proveedor");
        System.out.println("4. Mostrar todos los proveedores");
        System.out.println("5. Eliminar un proveedor");
        System.out.println("6. Realizar Pedido");
        System.out.println("7. Ver Historial de Pedidos (NUEVO)");
        System.out.println("8. Actualizar Estado de Pedido (NUEVO)");
        System.out.println("9. Salir del programa");
        System.out.println("----------------------------------------------");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GestionProveedores sistemaProveedores = new GestionProveedores();

        System.out.println("¡Bienvenido al sistema!");

        boolean continuar = true; // Variable de control para el bucle

        while (continuar) {
            mostrarMenu();
            System.out.print("Por favor, seleccione una opción (1-9): ");
            String opcion = scanner.nextLine();

            switch (opcion) {
                // --- OPCIÓN 1: AGREGAR ---
                case "1":
                    System.out.println("\n--- 1. Agregar Nuevo Proveedor ---");
                    String nit, nombre, direccion, telefono, email, diaVisita;

                    while (true) {
                        System.out.print("Ingrese el NIT o RUC: ");
                        nit = scanner.nextLine();
                        if (nit.trim().isEmpty()) System.out.println("Error: El NIT no puede estar vacío.");
                        else break;
                    }
                    while (true) {
                        System.out.print("Ingrese el Nombre: ");
                        nombre = scanner.nextLine();
                        if (nombre.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }
                    while (true) {
                        System.out.print("Ingrese la Dirección: ");
                        direccion = scanner.nextLine();
                        if (direccion.trim().isEmpty()) System.out.println("Error: La dirección no puede estar vacía.");
                        else break;
                    }
                    while (true) {
                        System.out.print("Ingrese el Teléfono: ");
                        telefono = scanner.nextLine();
                        if (!telefono.trim().matches("\\d+")) System.out.println("Error: El teléfono debe contener solo números.");
                        else break;
                    }
                    while (true) {
                        System.out.print("Ingrese el Email: ");
                        email = scanner.nextLine();
                        if (email.trim().isEmpty()) {
                            System.out.println("Error: El email no puede estar vacío.");
                        } else if (!email.contains("@") || !email.contains(".")) {
                            System.out.println("Error: El email no parece ser válido.");
                        } else {
                            break;
                        }
                    }
                    while (true) {
                        System.out.print("Ingrese el Día de Visita (ej. Lunes): ");
                        diaVisita = scanner.nextLine();
                        if (diaVisita.trim().isEmpty()) System.out.println("Error: El día de visita no puede estar vacío.");
                        else break;
                    }

                    sistemaProveedores.agregarProveedor(nit.trim(), nombre.trim(), direccion.trim(), telefono.trim(), email.trim(), diaVisita.trim());
                    break; // Salir del switch

                // --- OPCIÓN 2: BUSCAR ---
                case "2":
                    System.out.println("\n--- 2. Buscar Proveedor ---");
                    String nombreBuscar;
                    while (true) {
                        System.out.print("Ingrese el Nombre del proveedor a buscar: ");
                        nombreBuscar = scanner.nextLine();
                        if (nombreBuscar.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }
                    sistemaProveedores.buscarProveedorPorNombre(nombreBuscar);
                    break;

                // --- OPCIÓN 3: MODIFICAR ---
                case "3":
                    System.out.println("\n--- 3. Modificar Proveedor ---");
                    String nombreMod;
                    while (true) {
                        System.out.print("Ingrese el Nombre del proveedor que desea modificar: ");
                        nombreMod = scanner.nextLine();
                        if (nombreMod.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }

                    Proveedor proveedorObj = sistemaProveedores.buscarProveedorPorNombre(nombreMod);

                    if (proveedorObj != null) {
                        System.out.println("Proveedor encontrado: " + proveedorObj.getNombre());
                        System.out.println("¿Qué desea modificar?");
                        System.out.println("  a. Nombre");
                        System.out.println("  b. Teléfono");
                        System.out.println("  c. Email");
                        System.out.println("  d. NIT");
                        System.out.println("  e. Dirección");

                        System.out.print("Elija una opción (a/b/c/d/e): ");
                        String subOpcion = scanner.nextLine().toLowerCase();

                        // Aquí podríamos usar otro switch, pero if/else es correcto para pocas opciones letras
                        if (subOpcion.equals("a")) {
                            System.out.print("Ingrese el nuevo Nombre: ");
                            proveedorObj.setNombre(scanner.nextLine().trim());
                        } else if (subOpcion.equals("b")) {
                            System.out.print("Ingrese el nuevo Teléfono: ");
                            proveedorObj.setTelefono(scanner.nextLine().trim());
                        } else if (subOpcion.equals("c")) {
                            System.out.print("Ingrese el nuevo Email: ");
                            proveedorObj.setEmail(scanner.nextLine().trim());
                        } else if (subOpcion.equals("d")) {
                            System.out.print("Ingrese el nuevo NIT: ");
                            proveedorObj.setNit(scanner.nextLine().trim());
                        } else if (subOpcion.equals("e")) {
                            System.out.print("Ingrese la nueva Dirección: ");
                            proveedorObj.setDireccion(scanner.nextLine().trim());
                        } else {
                            System.out.println("Opción no válida.");
                        }
                    }
                    break;

                // --- OPCIÓN 4: MOSTRAR TODOS ---
                case "4":
                    System.out.println("\n--- 4. Lista de Proveedores Registrados ---");
                    sistemaProveedores.mostrarTodos();
                    break;

                // --- OPCIÓN 5: ELIMINAR ---
                case "5":
                    System.out.println("\n--- 5. Eliminar Proveedor ---");
                    String nombreEliminar;
                    while (true) {
                        System.out.print("Ingrese el Nombre del proveedor a eliminar: ");
                        nombreEliminar = scanner.nextLine();
                        if (nombreEliminar.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }
                    sistemaProveedores.eliminarProveedor(nombreEliminar);
                    break;

                // --- OPCIÓN 6: REALIZAR PEDIDO ---
                case "6":
                    System.out.println("\n--- 6. Realizar Pedido ---");
                    String nombrePedido;
                    while (true) {
                        System.out.print("Ingrese el nombre del Proveedor: ");
                        nombrePedido = scanner.nextLine();
                        if (nombrePedido.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }

                    Proveedor provPedido = sistemaProveedores.buscarProveedorPorNombre(nombrePedido);

                    if (provPedido != null) {
                        List<String> carrito = new ArrayList<>();
                        System.out.println("Ingrese los productos (escriba 'fin' para terminar):");
                        while (true) {
                            System.out.print("Producto y cantidad: ");
                            String prod = scanner.nextLine();
                            if (prod.equalsIgnoreCase("fin")) break;
                            carrito.add(prod);
                        }

                        if (!carrito.isEmpty()) {
                            sistemaProveedores.realizarPedido(nombrePedido, carrito);
                        } else {
                            System.out.println("Pedido cancelado.");
                        }
                    }
                    break;

                // --- OPCIÓN 7: HISTORIAL ---
                case "7":
                    System.out.println("\n--- 7. Ver Historial de Pedidos ---");
                    String nombreHist;
                    while (true) {
                        System.out.print("Ingrese el nombre del Proveedor: ");
                        nombreHist = scanner.nextLine();
                        if (nombreHist.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }
                    sistemaProveedores.mostrarHistorialDeProveedor(nombreHist);
                    break;

                // --- OPCIÓN 8: ACTUALIZAR ESTADO ---
                case "8":
                    System.out.println("\n--- 8. Actualizar Estado de Pedido ---");
                    String nombreEstado;
                    while (true) {
                        System.out.print("Ingrese el nombre del Proveedor: ");
                        nombreEstado = scanner.nextLine();
                        if (nombreEstado.trim().isEmpty()) System.out.println("Error: El nombre no puede estar vacío.");
                        else break;
                    }

                    System.out.println("Cargando historial...");
                    sistemaProveedores.mostrarHistorialDeProveedor(nombreEstado);

                    String numPedido;
                    while (true) {
                        System.out.print("\nIngrese el NÚMERO del pedido a actualizar: ");
                        numPedido = scanner.nextLine();
                        if (numPedido.matches("\\d+")) break;
                        else System.out.println("Error: Debe ingresar un número válido.");
                    }

                    System.out.println("Seleccione el nuevo estado:");
                    System.out.println("1. Recibido");
                    System.out.println("2. Pendiente");
                    System.out.println("3. Cancelado");
                    System.out.print("Opción: ");
                    String eleccion = scanner.nextLine();

                    String nuevoEstado = "Pendiente";
                    switch (eleccion) {
                        case "1": nuevoEstado = "Recibido"; break;
                        case "2": nuevoEstado = "Pendiente"; break;
                        case "3": nuevoEstado = "Cancelado"; break;
                    }

                    sistemaProveedores.actualizarEstadoPedidoProveedor(nombreEstado, numPedido, nuevoEstado);
                    break;

                // --- OPCIÓN 9: SALIR ---
                case "9":
                    System.out.println("\nSaliendo del programa... ¡Hasta luego!");
                    continuar = false; // Cambiamos la bandera para salir del while
                    break;

                // --- OPCIÓN DEFAULT (ERROR) ---
                default:
                    System.out.println("\n¡Error! Opción no válida. Por favor, intente de nuevo.");
                    break;
            }
        }
        scanner.close();
    }
}