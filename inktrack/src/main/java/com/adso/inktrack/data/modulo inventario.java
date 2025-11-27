import java.util.ArrayList;
import java.util.Scanner;

class Cliente {
    String nombre;
    String id;
    double deuda;

    public Cliente(String nombre, String id) {
        this.nombre = nombre;
        this.id = id;
        this.deuda = 0;
    }

    public String toString() {
        return "ID: " + id + ", Nombre: " + nombre + ", Deuda: " + deuda;
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        ArrayList<Cliente> clientes = new ArrayList<>();

        while (true) {
            System.out.println("\n===== SISTEMA DE DEUDAS =====");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Agregar deuda");
            System.out.println("3. Ver deudas de un cliente");
            System.out.println("4. Ver todos los clientes");
            System.out.println("5. Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine();

            switch (op) {

                case "1":
                    String nombre = leerTexto("Nombre: ");
                    String id = leerID("ID (Solo números): ");

                    if (buscarCliente(clientes, id) != null) {
                        System.out.println("Error: Ya existe un cliente con ese ID.");
                    } else {
                        clientes.add(new Cliente(nombre, id));
                        System.out.println("¡Cliente registrado con éxito!");
                    }
                    break;

                case "2":
                    String idDeuda = leerID("ID del cliente a cobrar: ");

                    Cliente cliDeuda = buscarCliente(clientes, idDeuda);
                    if (cliDeuda == null) {
                        System.out.println("Error: Cliente no encontrado.");
                    } else {
                        double monto = leerDouble("Monto a agregar: ");
                        cliDeuda.deuda += monto;
                        System.out.println("Deuda agregada. Deuda total: " + cliDeuda.deuda);
                    }
                    break;

                case "3":
                    String idBuscar = leerID("ID del cliente a buscar: ");

                    Cliente cliBuscar = buscarCliente(clientes, idBuscar);
                    if (cliBuscar == null) {
                        System.out.println("Cliente no encontrado.");
                    } else {
                        System.out.println(cliBuscar);
                    }
                    break;

                case "4":
                    if (clientes.isEmpty()) {
                        System.out.println("No hay clientes registrados.");
                    } else {
                        System.out.println("--- LISTA DE CLIENTES ---");
                        for (Cliente c : clientes) {
                            System.out.println(c);
                        }
                    }
                    break;

                case "5":
                    System.out.println("Saliendo del sistema...");
                    return;

                default:
                    System.out.println("Opción inválida. Intente de nuevo.");
            }
        }
    }
    public static Cliente buscarCliente(ArrayList<Cliente> clientes, String id) {
        for (Cliente c : clientes) {
            if (c.id.equals(id)) {
                return c;
            }
        }
        return null;
    }

    public static String leerTexto(String mensaje) {
        String input;
        while (true) {
            System.out.print(mensaje);
            input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Error: El campo no puede estar vacío.");
        }
    }

    public static String leerID(String mensaje) {
        String input;
        while (true) {
            System.out.print(mensaje);
            input = sc.nextLine().trim();
            if (!input.isEmpty() && input.matches("\\d+")) {
                return input;
            }
            System.out.println(" Error: El ID debe contener solo números y no estar vacío.");
        }
    }

    public static double leerDouble(String mensaje) {
        double numero;
        while (true) {
            System.out.print(mensaje);
            String input = sc.nextLine();
            try {
                numero = Double.parseDouble(input);
                if (numero > 0) {
                    return numero;
                } else {
                    System.out.println(" Error: El monto debe ser mayor a 0.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debes ingresar un número válido (no letras).");
            }
        }
    }
}