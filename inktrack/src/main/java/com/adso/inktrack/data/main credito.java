import java.util.ArrayList;
import java.util.Scanner;

class Cliente {
    String nombre;
    String id;
    String telefono;
    String correo;

    public Cliente(String nombre, String id, String telefono, String correo) {
        this.nombre = nombre;
        this.id = id;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String toString() {
        return "ID: " + id + ", Nombre: " + nombre +
               ", Teléfono: " + telefono + ", Correo: " + correo;
    }
}

public class Main {

    // Scanner estático para usarlo en las funciones de validación
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        ArrayList<Cliente> clientes = new ArrayList<>();

        while (true) {

            System.out.println("\n========= MENÚ DE CLIENTES =========");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Buscar cliente por ID");
            System.out.println("3. Mostrar todos los clientes");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");

            String opcion = sc.nextLine();

            // OPCIÓN 1 - REGISTRAR CLIENTE
            if (opcion.equals("1")) {
                System.out.println("\n--- Registrar Cliente ---");

                // Validamos ID primero para no pedir datos si ya existe
                String id = leerNumeros("ID: ");

                if (buscarCliente(clientes, id) != null) {
                    System.out.println(">> Error: Ya existe un cliente con ese ID.");
                } else {
                    // Si el ID está libre, pedimos el resto con validaciones
                    String nombre = leerTexto("Nombre: ");
                    String telefono = leerNumeros("Teléfono: ");
                    String correo = leerCorreo("Correo: ");

                    clientes.add(new Cliente(nombre, id, telefono, correo));
                    System.out.println("¡Cliente registrado con éxito!");
                }
            }

            // OPCIÓN 2 - BUSCAR CLIENTE
            else if (opcion.equals("2")) {
                System.out.println("\n--- Buscar Cliente ---");
                // Validamos que el usuario ingrese un número para buscar
                String idBuscar = leerNumeros("Ingrese el ID a buscar: ");

                Cliente c = buscarCliente(clientes, idBuscar);

                if (c == null) {
                    System.out.println(">> No existe un cliente con ese ID.");
                } else {
                    System.out.println("\nCliente encontrado:");
                    System.out.println(c);
                }
            }

            // OPCIÓN 3 - LISTAR CLIENTES
            else if (opcion.equals("3")) {
                System.out.println("\n--- Lista de Clientes ---");

                if (clientes.isEmpty()) {
                    System.out.println("No hay clientes registrados.");
                } else {
                    for (Cliente c : clientes) {
                        System.out.println(c);
                    }
                }
            }

            // OPCIÓN 4 - SALIR
            else if (opcion.equals("4")) {
                System.out.println("Saliendo...");
                break;
            }

            // OPCIÓN INVÁLIDA
            else {
                System.out.println(">> Opción inválida. Intente de nuevo.");
            }
        }
        // No cerramos el scanner aquí si planeas reiniciar el main, 
        // pero es buena práctica al final del programa.
        sc.close();
    }

    // --- MÉTODOS DE BÚSQUEDA Y VALIDACIÓN ---

    public static Cliente buscarCliente(ArrayList<Cliente> lista, String id) {
        for (Cliente c : lista) {
            if (c.id.equals(id)) {
                return c;
            }
        }
        return null;
    }

    // Valida que el texto no esté vacío
    public static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println(">> Error: El campo no puede estar vacío.");
        }
    }

    // Valida que solo sean números (ID y Teléfono)
    public static String leerNumeros(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = sc.nextLine().trim();
            if (!input.isEmpty() && input.matches("\\d+")) {
                return input;
            }
            System.out.println(" Error: Ingrese solo números (sin letras ni espacios).");
        }
    }

    // Valida formato básico de correo
    public static String leerCorreo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = sc.nextLine().trim();
            if (!input.isEmpty() && input.contains("@") && input.contains(".") && !input.contains(" ")) {
                return input;
            }
            System.out.println(" Error: Formato de correo inválido (ej: usuario@mail.com).");
        }
    }
}