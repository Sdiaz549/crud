package crud;

import crud.model.Persona;
import crud.repository.FileRepository;

import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    // El archivo se crea en el directorio de trabajo (normalmente el root del proyecto cuando ejecutas desde IntelliJ).
    private static final FileRepository<Persona> repo = new FileRepository<>("personas.dat");

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n===== CRUD PERSONAS (GENÉRICOS + SERIALIZACIÓN) =====");
            System.out.println("1. Crear persona");
            System.out.println("2. Buscar persona");
            System.out.println("3. Listar personas");
            System.out.println("4. Actualizar persona");
            System.out.println("5. Eliminar persona");
            System.out.println("6. Salir");
            System.out.print("Seleccione: ");

            opcion = leerInt();

            switch (opcion) {
                case 1 -> crear();
                case 2 -> buscar();
                case 3 -> listar();
                case 4 -> actualizar();
                case 5 -> eliminar();
                case 6 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción inválida.");
            }

        } while (opcion != 6);
    }

    private static int leerInt() {
        while (!sc.hasNextInt()) {
            sc.nextLine();
            System.out.print("Ingrese un número válido: ");
        }
        int v = sc.nextInt();
        sc.nextLine();
        return v;
    }

    private static void crear() {
        System.out.print("ID: ");
        int id = leerInt();
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Edad: ");
        int edad = leerInt();

        // Opcional: evitar IDs duplicados
        if (repo.buscar(id) != null) {
            System.out.println("Error: ya existe una persona con ese ID.");
            return;
        }

        repo.guardar(new Persona(id, nombre, edad));
        System.out.println("Persona registrada.");
    }

    private static void buscar() {
        System.out.print("ID a buscar: ");
        int id = leerInt();
        Persona p = repo.buscar(id);
        System.out.println(p != null ? p : "No encontrada.");
    }

    private static void listar() {
        System.out.println("\n--- LISTA DE PERSONAS ---");
        repo.listar().forEach(System.out::println);
    }

    private static void actualizar() {
        System.out.print("ID a actualizar: ");
        int id = leerInt();
        Persona existente = repo.buscar(id);
        if (existente == null) {
            System.out.println("No existe esa persona.");
            return;
        }

        System.out.print("Nuevo nombre (enter para mantener): ");
        String nombre = sc.nextLine();
        System.out.print("Nueva edad (-1 para mantener): ");
        int edad = leerInt();

        if (!nombre.isBlank()) existente.setNombre(nombre);
        if (edad >= 0) existente.setEdad(edad);

        boolean ok = repo.actualizar(existente);
        System.out.println(ok ? "Actualizada correctamente." : "Error al actualizar.");
    }

    private static void eliminar() {
        System.out.print("ID a eliminar: ");
        int id = leerInt();
        boolean ok = repo.eliminar(id);
        System.out.println(ok ? "Eliminada correctamente." : "No existe ese ID.");
    }
}
